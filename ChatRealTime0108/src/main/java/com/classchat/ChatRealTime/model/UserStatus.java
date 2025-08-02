package com.classchat.ChatRealTime.model;

public class UserStatus {
    private Long userId;
    private String username;
    private String status; // e.g. "online", "offline", "busy"

    // Default constructor
    public UserStatus() {}

    // Constructor đầy đủ với status là chuỗi
    public UserStatus(Long userId, String username, String status) {
        this.userId = userId;
        this.username = username;
        this.status = status;
    }

    // ✅ Constructor mới: khởi tạo từ userId, username và trạng thái boolean
    public UserStatus(Long userId, String username, boolean online) {
        this.userId = userId;
        this.username = username;
        this.status = online ? "online" : "offline";
    }

    // Getter và Setter
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}