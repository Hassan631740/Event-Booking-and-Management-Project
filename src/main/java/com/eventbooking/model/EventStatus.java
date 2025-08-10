package com.eventbooking.model;

/**
 * Enum representing different event statuses
 * 
 * This enum defines the available statuses that events can have:
 * - UPCOMING: Event is scheduled and available for booking
 * - SOLD_OUT: Event is fully booked
 * - CANCELLED: Event has been cancelled
 * - COMPLETED: Event has finished
 * - DRAFT: Event is being prepared (not yet published)
 */
public enum EventStatus {
    UPCOMING("Upcoming"),
    SOLD_OUT("Sold Out"),
    CANCELLED("Cancelled"),
    COMPLETED("Completed"),
    DRAFT("Draft");

    private final String displayName;

    EventStatus(String displayName) {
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
