package com.ecommerce.clickkart.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @Min(value = 1, message = "Rating must be 1-5") @Max(value = 5, message = "Rating must be 1-5") int rating,
        @Size(max = 1000) String comment) {
}
