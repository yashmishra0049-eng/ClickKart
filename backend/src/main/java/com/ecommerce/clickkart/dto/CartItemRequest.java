package com.ecommerce.clickkart.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CartItemRequest(
        @NotNull(message = "productId is required") Long productId,
        @Min(value = 1, message = "Quantity must be at least 1") @Max(value = 100) int quantity) {
}
