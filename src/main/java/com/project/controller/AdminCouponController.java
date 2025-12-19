package com.project.controller;

import com.project.entity.Coupon;
import com.project.repository.CouponRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/coupons")
public class AdminCouponController {

    private final CouponRepository couponRepo;

    public AdminCouponController(CouponRepository couponRepo) {
        this.couponRepo = couponRepo;
    }

    // Show all coupons
    @GetMapping
    public String listCoupons(Model model) {
        model.addAttribute("coupons", couponRepo.findAll());
        return "admin/coupons";
    }

    // Add new coupon
    @PostMapping("/add")
    public String addCoupon(@RequestParam String code,
                            @RequestParam int discount,
                            @RequestParam(defaultValue = "false") boolean active) {

        Coupon c = new Coupon();
        c.setCode(code.toUpperCase());
        c.setDiscount(discount);
        c.setActive(active);

        couponRepo.save(c);

        return "redirect:/admin/coupons";
    }

    // Edit coupon (update)
    @PostMapping("/update")
    public String updateCoupon(@RequestParam Long id,
                               @RequestParam String code,
                               @RequestParam int discount,
                               @RequestParam(defaultValue = "false") boolean active) {

        Coupon c = couponRepo.findById(id).orElse(null);
        if (c != null) {
            c.setCode(code.toUpperCase());
            c.setDiscount(discount);
            c.setActive(active);
            couponRepo.save(c);
        }

        return "redirect:/admin/coupons";
    }

    // Delete coupon
    @PostMapping("/delete")
    public String deleteCoupon(@RequestParam Long id) {
        couponRepo.deleteById(id);
        return "redirect:/admin/coupons";
    }
}
