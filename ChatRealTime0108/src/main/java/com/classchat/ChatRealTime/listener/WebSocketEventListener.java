package com.classchat.ChatRealTime.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import com.classchat.ChatRealTime.controller.MessageController;

@Component
public class WebSocketEventListener {

    @Autowired
    private MessageController messageController;

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        String username = extractUsernameFromSession(event);
        Long roomId = extractRoomIdFromSession(event);
        if (username != null && roomId != null) {
            System.out.println("👋 Người dùng thoát: " + username + " khỏi phòng " + roomId);
            messageController.removeUser(username, roomId);
        }
        
    }

    private String extractUsernameFromSession(SessionDisconnectEvent event) {
        var headers = (GenericMessage<?>) event.getMessage().getHeaders().get("simpConnectMessage");
        if (headers != null) {
            var nativeHeaders = (java.util.Map<?, ?>) headers.getHeaders().get("nativeHeaders");
            if (nativeHeaders != null && nativeHeaders.containsKey("username")) {
                return ((java.util.List<?>) nativeHeaders.get("username")).get(0).toString();
            }
        }
        return null;
    }

    private Long extractRoomIdFromSession(SessionDisconnectEvent event) {
        var headers = (GenericMessage<?>) event.getMessage().getHeaders().get("simpConnectMessage");
        if (headers != null) {
            var nativeHeaders = (java.util.Map<?, ?>) headers.getHeaders().get("nativeHeaders");
            if (nativeHeaders != null && nativeHeaders.containsKey("roomId")) {
                try {
                    String value = ((java.util.List<?>) nativeHeaders.get("roomId")).get(0).toString();
                    return Long.parseLong(value);
                } catch (NumberFormatException e) {
                    System.err.println("❌ Không thể parse roomId từ header: " + e.getMessage());
                }
            }
        }
        return null;
    }
}
