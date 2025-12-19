package com.project.controller;

import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.project.entity.Product;
import com.project.entity.User;
import com.project.repository.CategoryRepository;
import com.project.repository.OrderRepository;
import com.project.repository.ProductRepository;
import com.project.repository.UserRepository;
import com.project.service.CategoryService;
import com.project.service.ProductService;

import jakarta.servlet.http.HttpSession;

@Controller
public class UserController {

    @Autowired
    private UserRepository repo;
    
    @Autowired
    OrderRepository orderRepository;

    private final CategoryService categoryService;

    public UserController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // HOME PAGE
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        // or getAllProducts()
        return "index";
    }

    // REGISTER PAGE
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // SAVE USER
    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user, Model model) {

        Optional<User> existing = repo.findByEmail(user.getEmail());

        if (existing.isPresent()) {
            model.addAttribute("error", "Email already registered!");
            return "register";
        }

        repo.save(user);
        model.addAttribute("success", "Registration successful. Please login!");
        return "login";
    }

    // FORGOT PASSWORD PAGE
    @GetMapping("/forgot")
    public String forgotPage() {
        return "forgot";
    }

    @PostMapping("/forgot-check-email")
    public String checkEmail(@RequestParam String email, Model model) {

        Optional<User> user = repo.findByEmail(email);

        if (user.isPresent()) {
            model.addAttribute("validEmail", true);
            model.addAttribute("email", email);
        } else {
            model.addAttribute("error", "Email not found!");
        }

        return "forgot";
    }

    @PostMapping("/forgot-update")
    public String updatePassword(@RequestParam String email,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 Model model) {

        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match!");
            model.addAttribute("validEmail", true);
            model.addAttribute("email", email);
            return "forgot";
        }

        Optional<User> userOpt = repo.findByEmail(email);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPassword(newPassword);
            repo.save(user);

            model.addAttribute("success", "Password updated successfully!");
            return "login";
        }

        model.addAttribute("error", "Error updating password!");
        return "forgot";
    }

    // PRODUCTS PAGE
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductService productService;

    @GetMapping("/products")
    public String viewProducts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            Model model) {

        List<Product> products;

        if (keyword != null && !keyword.isBlank() && categoryId == null) {
            products = productRepository.findByNameContainingIgnoreCase(keyword);
        }
        else if (categoryId != null && (keyword == null || keyword.isBlank())) {
            products = productRepository.findByCategoryId(categoryId);
        }
        else if (categoryId != null && keyword != null && !keyword.isBlank()) {
            products = productRepository.findByCategoryIdAndNameContainingIgnoreCase(categoryId, keyword);
        }
        else {
            products = productRepository.findAll();
        }

        model.addAttribute("products", products);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("selectedCategory", categoryId);
        model.addAttribute("keyword", keyword);

        return "products";
    }
    
    @GetMapping("/my-orders")
    public String myOrders(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("orders", orderRepository.findByUser(user));
        return "my-orders";
    }
    @GetMapping("/order/{id}")
    public String orderTrack(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderRepository.findById(id).orElseThrow());
        return "order-track";
    }
    

}
