package com.project.controller;

import jakarta.servlet.http.HttpSession;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.project.entity.CartItem;
import com.project.entity.Order;
import com.project.entity.User;
import com.project.repository.OrderRepository;

@Controller
public class CheckoutController {
	 @Autowired
     OrderRepository orderRepository1;
	

    @GetMapping("/checkout")
    public String checkoutPage(HttpSession session, Model model) {

        // 🔐 LOGIN CHECK
        if (session.getAttribute("user") == null) {
            session.setAttribute("redirectAfterLogin", "/checkout");
            return "redirect:/login";
        }

        // 🛒 CART CHECK
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            return "redirect:/cart";
        }

        List<CartItem> cartItems = new ArrayList<>(cart.values());
        model.addAttribute("cartItems", cartItems);

        // -----------------------------
        // 💰 TOTAL PRICE CALCULATION
        // -----------------------------
        double total = cartItems.stream()
                .mapToDouble(i -> i.getProduct().getDiscountPrice() * i.getQuantity())
                .sum();

        // 🟦 APPLY COUPON (if exists)
        Integer couponDiscount = (Integer) session.getAttribute("coupon");
        String couponCode = (String) session.getAttribute("couponCode");

        if (couponDiscount != null) {
            model.addAttribute("couponDiscount", couponDiscount);
            model.addAttribute("couponCode", couponCode);

            total -= couponDiscount;
            if (total < 0) total = 0;
        }

        model.addAttribute("finalAmount", total);

        return "checkout"; 
    }
    
    
    @GetMapping("/payment")
    public String paymentPage(@RequestParam double amount,
                              @RequestParam String method,
                              Model model) {
        model.addAttribute("amount", amount);
        model.addAttribute("method", method);

        return "payment/payment-gateway";
    }
    
    @Autowired
    private OrderRepository orderRepository;

    @PostMapping("/place-order")
    public String placeOrder(
            @RequestParam String fullName,
            @RequestParam String mobile,
            @RequestParam String street,
            @RequestParam String city,
            @RequestParam String pincode,
            @RequestParam double amount,
            HttpSession session) {

        User user = (User) session.getAttribute("user");

        Order order = new Order();
        order.setCustomerName(fullName);
        order.setMobile(mobile);
        order.setAddress(street + ", " + city + " - " + pincode);
        order.setTotalAmount(amount);
        order.setPaymentMethod("COD");
        order.setStatus("PLACED");
        order.setOrderDate(LocalDateTime.now());
        order.setUser(user);

        orderRepository1.save(order);

        return "redirect:/order-success/" + order.getId();
    }

    @GetMapping("/order-success/{id}")
    public String orderSuccess(@PathVariable Long id, Model model) {
        model.addAttribute("order", orderRepository1.findById(id).orElseThrow());
        return "order-success";
    }
   
}
