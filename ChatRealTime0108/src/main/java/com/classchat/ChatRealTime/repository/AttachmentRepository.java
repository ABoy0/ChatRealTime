package com.classchat.ChatRealTime.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.classchat.ChatRealTime.model.Attachment;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    // Có thể thêm truy vấn tuỳ chỉnh nếu cần
}