package com.bloodlink.enums;

public enum Role {
    ROLE_DONOR,
    ROLE_RECIPIENT,
    ROLE_ADMIN;

    public static Role fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            return ROLE_DONOR;
        }
        String normalized = value.trim().toUpperCase();
        if (!normalized.startsWith("ROLE_")) {
            normalized = "ROLE_" + normalized;
        }
        for (Role role : values()) {
            if (role.name().equalsIgnoreCase(normalized)) {
                return role;
            }
        }
        return ROLE_DONOR;
    }
}
