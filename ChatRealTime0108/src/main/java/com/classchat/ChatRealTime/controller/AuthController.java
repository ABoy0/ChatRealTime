package com.classchat.ChatRealTime.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.classchat.ChatRealTime.dto.AuthResponse;
import com.classchat.ChatRealTime.dto.RegisterRequest;
import com.classchat.ChatRealTime.model.AppUser;
import com.classchat.ChatRealTime.model.Role;
import com.classchat.ChatRealTime.model.UserProfile;
import com.classchat.ChatRealTime.repository.UserProfileRepository;
import com.classchat.ChatRealTime.repository.UserRepository;
import com.classchat.ChatRealTime.service.JwtService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {
    @Autowired
private UserProfileRepository userProfileRepository;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/register")
public ResponseEntity<?> registerUser(@RequestBody RegisterRequest request) {
    Optional<AppUser> existing = userRepository.findByUsername(request.getUsername());
    if (existing.isPresent()) {
        return ResponseEntity.badRequest().body("Tên đăng nhập đã tồn tại!");
    }

    // Tạo AppUser
    AppUser user = new AppUser();
    user.setUsername(request.getUsername());
    user.setPassword(passwordEncoder.encode(request.getPassword()));
    user.setFullName(request.getFullName());
    user.setEmail(request.getEmail());
    user.setDateOfBirth(request.getDateOfBirth());
    user.setMessage(request.getMessage());
    user.setRole(Role.STUDENT); // hoặc lấy từ request nếu có
    user.setEnabled(true);
    userRepository.save(user);

    // Tạo UserProfile
    UserProfile profile = new UserProfile();
    profile.setUser(user);
    profile.setFullName(request.getFullName());
    profile.setEmail(request.getEmail());
    profile.setBirthDate(request.getDateOfBirth());
    profile.setBio(request.getMessage());
    profile.setAvatarUrl(""); // hoặc null
    userProfileRepository.save(profile);

    return ResponseEntity.ok("Đăng ký thành công!");
}

    @PostMapping("/register/teacher")
    public ResponseEntity<?> registerTeacher(@RequestBody AppUser user) {
        Optional<AppUser> existing = userRepository.findByUsername(user.getUsername());
        if (existing.isPresent()) {
            return ResponseEntity.badRequest().body("Tên đăng nhập đã tồn tại!");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.TEACHER);
        userRepository.save(user);
        return ResponseEntity.ok("Đăng ký giáo viên thành công!");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AppUser user) {
        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword())
            );
    
            String token = jwtService.generateToken(user.getUsername());
    
            AppUser dbUser = userRepository.findByUsername(user.getUsername()).get();
            AuthResponse response = new AuthResponse(token, dbUser.getUsername(), dbUser.getRole());
    
            return ResponseEntity.ok(response);
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body("Sai tên đăng nhập hoặc mật khẩu!");
        }
    }
}