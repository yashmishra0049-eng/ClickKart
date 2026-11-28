package com.ecommerce.clickkart.dto;

import java.math.BigDecimal;

public record CartItemDto(ProductDto product, int quantity, BigDecimal lineTotal) {
}
