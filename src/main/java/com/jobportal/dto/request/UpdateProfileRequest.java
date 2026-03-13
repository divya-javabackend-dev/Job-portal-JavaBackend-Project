package com.jobportal.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

// FILE: src/main/java/com/jobportal/dto/request/UpdateProfileRequest.java

@Data
public class UpdateProfileRequest {

    @Size(min = 2, max = 100, message = "Name must be 2-100 characters")
    private String name;

    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
}
