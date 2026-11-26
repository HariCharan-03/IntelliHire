package com.intellihire.model;

/**
 * Account active/inactive status.
 */
public enum AccountStatus {
    ACTIVE,
    INACTIVE;

    public static AccountStatus fromString(String statusStr) {
        if (statusStr == null) return ACTIVE;
        try {
            return AccountStatus.valueOf(statusStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ACTIVE;
        }
    }
}
