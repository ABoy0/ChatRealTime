package com.classchat.ChatRealTime.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.classchat.ChatRealTime.model.RoomMember;

public interface RoomMemberRepository extends JpaRepository<RoomMember, Long> {
}