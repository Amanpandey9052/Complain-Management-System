package com.college.complaint.enums;

import com.college.complaint.exception.InvalidComplaintStatusException;

/**
 * Lifecycle statuses for a campus complaint.
 */
public enum ComplaintStatus {
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved"),
    ESCALATED("Escalated");

    private final String displayName;

    ComplaintStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Parses a status string matching either the enum name or display label (case-insensitive).
     */
    public static ComplaintStatus fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidComplaintStatusException("Complaint status must not be blank");
        }
        String normalized = value.trim();
        for (ComplaintStatus status : values()) {
            if (status.name().equalsIgnoreCase(normalized.replace(' ', '_'))
                    || status.displayName.equalsIgnoreCase(normalized)) {
                return status;
            }
        }
        throw new InvalidComplaintStatusException("Invalid complaint status: " + value);
    }
}
