package com.classchat.ChatRealTime.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.classchat.ChatRealTime.model.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

}