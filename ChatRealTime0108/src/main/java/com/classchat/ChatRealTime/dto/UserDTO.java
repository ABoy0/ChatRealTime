package com.classchat.ChatRealTime.dto;

import java.time.LocalDate;

import com.classchat.ChatRealTime.model.Role;

/**
 * DTO dùng để trả về thông tin người dùng từ UserProfile.
 */
public record UserDTO(
    Long userId,
    String username,
    Role role,
    String fullName,
    String email,
    String bio,
    LocalDate birthDate
) {}