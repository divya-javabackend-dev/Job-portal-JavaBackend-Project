package com.jobportal.dto.response;

import com.jobportal.entity.JobType;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// FILE: src/main/java/com/jobportal/dto/response/JobResponse.java

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class JobResponse {
    private Long id;
    private String title;
    private String description;
    private String company;
    private String location;
    private JobType jobType;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private Long postedById;
    private String postedByName;
    private String postedByEmail;
}
