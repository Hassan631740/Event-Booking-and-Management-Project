package com.eventbooking.model;

/**
 * Enum representing different payment statuses
 * 
 * This enum defines the available payment statuses:
 * - PENDING: Payment is pending
 * - PAID: Payment has been completed
 * - FAILED: Payment has failed
 * - REFUNDED: Payment has been refunded
 * - CANCELLED: Payment has been cancelled
 */
public enum PaymentStatus {
    PENDING("Pending"),
    PAID("Paid"),
    FAILED("Failed"),
    REFUNDED("Refunded"),
    CANCELLED("Cancelled");

    private final String displayName;

    PaymentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return this.displayName;
    }
}
