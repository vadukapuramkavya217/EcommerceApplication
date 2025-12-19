package com.project.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PaymentController {

    @GetMapping("/dummy-payment")
    public String dummyPayment(@RequestParam double amount, Model model) {
        model.addAttribute("amount", amount);
        return "dummy-payment";
    }

    @GetMapping("/payment-success")
    public String paymentSuccess() {
        return "redirect:/order-success";
    }

    @GetMapping("/payment-failed")
    public String paymentFailed() {
        return "payment-failed";
    }
}
