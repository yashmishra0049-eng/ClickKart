package com.ecommerce.clickkart.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record QuantityRequest(@Min(value = 0, message = "Quantity cannot be negative") @Max(value = 100) int quantity) {
}
