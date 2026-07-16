package com.learning.platform.security;

import com.learning.platform.enums.UserRole;

public class AuthUser {

    private final Long userId;
    private final String username;
    private final UserRole role;

    public AuthUser(Long userId, String username, UserRole role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public UserRole getRole() {
        return role;
    }
}
