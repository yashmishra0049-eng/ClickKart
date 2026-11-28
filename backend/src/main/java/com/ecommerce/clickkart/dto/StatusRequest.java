package com.ecommerce.clickkart.dto;

import com.ecommerce.clickkart.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull(message = "status is required") OrderStatus status) {
}
