package com.ecommerce.clickkart.dto;

import java.math.BigDecimal;

public record StatsDto(long products, long users, long orders, BigDecimal revenue, long lowStock) {
}
