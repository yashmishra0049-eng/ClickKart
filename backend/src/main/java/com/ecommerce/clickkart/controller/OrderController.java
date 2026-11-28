package com.ecommerce.clickkart.controller;

import com.ecommerce.clickkart.dto.OrderDto;
import com.ecommerce.clickkart.dto.OrderRequest;
import com.ecommerce.clickkart.service.CurrentUserService;
import com.ecommerce.clickkart.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final CurrentUserService currentUser;

    public OrderController(OrderService orderService, CurrentUserService currentUser) {
        this.orderService = orderService;
        this.currentUser = currentUser;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto place(@Valid @RequestBody OrderRequest request, Authentication auth) {
        return orderService.place(currentUser.require(auth), request);
    }

    @GetMapping
    public List<OrderDto> mine(Authentication auth) {
        return orderService.listMine(currentUser.require(auth));
    }

    @GetMapping("/{id}")
    public OrderDto get(@PathVariable Long id, Authentication auth) {
        return orderService.getMine(currentUser.require(auth), id);
    }

    @PostMapping("/{id}/cancel")
    public OrderDto cancel(@PathVariable Long id, Authentication auth) {
        return orderService.cancelMine(currentUser.require(auth), id);
    }
}
