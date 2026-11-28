package com.ecommerce.clickkart.service;

import com.ecommerce.clickkart.entity.User;
import com.ecommerce.clickkart.exception.UnauthorizedException;
import com.ecommerce.clickkart.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User require(Authentication auth) {
        if (auth == null || auth.getName() == null) {
            throw new UnauthorizedException("Please log in");
        }
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new UnauthorizedException("Please log in again"));
    }
}
