package com.ecommerce.clickkart.controller;

import com.ecommerce.clickkart.dto.CartDto;
import com.ecommerce.clickkart.dto.CartItemRequest;
import com.ecommerce.clickkart.dto.QuantityRequest;
import com.ecommerce.clickkart.service.CartService;
import com.ecommerce.clickkart.service.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final CurrentUserService currentUser;

    public CartController(CartService cartService, CurrentUserService currentUser) {
        this.cartService = cartService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public CartDto get(Authentication auth) {
        return cartService.get(currentUser.require(auth));
    }

    @PostMapping("/items")
    public CartDto add(@Valid @RequestBody CartItemRequest request, Authentication auth) {
        return cartService.add(currentUser.require(auth), request.productId(), request.quantity());
    }

    @PutMapping("/items/{productId}")
    public CartDto setQuantity(@PathVariable Long productId, @Valid @RequestBody QuantityRequest request,
                               Authentication auth) {
        return cartService.setQuantity(currentUser.require(auth), productId, request.quantity());
    }

    @DeleteMapping("/items/{productId}")
    public CartDto remove(@PathVariable Long productId, Authentication auth) {
        return cartService.remove(currentUser.require(auth), productId);
    }

    @DeleteMapping
    public CartDto clear(Authentication auth) {
        return cartService.clear(currentUser.require(auth));
    }
}
