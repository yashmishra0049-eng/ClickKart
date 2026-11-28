package com.ecommerce.clickkart.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "Product name is required") @Size(max = 200) String name,
        @Size(max = 2000) String description,
        @Size(max = 100) String brand,
        @NotBlank(message = "Category is required") @Size(max = 100) String category,
        @NotNull(message = "Price is required") @DecimalMin(value = "0.01", message = "Price must be greater than 0") BigDecimal price,
        @DecimalMin(value = "0.01", message = "MRP must be greater than 0") BigDecimal mrp,
        @NotNull(message = "Stock is required") @Min(value = 0, message = "Stock cannot be negative") Integer stock,
        @Size(max = 1000) String imageUrl) {
}
