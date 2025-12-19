package com.project.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.project.entity.Order;
import com.project.repository.OrderRepository;

@Controller
@RequestMapping("/admin")
public class AdminOrderController {

    @Autowired
    private OrderRepository orderRepository;

    // ADMIN ORDERS PAGE
    @GetMapping("/orders")
    public String viewOrders(Model model) {

        List<Order> orders = orderRepository.findAll();
        model.addAttribute("orders", orders);

        return "admin/manage-orders";
    }

    // UPDATE ORDER STATUS
    @PostMapping("/orders/update-status")
    public String updateStatus(
            @RequestParam Long orderId,
            @RequestParam String status) {

        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setStatus(status);
        orderRepository.save(order);

        return "redirect:/admin/orders";
    }
}
