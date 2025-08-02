package com.classchat.ChatRealTime.controller;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import com.classchat.ChatRealTime.dto.UserDTO;
import com.classchat.ChatRealTime.model.AppUser;
import com.classchat.ChatRealTime.model.Attachment;
import com.classchat.ChatRealTime.model.ChatMessage;
import com.classchat.ChatRealTime.model.Room;
import com.classchat.ChatRealTime.model.RoomMember;
import com.classchat.ChatRealTime.model.UserStatus;
import com.classchat.ChatRealTime.repository.AppUserRepository;
import com.classchat.ChatRealTime.repository.AttachmentRepository;
import com.classchat.ChatRealTime.repository.MessageRepository;
import com.classchat.ChatRealTime.repository.RoomMemberRepository;
import com.classchat.ChatRealTime.repository.RoomRepository;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final Map<Long, Set<String>> roomOnlineUsers = new ConcurrentHashMap<>();

    @Autowired
private RoomMemberRepository roomMemberRepository;

@Autowired
private AppUserRepository appUserRepository;

@Autowired
private RoomRepository roomRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private MessageRepository messageRepository;
@Autowired
private AttachmentRepository attachmentRepository;
    // 📨 Xử lý gửi tin nhắn trong phòng
   @MessageMapping("/chat.sendMessage")
public void processMessage(ChatMessage message) {
    if (message.getRoomId() != null) {
        ChatMessage savedMessage = messageRepository.save(message);

        // ✅ Nếu có file thì lưu vào attachments
        if (message.getFileName() != null && message.getFileUrl() != null) {
            Attachment attachment = new Attachment();
            attachment.setMessage(savedMessage);
            attachment.setFileName(message.getFileName());
            attachment.setFileType(message.getFileType());
            attachment.setFileSize(message.getFileSize());
            attachment.setFileUrl(message.getFileUrl());
            attachment.setUploadedAt(java.time.LocalDateTime.now());

            attachmentRepository.save(attachment);
        }

        messagingTemplate.convertAndSend("/topic/room/" + message.getRoomId(), message);
    }
}

    @MessageMapping("/chat.addUser")
public void addUser(ChatMessage message) {
    String sender = message.getSender();
    Long roomId = message.getRoomId();

    if (sender != null && !sender.isBlank() && roomId != null) {
        roomOnlineUsers.computeIfAbsent(roomId, k -> ConcurrentHashMap.newKeySet());

        boolean isNew = roomOnlineUsers.get(roomId).add(sender);
        if (!isNew) return;

        // ✅ Tìm AppUser và Room
        AppUser user = appUserRepository.findByUsername(sender).orElse(null);
        Room room = roomRepository.findById(roomId.intValue()).orElse(null);

        if (user != null && room != null) {
            RoomMember member = new RoomMember(room, user, java.time.LocalDateTime.now());
            roomMemberRepository.save(member);
        }

        messagingTemplate.convertAndSend("/topic/room/" + roomId, message);
        broadcastOnlineUsers(roomId);
    }
}

@MessageMapping("/userLeft")
public void handleUserLeft(UserDTO user) {
    messagingTemplate.convertAndSend("/topic/userLeft", user.username()); // ✅ dùng username()
}

    // 🧑‍💻 Lấy danh sách người dùng online trong phòng
    @MessageMapping("/chat.getUsers")
    public void getUsers(ChatMessage message) {
        Long roomId = message.getRoomId();
        if (roomId != null) {
            messagingTemplate.convertAndSend(
                "/topic/room/" + roomId + "/users",
                generateUserStatusList(roomId)
            );
        }
    }

    // 🌐 API lấy toàn bộ tin nhắn trong phòng
    @GetMapping("/{roomId}")
    public List<ChatMessage> getMessagesByRoom(@PathVariable Long roomId) {
        return messageRepository.findByRoomIdOrderByIdAsc(roomId);
    }

    // ❌ Xóa người dùng khỏi danh sách online
    public void removeUser(String username, Long roomId) {
        if (username != null && !username.isBlank() && roomId != null) {
            Set<String> users = roomOnlineUsers.get(roomId);
            if (users != null) {
                users.remove(username);
                broadcastOnlineUsers(roomId);
            }
        }
    }

    // 📡 Phát danh sách người dùng online trong phòng
    private void broadcastOnlineUsers(Long roomId) {
        if (roomId != null) {
            messagingTemplate.convertAndSend(
                "/topic/room/" + roomId + "/users",
                generateUserStatusList(roomId)
            );
        }
    }

    private Set<UserStatus> generateUserStatusList(Long roomId) {
        return roomOnlineUsers.getOrDefault(roomId, Set.of()).stream()
            .map(name -> new UserStatus(null, name, true)) // ✅ truyền null cho userId
            .collect(Collectors.toSet());
    }

    // ❗ Xử lý trường hợp ngắt kết nối (tab đóng, mất mạng...)
    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
    }
}