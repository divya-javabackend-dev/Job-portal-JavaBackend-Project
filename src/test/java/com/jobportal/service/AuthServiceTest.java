package com.jobportal.service;

import com.jobportal.dto.request.SignupRequest;
import com.jobportal.dto.response.ApiResponse;
import com.jobportal.entity.Role;
import com.jobportal.entity.User;
import com.jobportal.exception.BadRequestException;
import com.jobportal.repository.UserRepository;
import com.jobportal.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

// =====================================================
// FILE: src/test/java/com/jobportal/service/AuthServiceTest.java
// CONCEPT: Unit Testing with Mockito (Madan Reddy - Testing)
// =====================================================

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtTokenProvider tokenProvider;
    @Mock private EmailService emailService;

    @InjectMocks
    private AuthService authService;

    private SignupRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new SignupRequest();
        validRequest.setName("John Doe");
        validRequest.setEmail("john@example.com");
        validRequest.setPassword("password123");
        validRequest.setRole(Role.JOBSEEKER);
    }

    @Test
    void register_WithValidData_ShouldSucceed() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(new User());

        ApiResponse response = authService.register(validRequest);

        assertThat(response.isSuccess()).isTrue();
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
        verify(emailService).sendWelcomeEmail(anyString(), anyString());
    }

    @Test
    void register_WithDuplicateEmail_ShouldThrow() {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(validRequest))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("already registered");

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_AsAdmin_ShouldThrow() {
        validRequest.setRole(Role.ADMIN);

        assertThatThrownBy(() -> authService.register(validRequest))
            .isInstanceOf(BadRequestException.class)
            .hasMessageContaining("ADMIN");
    }

    @Test
    void register_ShouldLowercaseEmail() {
        validRequest.setEmail("JOHN@EXAMPLE.COM");
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        authService.register(validRequest);

        verify(userRepository).save(argThat(u -> u.getEmail().equals("john@example.com")));
    }
}
