package com.jobportal.security;

import com.jobportal.config.AppProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Base64;
import java.util.Date;

// =====================================================
// FILE: src/main/java/com/jobportal/security/JwtTokenProvider.java
//
// CONCEPT: JWT-based authentication (Madan Reddy - Security)
// PURPOSE: Creates and validates JWT tokens
//
// JWT STRUCTURE (3 parts separated by dots):
//   Header.Payload.Signature
//   eyJhbGci... . eyJzdWIi... . SflKxwRJ...
//
//   Header  → algorithm used (HS256)
//   Payload → claims: email, issued-at, expiry
//   Signature → Header+Payload signed with secret key
//
// FLOW:
//   Login  → generateToken() → return token to client
//   Request → validateToken() → getEmailFromToken() → load user
//
// UPDATED: Now uses AppProperties instead of @Value
//   (Madan Reddy - @ConfigurationProperties pattern)
// =====================================================

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtTokenProvider {

    private final AppProperties appProperties; // Injected via @ConfigurationProperties

    public String generateToken(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return buildToken(userPrincipal.getEmail());
    }

    public String generateTokenFromEmail(String email) {
        return buildToken(email);
    }

    private String buildToken(String email) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + appProperties.getJwt().getExpiration());

        return Jwts.builder()
            .setSubject(email)
            .setIssuedAt(now)
            .setExpiration(expiry)
            .signWith(getSigningKey(), SignatureAlgorithm.HS256)
            .compact();
    }

    public String getEmailFromToken(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(getSigningKey())
            .build()
            .parseClaimsJws(token)
            .getBody()
            .getSubject();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token);
            return true;
        } catch (MalformedJwtException ex) {
            log.error("Invalid JWT token: {}", ex.getMessage());
        } catch (ExpiredJwtException ex) {
            log.error("JWT token expired: {}", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            log.error("JWT token unsupported: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            log.error("JWT claims empty: {}", ex.getMessage());
        }
        return false;
    }

    private Key getSigningKey() {
        byte[] keyBytes = Base64.getEncoder()
            .encode(appProperties.getJwt().getSecret().getBytes());
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
