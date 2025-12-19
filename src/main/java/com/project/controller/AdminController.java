package com.project.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.project.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminController {

    @Autowired
    UserRepository userRepository;

    // DASHBOARD — send admin session data
    @GetMapping("/admin-dashboard")
    public String adminDashboard(HttpSession session, Model model) {

        Object adminObj = session.getAttribute("admin");

        if (adminObj == null) {
            return "redirect:/admin/login";
        }

        model.addAttribute("admin", adminObj);

        return "admin/admin-dashboard";
    }

    // NEW → View Profile Page
    @GetMapping("/admin/profile")
    public String adminProfile() {
        return "admin/admin-profile";
    }
}
