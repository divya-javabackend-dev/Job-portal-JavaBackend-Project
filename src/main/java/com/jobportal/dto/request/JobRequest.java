package com.jobportal.dto.request;

import com.jobportal.entity.JobType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

// =====================================================
// FILE: src/main/java/com/jobportal/dto/request/JobRequest.java
// =====================================================

@Data
public class JobRequest {

    @NotBlank(message = "Job title is required")
    @Size(min = 3, max = 200, message = "Title must be 3-200 characters")
    private String title;

    @NotBlank(message = "Job description is required")
    private String description;

    @NotBlank(message = "Company name is required")
    @Size(max = 100, message = "Company name max 100 characters")
    private String company;

    @NotBlank(message = "Location is required")
    @Size(max = 100, message = "Location max 100 characters")
    private String location;

    @NotNull(message = "Job type is required")
    private JobType jobType;

    @DecimalMin(value = "0.0", message = "Salary cannot be negative")
    private BigDecimal salaryMin;

    @DecimalMin(value = "0.0", message = "Salary cannot be negative")
    private BigDecimal salaryMax;
}
