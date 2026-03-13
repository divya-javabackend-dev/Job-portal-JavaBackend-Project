package com.jobportal.dto.request;

import com.jobportal.entity.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

// FILE: src/main/java/com/jobportal/dto/request/StatusUpdateRequest.java

@Data
public class StatusUpdateRequest {

    @NotNull(message = "Status is required")
    private ApplicationStatus status;
}
