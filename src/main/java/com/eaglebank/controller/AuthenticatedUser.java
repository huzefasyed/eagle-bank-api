package com.eaglebank.controller;

import org.springframework.security.core.context.SecurityContextHolder;

final class AuthenticatedUser {

    private AuthenticatedUser() {
    }

    static String currentUserId() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
