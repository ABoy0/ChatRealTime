package com.classchat.ChatRealTime.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.classchat.ChatRealTime.model.ChatMessage;

public interface MessageRepository extends JpaRepository<ChatMessage, Long> {

    
    List<ChatMessage> findBySender(String sender);

    
    List<ChatMessage> findByRoomIdOrderByIdAsc(Long roomId);

    
    List<ChatMessage> findByRoomIdOrderByTimestampAsc(Long roomId);
}
