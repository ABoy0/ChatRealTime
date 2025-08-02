package com.classchat.ChatRealTime.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminPageController {

    @GetMapping("/adminregister")
    public String adminRegister() {
        return "adminregister";
    }

    @GetMapping("/adminlogin")
    public String adminLogin() {
        return "adminlogin";
    }

    @GetMapping("/admindashboard")
    public String adminDashboard() {
        return "admindashboard";
    }
}