package com.classchat.ChatRealTime.dto;

import java.time.LocalDateTime;

public record AttachmentDTO(
    Long id,
    String fileName,
    String fileType,
    Long fileSize,
    String fileUrl,
    LocalDateTime uploadedAt
) {}