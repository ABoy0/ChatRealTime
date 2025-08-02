package com.classchat.ChatRealTime.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.classchat.ChatRealTime.dto.AdminRegisterRequest;
import com.classchat.ChatRealTime.model.AppUser;
import com.classchat.ChatRealTime.model.Role;
import com.classchat.ChatRealTime.repository.AppUserRepository;

@Service
public class AdminService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void registerAdmin(AdminRegisterRequest request) {
        // Kiểm tra trùng username
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username đã tồn tại");
        }

        // Kiểm tra trùng email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email đã tồn tại");
        }

        // Tạo admin mới
        AppUser admin = new AppUser();
        admin.setUsername(request.getUsername());
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        admin.setFullName(request.getFullName());
        admin.setEmail(request.getEmail());
        admin.setDateOfBirth(request.getDateOfBirth());
        admin.setMessage(request.getMessage());
        admin.setRole(Role.ADMIN);
        admin.setOnline(false);

        userRepository.save(admin);
    }
}