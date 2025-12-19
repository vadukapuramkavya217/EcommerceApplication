package com.project.controller;

import com.project.entity.CartItem;
import com.project.entity.Coupon;
import com.project.entity.Product;
import com.project.repository.CouponRepository;
import com.project.repository.ProductRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CouponRepository couponRepository;

    // ---------------------------------------------------
    // Get Cart from session OR create new
    // ---------------------------------------------------
    private Map<Long, CartItem> getCart(HttpSession session) {
        Map<Long, CartItem> cart = (Map<Long, CartItem>) session.getAttribute("cart");

        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute("cart", cart);
        }

        return cart;
    }

    // ---------------------------------------------------
    // Update navbar cart count
    // ---------------------------------------------------
    private void updateCartCount(HttpSession session) {
        Map<Long, CartItem> cart = getCart(session);

        int count = cart.values()
                .stream()
                .mapToInt(CartItem::getQuantity)
                .sum();

        session.setAttribute("cartCount", count);
    }

    // ---------------------------------------------------
    // ADD product to cart
    // ---------------------------------------------------
    @PostMapping("/add")
    public String addToCart(@RequestParam Long productId,
                            HttpSession session,
                            HttpServletRequest request) {

        // Login check
        if (session.getAttribute("user") == null) {
            session.setAttribute("redirectAfterLogin", "/cart");
            return "redirect:/login";
        }

        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) return "redirect:/products";

        Map<Long, CartItem> cart = getCart(session);

        if (cart.containsKey(productId)) {
            CartItem item = cart.get(productId);
            item.setQuantity(item.getQuantity() + 1);
        } else {
            cart.put(productId, new CartItem(product, 1));
        }

        updateCartCount(session);

        return "redirect:" + request.getHeader("Referer");
    }

    // ---------------------------------------------------
    // VIEW CART
    // ---------------------------------------------------
    @GetMapping
    public String viewCart(HttpSession session, Model model) {

        // login required
        if (session.getAttribute("user") == null) {
            session.setAttribute("redirectAfterLogin", "/cart");
            return "redirect:/login";
        }

        Map<Long, CartItem> cart = getCart(session);
        List<CartItem> cartItems = new ArrayList<>(cart.values());

        model.addAttribute("cartItems", cartItems);

        int totalItems = cartItems.stream().mapToInt(CartItem::getQuantity).sum();
        model.addAttribute("totalItems", totalItems);

        double originalTotal = cartItems.stream()
                .mapToDouble(i -> i.getProduct().getOriginalPrice() * i.getQuantity())
                .sum();

        double discountTotal = cartItems.stream()
                .mapToDouble(i -> i.getProduct().getDiscountPrice() * i.getQuantity())
                .sum();

        double productSavings = originalTotal - discountTotal;

        model.addAttribute("originalTotal", originalTotal);
        model.addAttribute("savings", productSavings);

        // -------------------- COUPON APPLY --------------------
        Integer couponDiscount = (Integer) session.getAttribute("coupon");
        String couponCode = (String) session.getAttribute("couponCode");

        if (couponDiscount != null) {
            discountTotal -= couponDiscount;
            if (discountTotal < 0) discountTotal = 0;

            model.addAttribute("couponDiscount", couponDiscount);
            model.addAttribute("couponCode", couponCode);
        }

        model.addAttribute("finalAmount", discountTotal);

        // Send active coupons to dropdown
        model.addAttribute("coupons", couponRepository.findByActiveTrue());

        return "cart";
    }

    // ---------------------------------------------------
    // UPDATE QTY
    // ---------------------------------------------------
    @PostMapping("/update")
    public String updateQty(@RequestParam Long productId,
                            @RequestParam int qtyChange,
                            HttpSession session,
                            HttpServletRequest request) {

        Map<Long, CartItem> cart = getCart(session);

        if (cart.containsKey(productId)) {
            CartItem item = cart.get(productId);
            int newQty = item.getQuantity() + qtyChange;

            if (newQty <= 0) cart.remove(productId);
            else item.setQuantity(newQty);
        }

        updateCartCount(session);

        return "redirect:" + request.getHeader("Referer");
    }

    // ---------------------------------------------------
    // REMOVE ITEM FROM CART
    // ---------------------------------------------------
    @PostMapping("/remove")
    public String removeItem(@RequestParam Long productId,
                             HttpSession session,
                             HttpServletRequest request) {

        Map<Long, CartItem> cart = getCart(session);
        cart.remove(productId);

        updateCartCount(session);

        return "redirect:" + request.getHeader("Referer");
    }

    // ---------------------------------------------------
    // APPLY COUPON
    // ---------------------------------------------------
    @PostMapping("/apply-coupon")
    public String applyCoupon(@RequestParam String code,
                              HttpSession session,
                              HttpServletRequest request) {

        Coupon coupon = couponRepository.findByCodeIgnoreCase(code);

        if (coupon != null && coupon.isActive()) {
            session.setAttribute("coupon", coupon.getDiscount());
            session.setAttribute("couponCode", coupon.getCode());
        }

        return "redirect:" + request.getHeader("Referer");
    }

    // ---------------------------------------------------
    // REMOVE COUPON
    // ---------------------------------------------------
    @PostMapping("/remove-coupon")
    public String removeCoupon(HttpSession session, HttpServletRequest request) {

        session.removeAttribute("coupon");
        session.removeAttribute("couponCode");

        return "redirect:" + request.getHeader("Referer");
    }

   
}
