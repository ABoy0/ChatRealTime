package com.classchat.ChatRealTime.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.classchat.ChatRealTime.model.UserProfile;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {
    // Có thể thêm phương thức tuỳ chọn ở đây nếu cần
}