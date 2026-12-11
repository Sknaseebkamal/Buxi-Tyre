package com.buxi.tyremart.security;

import org.springframework.security.core.Authentication;

import java.util.UUID;

public final class AuthUtils {
    private AuthUtils() {
    }

    public static UUID userId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalArgumentException("Authentication required");
        }
        return UUID.fromString(authentication.getName());
    }
}
