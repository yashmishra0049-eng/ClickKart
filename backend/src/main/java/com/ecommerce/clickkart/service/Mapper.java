package com.ecommerce.clickkart.service;

import com.ecommerce.clickkart.dto.OrderDto;
import com.ecommerce.clickkart.dto.OrderItemDto;
import com.ecommerce.clickkart.dto.ProductDto;
import com.ecommerce.clickkart.dto.ReviewDto;
import com.ecommerce.clickkart.dto.UserDto;
import com.ecommerce.clickkart.entity.Order;
import com.ecommerce.clickkart.entity.OrderItem;
import com.ecommerce.clickkart.entity.Product;
import com.ecommerce.clickkart.entity.Review;
import com.ecommerce.clickkart.entity.User;
import java.math.BigDecimal;
import java.util.List;

/** Entity -> DTO conversion. Passwords and other internals never appear in a DTO. */
public final class Mapper {

    private Mapper() {
    }

    public static UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getName(), u.getEmail(), u.getRole());
    }

    public static ProductDto toDto(Product p) {
        return new ProductDto(p.getId(), p.getName(), p.getDescription(), p.getBrand(), p.getCategory(),
                p.getPrice(), p.getMrp(), p.getDiscountPercent(), p.getStock(), p.getImageUrl(),
                p.getRatingAvg(), p.getRatingCount());
    }

    public static ReviewDto toDto(Review r) {
        return new ReviewDto(r.getId(), r.getUser().getName(), r.getRating(), r.getComment(), r.getCreatedAt());
    }

    public static OrderItemDto toDto(OrderItem i) {
        return new OrderItemDto(i.getProductId(), i.getProductName(), i.getImageUrl(), i.getUnitPrice(),
                i.getQuantity(), i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())));
    }

    public static OrderDto toDto(Order o) {
        List<OrderItemDto> items = o.getItems().stream().map(Mapper::toDto).toList();
        return new OrderDto(o.getId(), o.getStatus(), o.getSubtotal(), o.getShippingFee(), o.getTotal(),
                o.getShippingName(), o.getPhone(), o.getAddress(), o.getPaymentMethod(), o.getCreatedAt(),
                o.getUser().getName(), o.getUser().getEmail(), items);
    }
}
