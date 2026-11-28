package com.ecommerce.clickkart.dto;

import com.ecommerce.clickkart.entity.Role;

public record UserDto(Long id, String name, String email, Role role) {
}
