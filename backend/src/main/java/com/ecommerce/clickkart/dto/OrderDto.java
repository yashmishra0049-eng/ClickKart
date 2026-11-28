package com.ecommerce.clickkart.dto;

import com.ecommerce.clickkart.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderDto(Long id, OrderStatus status, BigDecimal subtotal, BigDecimal shippingFee, BigDecimal total,
                       String shippingName, String phone, String address, String paymentMethod, Instant createdAt,
                       String customerName, String customerEmail, List<OrderItemDto> items) {
}
