package com.jobportal.dto.response;

import com.jobportal.entity.Role;
import lombok.*;
import java.time.LocalDateTime;

// FILE: src/main/java/com/jobportal/dto/response/UserResponse.java
// NOTE: Password field is deliberately EXCLUDED — never send password in response

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private Role role;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
