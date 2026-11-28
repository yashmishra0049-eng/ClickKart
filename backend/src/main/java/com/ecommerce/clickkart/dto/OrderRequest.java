package com.ecommerce.clickkart.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record OrderRequest(
        @NotBlank(message = "Name is required") @Size(max = 100) String shippingName,
        @NotBlank(message = "Phone is required") @Pattern(regexp = "\\d{10}", message = "Phone must be 10 digits") String phone,
        @NotBlank(message = "Address is required") @Size(max = 500) String address,
        @NotBlank(message = "Payment method is required")
        @Pattern(regexp = "COD|UPI|CARD", message = "Payment method must be COD, UPI or CARD") String paymentMethod) {
}
