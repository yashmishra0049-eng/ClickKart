package com.ecommerce.clickkart.controller;

import com.ecommerce.clickkart.dto.ProductDto;
import com.ecommerce.clickkart.service.CurrentUserService;
import com.ecommerce.clickkart.service.WishlistService;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;
    private final CurrentUserService currentUser;

    public WishlistController(WishlistService wishlistService, CurrentUserService currentUser) {
        this.wishlistService = wishlistService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<ProductDto> list(Authentication auth) {
        return wishlistService.list(currentUser.require(auth));
    }

    @PostMapping("/{productId}")
    public List<ProductDto> add(@PathVariable Long productId, Authentication auth) {
        return wishlistService.add(currentUser.require(auth), productId);
    }

    @DeleteMapping("/{productId}")
    public List<ProductDto> remove(@PathVariable Long productId, Authentication auth) {
        return wishlistService.remove(currentUser.require(auth), productId);
    }
}
