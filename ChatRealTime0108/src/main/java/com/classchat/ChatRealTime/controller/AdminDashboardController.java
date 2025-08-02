package com.classchat.ChatRealTime.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.classchat.ChatRealTime.dto.AttachmentDTO;
import com.classchat.ChatRealTime.dto.UserDTO;
import com.classchat.ChatRealTime.model.AppUser;
import com.classchat.ChatRealTime.repository.AttachmentRepository;
import com.classchat.ChatRealTime.repository.UserProfileRepository;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminDashboardController {

    private final UserProfileRepository userProfileRepo;
    private final AttachmentRepository attachmentRepo;

    public AdminDashboardController(
        UserProfileRepository userProfileRepo,
        AttachmentRepository attachmentRepo
    ) {
        this.userProfileRepo = userProfileRepo;
        this.attachmentRepo = attachmentRepo;
    }

    // ✅ Lấy danh sách tài khoản từ UserProfile
    @GetMapping("/users")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> dtos = userProfileRepo.findAll().stream()
            .map(profile -> {
                AppUser user = profile.getUser();
                return new UserDTO(
                    user.getId(),
                    user.getUsername(),
                    user.getRole(),
                    profile.getFullName(),
                    profile.getEmail(),
                    profile.getBio(),
                    profile.getBirthDate()
                );
            })
            .toList();
        return ResponseEntity.ok(dtos);
    }

    // ✅ Lấy danh sách tệp đính kèm
    @GetMapping("/attachments")
    public ResponseEntity<List<AttachmentDTO>> getAllAttachments() {
        List<AttachmentDTO> dtos = attachmentRepo.findAll().stream()
            .map(att -> new AttachmentDTO(
                att.getId(),
                att.getFileName(),
                att.getFileType(),
                att.getFileSize(),
                att.getFileUrl(),
                att.getUploadedAt()
            ))
            .toList();
        return ResponseEntity.ok(dtos);
    }

    // ✅ Xóa tệp đính kèm
    @DeleteMapping("/attachments/{id}")
    public ResponseEntity<?> deleteAttachment(@PathVariable Long id) {
        if (!attachmentRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        attachmentRepo.deleteById(id);
        return ResponseEntity.ok("Đã xóa tệp.");
    }
}