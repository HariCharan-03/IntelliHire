package com.intellihire.model;

/**
 * Roles supported within the IntelliHire platform.
 */
public enum UserRole {
    STUDENT,
    RECRUITER,
    ADMIN;

    public static UserRole fromString(String roleStr) {
        if (roleStr == null) return STUDENT;
        try {
            return UserRole.valueOf(roleStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return STUDENT;
        }
    }
}
