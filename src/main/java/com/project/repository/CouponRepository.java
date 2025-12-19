package com.project.repository;

import com.project.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CouponRepository extends JpaRepository<Coupon, Long> {

    // Get only active coupons
    List<Coupon> findByActiveTrue();

    // Find coupon by code (case-insensitive)
    Coupon findByCodeIgnoreCase(String code);
}
