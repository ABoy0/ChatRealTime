package com.classchat.ChatRealTime;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.classchat.ChatRealTime")
public class ChatRealTimeApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChatRealTimeApplication.class, args);
    }
}