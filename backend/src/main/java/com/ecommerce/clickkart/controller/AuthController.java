package com.ecommerce.clickkart.controller;

import com.ecommerce.clickkart.dto.AuthResponse;
import com.ecommerce.clickkart.dto.LoginRequest;
import com.ecommerce.clickkart.dto.RegisterRequest;
import com.ecommerce.clickkart.dto.UserDto;
import com.ecommerce.clickkart.service.AuthService;
import com.ecommerce.clickkart.service.CurrentUserService;
import com.ecommerce.clickkart.service.Mapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final CurrentUserService currentUser;

    public AuthController(AuthService authService, CurrentUserService currentUser) {
        this.authService = authService;
        this.currentUser = currentUser;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserDto me(Authentication auth) {
        return Mapper.toDto(currentUser.require(auth));
    }
}
