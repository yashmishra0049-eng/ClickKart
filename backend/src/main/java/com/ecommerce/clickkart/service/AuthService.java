package com.ecommerce.clickkart.service;

import com.ecommerce.clickkart.config.JwtService;
import com.ecommerce.clickkart.dto.AuthResponse;
import com.ecommerce.clickkart.dto.LoginRequest;
import com.ecommerce.clickkart.dto.RegisterRequest;
import com.ecommerce.clickkart.entity.Role;
import com.ecommerce.clickkart.entity.User;
import com.ecommerce.clickkart.exception.ConflictException;
import com.ecommerce.clickkart.exception.UnauthorizedException;
import com.ecommerce.clickkart.repository.UserRepository;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String dummyHash;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        // used to keep login timing similar whether or not the email exists
        this.dummyHash = passwordEncoder.encode("not-a-real-password");
    }

    static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = normalize(req.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email already registered");
        }
        // Public registration can only ever create normal customers.
        User user = new User(req.name().trim(), email, passwordEncoder.encode(req.password()), Role.USER);
        userRepository.save(user);
        return new AuthResponse(jwtService.generateToken(user), Mapper.toDto(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(normalize(req.email())).orElse(null);
        boolean ok = passwordEncoder.matches(req.password(), user != null ? user.getPassword() : dummyHash);
        if (user == null || !ok) {
            throw new UnauthorizedException("Invalid email or password");
        }
        return new AuthResponse(jwtService.generateToken(user), Mapper.toDto(user));
    }
}
