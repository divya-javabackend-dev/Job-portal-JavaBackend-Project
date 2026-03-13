package com.jobportal.dto.response;

import com.jobportal.entity.ApplicationStatus;
import lombok.*;
import java.time.LocalDateTime;

// FILE: src/main/java/com/jobportal/dto/response/ApplicationResponse.java

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ApplicationResponse {
    private Long id;
    private ApplicationStatus status;
    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;
    private Long jobId;
    private String jobTitle;
    private String company;
    private String location;
    private Long applicantId;
    private String applicantName;
    private String applicantEmail;
}
