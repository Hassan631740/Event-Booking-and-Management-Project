package com.eventbooking.model;

/**
 * Enum representing different booking statuses
 * 
 * This enum defines the available statuses that bookings can have:
 * - PENDING: Booking is being processed
 * - CONFIRMED: Booking has been confirmed
 * - CANCELLED: Booking has been cancelled
 * - COMPLETED: Event has finished and booking is complete
 */
public enum BookingStatus {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    CANCELLED("Cancelled"),
    COMPLETED("Completed");

    private final String displayName;

    BookingStatus(String displayName) {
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
