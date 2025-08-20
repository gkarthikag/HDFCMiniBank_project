package com.hdfc.minibank.domain.enums;

/**
 * AccountType enum
 *
 * Why an enum?
 * - Type-safety over string constants for allowed values.
 * - Encapsulates display names so UI and logs are human-friendly.
 * - Demonstrates Java enums (part of "Interfaces & Enums" concept).
 */
public enum AccountType {
    SAVINGS("Savings Account"),
    CURRENT("Current Account");

    private final String displayName;

    AccountType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
