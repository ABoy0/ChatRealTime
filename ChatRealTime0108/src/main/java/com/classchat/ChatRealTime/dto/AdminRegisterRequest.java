package com.classchat.ChatRealTime.dto;

import java.time.LocalDate;

public class AdminRegisterRequest {
    private String username;
    private String password;
    private String fullName;
    private String email;
    private LocalDate dateOfBirth; // ✅ đổi tên và kiểu
    private String message;        // ✅ đổi tên để khớp với AppUser

    // Getters và Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}