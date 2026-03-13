package com.jobportal.dto.response;

import com.jobportal.entity.Role;
import lombok.*;

// FILE: src/main/java/com/jobportal/dto/response/JwtResponse.java

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private Long userId;
    private String name;
    private String email;
    private Role role;
}
