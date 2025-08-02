package com.classchat.ChatRealTime.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.classchat.ChatRealTime.dto.AdminLoginRequest;
import com.classchat.ChatRealTime.dto.AdminRegisterRequest;
import com.classchat.ChatRealTime.model.AppUser;
import com.classchat.ChatRealTime.service.AdminService;
import com.classchat.ChatRealTime.service.JwtService;
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*") // ✅ Cho phép gọi từ frontend
public class AdminController {

    private final AdminService adminService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AdminController(AdminService adminService,
                           AuthenticationManager authenticationManager,
                           JwtService jwtService) {
        this.adminService = adminService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/register/admin")
    public ResponseEntity<?> registerAdmin(@RequestBody AdminRegisterRequest request) {
        adminService.registerAdmin(request);
        return ResponseEntity.ok("Đăng ký admin thành công!");
    }

    @PostMapping("/login/admin")
    public ResponseEntity<?> loginAdmin(@RequestBody AdminLoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        AppUser user = (AppUser) authentication.getPrincipal();
        String jwt = jwtService.generateToken(user.getUsername());

        return ResponseEntity.ok(jwt);
    }
}
