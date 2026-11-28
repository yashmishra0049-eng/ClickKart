package com.ecommerce.clickkart.dto;

import java.time.Instant;

public record ReviewDto(Long id, String userName, int rating, String comment, Instant createdAt) {
}
