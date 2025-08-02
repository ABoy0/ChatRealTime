package com.classchat.ChatRealTime.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.classchat.ChatRealTime.model.Room;

public interface RoomRepository extends JpaRepository<Room, Integer> {
    
}