package com.eventbooking.model;

/**
 * Enum representing different user roles in the system
 * 
 * This enum defines the available roles that users can have:
 * - USER: Regular user who can book events
 * - ORGANIZER: User who can create and manage events
 * - ADMIN: Administrator with full system access
 */
public enum UserRole {
    USER("ROLE_USER"),
    ORGANIZER("ROLE_ORGANIZER"),
    ADMIN("ROLE_ADMIN");

    private final String authority;

    UserRole(String authority) {
        this.authority = authority;
    }

    public String getAuthority() {
        return authority;
    }

    @Override
    public String toString() {
        return this.name();
    }
}
