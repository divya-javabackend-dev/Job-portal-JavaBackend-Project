package com.jobportal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;

import com.jobportal.config.AppProperties;

// =====================================================
// FILE: src/main/java/com/jobportal/JobPortalApplication.java
// PURPOSE: Main entry point — Spring Boot starts here
//
// ANNOTATIONS EXPLAINED:
//   @SpringBootApplication     → Enables auto-configuration + component scanning
//   @EnableConfigurationProperties → Activates AppProperties (@ConfigurationProperties)
//   @EnableCaching             → Activates @Cacheable, @CacheEvict annotations
//   @EnableAsync               → Activates @Async on EmailService methods
// =====================================================

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
@EnableCaching
@EnableAsync
public class JobPortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(JobPortalApplication.class, args);
        System.out.println("✅ Job Portal API started!");
        System.out.println("📖 Swagger UI: http://localhost:8080/swagger-ui.html");
        System.out.println("❤️  Health Check: http://localhost:8080/actuator/health");
    }
}
