package com.jobportal.security;

import com.jobportal.entity.User;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

// =====================================================
// FILE: src/main/java/com/jobportal/security/UserPrincipal.java
//
// CONCEPT: Authentication vs Authorization (Madan Reddy - Security)
// PURPOSE: Bridges our User entity with Spring Security's UserDetails interface
//
// WHY NEEDED:
//   Spring Security doesn't know about our User class.
//   It works with UserDetails interface.
//   This class wraps our User and implements UserDetails.
//
// ROLE PREFIX:
//   Spring Security expects roles as "ROLE_EMPLOYER", "ROLE_JOBSEEKER"
//   So we prefix our Role enum values with "ROLE_"
//   Then @PreAuthorize("hasRole('EMPLOYER')") works correctly
// =====================================================

@Data
@AllArgsConstructor
public class UserPrincipal implements UserDetails {

    private Long id;
    private String name;
    private String email;
    private String password;
    private Collection<? extends GrantedAuthority> authorities;

    public static UserPrincipal create(User user) {
        List<GrantedAuthority> authorities = List.of(
            new SimpleGrantedAuthority("ROLE_" + user.getRole().name())
        );
        return new UserPrincipal(
            user.getId(), user.getName(), user.getEmail(),
            user.getPassword(), authorities
        );
    }

    @Override
    public String getUsername() { return email; } // We use email as username

    @Override public boolean isAccountNonExpired()     { return true; }
    @Override public boolean isAccountNonLocked()      { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled()               { return true; }
}
