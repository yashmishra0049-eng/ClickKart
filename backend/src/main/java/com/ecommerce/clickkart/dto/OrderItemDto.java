package com.ecommerce.clickkart.dto;

import java.math.BigDecimal;

public record OrderItemDto(Long productId, String productName, String imageUrl,
                           BigDecimal unitPrice, int quantity, BigDecimal lineTotal) {
}
