package com.jobportal.dto.request;

import com.jobportal.entity.Role;
import jakarta.validation.constraints.*;
import lombok.Data;

// =====================================================
// FILE: src/main/java/com/jobportal/dto/request/SignupRequest.java
// CONCEPT: Validations (Madan Reddy - Production-Ready Features)
// =====================================================

@Data
public class SignupRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be 2-100 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @NotNull(message = "Role is required")
    private Role role;
}
