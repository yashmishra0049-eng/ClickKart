package com.ecommerce.clickkart.dto;

import java.math.BigDecimal;

public record ProductDto(
        Long id, String name, String description, String brand, String category,
        BigDecimal price, BigDecimal mrp, int discountPercent, int stock,
        String imageUrl, double rating, int ratingCount) {
}
