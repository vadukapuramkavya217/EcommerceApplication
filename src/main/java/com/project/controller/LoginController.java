package com.project.controller;

import com.project.entity.User;
import com.project.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class LoginController {

    private final UserRepository repo;

    public LoginController(UserRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String loginUser(@RequestParam String email,
                            @RequestParam String password,
                            HttpSession session,
                            Model model) {

        Optional<User> userOpt = repo.findByEmail(email);

        if (userOpt.isEmpty()) {
            model.addAttribute("error", "Invalid email or password!");
            return "login";
        }

        User user = userOpt.get();

        // Blocked user check
        if (user.isBlocked()) {
            model.addAttribute("error", "❌ Your account is blocked. Contact support.");
            return "login";
        }

        // Password check
        if (!user.getPassword().equals(password)) {
            model.addAttribute("error", "Invalid email or password!");
            return "login";
        }

        // Success
        session.setAttribute("user", user);
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logoutUser(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
