package com.jobportal.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

// FILE: src/main/java/com/jobportal/dto/request/ApplicationRequest.java

@Data
public class ApplicationRequest {

    @NotNull(message = "Job ID is required")
    private Long jobId;
}
