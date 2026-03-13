package com.jobportal.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

// =====================================================
// FILE: src/main/java/com/jobportal/config/AppProperties.java
//
// CONCEPT: @ConfigurationProperties (Madan Reddy - Profiles & Config Management)
// PURPOSE: Binds all app.* properties from application.properties
//          into a strongly-typed Java class.
//
// WHY THIS IS BETTER than @Value:
//   @Value("${app.jwt.secret}")  ← scattered across files, hard to manage
//   @ConfigurationProperties     ← all config in ONE place, type-safe, testable
//
// HOW IT WORKS:
//   app.jwt.secret=xyz   →  appProperties.getJwt().getSecret()
//   app.jwt.expiration=x →  appProperties.getJwt().getExpiration()
// =====================================================

@Data
@Configuration
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Jwt jwt = new Jwt();

    @Data
    public static class Jwt {
        private String secret;
        private long expiration;
    }
}
