package com.classchat.ChatRealTime.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.classchat.ChatRealTime.model.AppUser;
import com.classchat.ChatRealTime.model.Role;

public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsername(String username);
    List<AppUser> findByOnlineTrue();
    List<AppUser> findByRole(Role role);
}
