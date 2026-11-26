package com.intellihire.model;

/**
 * Lifecycle stages for job applications:
 * SUBMITTED -> UNDER_REVIEW -> SHORTLISTED -> INTERVIEW -> SELECTED (or REJECTED at any stage).
 */
public enum ApplicationStatus {
    SUBMITTED("Submitted"),
    UNDER_REVIEW("Under Review"),
    SHORTLISTED("Shortlisted"),
    INTERVIEW("Interview"),
    SELECTED("Selected"),
    REJECTED("Rejected");

    private final String displayName;

    ApplicationStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ApplicationStatus fromString(String statusStr) {
        if (statusStr == null) return SUBMITTED;
        try {
            return ApplicationStatus.valueOf(statusStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            for (ApplicationStatus status : values()) {
                if (status.displayName.equalsIgnoreCase(statusStr.trim())) {
                    return status;
                }
            }
            return SUBMITTED;
        }
    }

    /**
     * Checks if transitioning from current status to target status is valid.
     */
    public boolean canTransitionTo(ApplicationStatus target) {
        if (this == target) return true;
        if (target == REJECTED) {
            // Can reject at any point before final selection
            return this != SELECTED;
        }

        return switch (this) {
            case SUBMITTED -> target == UNDER_REVIEW;
            case UNDER_REVIEW -> target == SHORTLISTED;
            case SHORTLISTED -> target == INTERVIEW;
            case INTERVIEW -> target == SELECTED;
            case SELECTED, REJECTED -> false;
        };
    }
}
