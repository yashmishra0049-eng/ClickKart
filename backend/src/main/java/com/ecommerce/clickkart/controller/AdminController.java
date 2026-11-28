package com.ecommerce.clickkart.controller;

import com.ecommerce.clickkart.dto.OrderDto;
import com.ecommerce.clickkart.dto.StatsDto;
import com.ecommerce.clickkart.dto.StatusRequest;
import com.ecommerce.clickkart.service.AdminService;
import com.ecommerce.clickkart.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** All routes under /api/admin are restricted to the ADMIN role in SecurityConfig. */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final OrderService orderService;

    public AdminController(AdminService adminService, OrderService orderService) {
        this.adminService = adminService;
        this.orderService = orderService;
    }

    @GetMapping("/stats")
    public StatsDto stats() {
        return adminService.stats();
    }

    @GetMapping("/orders")
    public List<OrderDto> orders() {
        return orderService.listAll();
    }

    @PutMapping("/orders/{id}/status")
    public OrderDto updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return orderService.updateStatus(id, request.status());
    }
}
