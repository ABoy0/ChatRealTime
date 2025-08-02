package com.classchat.ChatRealTime.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    // ✅ Trang giáo viên
    @GetMapping("/teacherregister")
    public String teacherRegister() {
        return "teacherregister"; // templates/teacherregister.html
    }

    @GetMapping("/teacherlogin")
    public String teacherLogin() {
        return "teacherlogin"; // templates/teacherlogin.html
    }

    @GetMapping("/teacherdashboard")
    public String teacherDashboard() {
        return "teacherdashboard"; // templates/teacherdashboard.html
    }
}