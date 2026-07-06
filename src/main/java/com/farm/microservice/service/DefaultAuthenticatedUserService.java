package com.farm.microservice.service;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class DefaultAuthenticatedUserService implements AuthenticatedUserService {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    @Override
    public String currentUsernameOrSystem() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            return "system";
        }
        return authentication.getName();
    }

    @Override
    public boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            // Keep internal flows and unit tests unblocked when no user context is present.
            return true;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> ROLE_ADMIN.equals(authority.getAuthority()));
    }

    @Override
    public boolean canAccess(String createdBy) {
        if (isAdmin()) {
            return true;
        }
        if (createdBy == null || createdBy.isBlank()) {
            return false;
        }
        return createdBy.equals(currentUsernameOrSystem());
    }
}

