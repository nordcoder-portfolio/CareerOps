package com.careerops.common.security;

import java.util.Optional;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {

    public Optional<CurrentUser> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Optional.empty();
        }

        Object principal = authentication.getPrincipal();
        return principal instanceof CurrentUser currentUser
                ? Optional.of(currentUser)
                : Optional.empty();
    }

    public CurrentUser requireCurrentUser() {
        return getCurrentUser()
                .orElseThrow(() -> new InsufficientAuthenticationException("Authentication is required"));
    }
}
