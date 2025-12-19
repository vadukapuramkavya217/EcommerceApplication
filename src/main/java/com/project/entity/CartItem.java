package com.project.entity;

import java.math.BigDecimal;

public class CartItem {

    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }

    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getTotalPrice() {
        return BigDecimal.valueOf(product.getDiscountPrice())
                         .multiply(BigDecimal.valueOf(quantity));
    }

    public BigDecimal getTotalOriginalPrice() {
        return BigDecimal.valueOf(product.getOriginalPrice())
                         .multiply(BigDecimal.valueOf(quantity));
    }
}
