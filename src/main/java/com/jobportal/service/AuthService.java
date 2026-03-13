package com.jobportal.service;

import com.jobportal.dto.request.LoginRequest;
import com.jobportal.dto.request.SignupRequest;
import com.jobportal.dto.response.ApiResponse;
import com.jobportal.dto.response.JwtResponse;
import com.jobportal.entity.Role;
import com.jobportal.entity.User;
import com.jobportal.exception.BadRequestException;
import com.jobportal.repository.UserRepository;
import com.jobportal.security.JwtTokenProvider;
import com.jobportal.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// =====================================================
// FILE: src/main/java/com/jobportal/service/AuthService.java
//
// CONCEPT: Authentication vs Authorization + Password encoding
//          (Madan Reddy - Security section)
//
// REGISTER FLOW:
//   Input → Validate → Check email unique → BCrypt encode password → Save → Send email
//
// LOGIN FLOW:
//   Input → AuthenticationManager.authenticate() → Generate JWT → Return token
//
// @Transactional on register:
//   If anything fails (DB save, email), entire operation rolls back
//   No partial saves — data integrity guaranteed
// =====================================================

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final EmailService emailService;

    @Transactional
    public ApiResponse register(SignupRequest request) {

        // Business Rule: Email must be unique
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email '" + request.getEmail() + "' is already registered");
        }

        // Business Rule: Cannot self-register as ADMIN
        if (request.getRole() == Role.ADMIN) {
            throw new BadRequestException("Cannot register with ADMIN role");
        }

        User user = User.builder()
            .name(request.getName())
            .email(request.getEmail().toLowerCase())
            .password(passwordEncoder.encode(request.getPassword())) // BCrypt hash
            .role(request.getRole())
            .isActive(true)
            .build();

        userRepository.save(user);
        log.info("New user registered: {} ({})", user.getEmail(), user.getRole());

        // Send welcome email asynchronously — won't delay API response
        emailService.sendWelcomeEmail(user.getEmail(), user.getName());

        return new ApiResponse(true, "Registration successful! Welcome to Job Portal.");
    }

    public JwtResponse login(LoginRequest request) {

        // Spring Security verifies email + BCrypt password match
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                request.getEmail().toLowerCase(),
                request.getPassword()
            )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        User user = userRepository.findByEmail(userPrincipal.getEmail()).orElseThrow();

        log.info("User logged in: {}", user.getEmail());

        return JwtResponse.builder()
            .token(jwt)
            .type("Bearer")
            .userId(user.getId())
            .name(user.getName())
            .email(user.getEmail())
            .role(user.getRole())
            .build();
    }
}
