package com.jobportal.dto.response;

import lombok.*;

// FILE: src/main/java/com/jobportal/dto/response/ApiResponse.java
// PURPOSE: Standard wrapper for ALL API responses — consistent format

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ApiResponse {
    private boolean success;
    private String message;
    private Object data;

    public ApiResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
}
