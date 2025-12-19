package com.project.controller;

import com.project.entity.Admin;
import com.project.repository.AdminRepository;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminAuthController {

    @Autowired
    private AdminRepository adminRepo;

    // LOGIN PAGE
    @GetMapping("/login")
    public String loginPage() {
        return "admin/admin-login";
    }

    // LOGIN SUBMIT
    @PostMapping("/login")
    public String adminLogin(@RequestParam String email,
                             @RequestParam String password,
                             HttpSession session,
                             Model model) {

        Optional<Admin> adminOpt = adminRepo.findByEmail(email);

        if (adminOpt.isEmpty()) {
            model.addAttribute("error", "Email not found!");
            return "admin/admin-login";
        }

        Admin admin = adminOpt.get();

        if (!admin.getPassword().equals(password)) {
            model.addAttribute("error", "Incorrect password!");
            return "admin/admin-login";
        }

        session.setAttribute("admin", admin);
        return "redirect:/admin/dashboard";
    }

    // DASHBOARD
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) return "redirect:/admin/login";

        model.addAttribute("admin", admin);
        return "admin/admin-dashboard";
    }

    // MANAGE ADMINS
    @GetMapping("/manage-admins")
    public String manageAdmins(HttpSession session, Model model) {

        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) return "redirect:/admin/login";

        model.addAttribute("admins", adminRepo.findAll());
        model.addAttribute("admin", admin);
        return "admin/manage-admins";
    }

    // ADD ADMIN
    @PostMapping("/add-admin")
    public String addAdmin(@RequestParam String name,
                           @RequestParam String email,
                           @RequestParam String password) {

        Admin a = new Admin();
        a.setName(name);
        a.setEmail(email);
        a.setPassword(password);

        adminRepo.save(a);
        return "redirect:/admin/manage-admins";
    }

    // UPDATE ADMIN
    @PostMapping("/update-admin")
    public String updateAdmin(@RequestParam Long id,
                              @RequestParam String name,
                              @RequestParam String email,
                              @RequestParam String password) {

        Admin a = adminRepo.findById(id).orElse(null);

        if (a != null) {
            a.setName(name);
            a.setEmail(email);
            a.setPassword(password);
            adminRepo.save(a);
        }

        return "redirect:/admin/manage-admins";
    }

    // DELETE ADMIN
    @PostMapping("/delete-admin")
    public String deleteAdmin(@RequestParam Long id) {
        adminRepo.deleteById(id);
        return "redirect:/admin/manage-admins";
    }

    // LOGOUT
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }
}
