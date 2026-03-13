package com.jobportal.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

// =====================================================
// FILE: src/main/java/com/jobportal/config/SwaggerConfig.java
// PURPOSE: Configures Swagger UI with JWT auth support
//          Access at: http://localhost:8080/swagger-ui.html
// =====================================================

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Job Portal API",
        version = "1.0.0",
        description = "Production-grade Job Portal REST API — Built with Spring Boot 3 + JWT",
        contact = @Contact(name = "Job Portal Team", email = "admin@jobportal.com")
    )
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    in = SecuritySchemeIn.HEADER,
    description = "Paste your JWT token here (without 'Bearer ' prefix)"
)
public class SwaggerConfig {
}
