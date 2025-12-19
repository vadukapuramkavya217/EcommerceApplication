package com.project.controller;

import com.project.entity.User;
import com.project.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserRepository repo;

    public AdminUserController(UserRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", repo.findAll());
        return "admin/admin-users";
    }

    @PostMapping("/toggle-block")
    public String toggleBlock(@RequestParam Long id) {
        User user = repo.findById(id).orElse(null);

        if (user != null) {
            user.setBlocked(!user.isBlocked());
            repo.save(user);
        }

        return "redirect:/admin/users";
    }

    @PostMapping("/delete")
    public String deleteUser(@RequestParam Long id) {
        repo.deleteById(id);
        return "redirect:/admin/users";
    }
}
