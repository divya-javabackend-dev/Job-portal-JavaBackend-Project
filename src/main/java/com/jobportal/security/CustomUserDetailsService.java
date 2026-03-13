package com.jobportal.security;

import com.jobportal.entity.User;
import com.jobportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// =====================================================
// FILE: src/main/java/com/jobportal/security/CustomUserDetailsService.java
//
// CONCEPT: Security filter chain (Madan Reddy - Security)
// PURPOSE: Spring Security calls this to load user during authentication
//          and during JWT token validation on every request
// =====================================================

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException(
                "User not found with email: " + email
            ));
        return UserPrincipal.create(user);
    }
}
