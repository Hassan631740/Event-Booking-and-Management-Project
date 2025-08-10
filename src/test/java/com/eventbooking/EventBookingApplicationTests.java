package com.eventbooking;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Basic integration test for the Event Booking Application
 * 
 * This test verifies that the Spring Boot application context loads successfully
 * and all beans are properly configured.
 */
@SpringBootTest
@ActiveProfiles("test")
class EventBookingApplicationTests {

    @Test
    void contextLoads() {
        // This test will pass if the Spring application context loads successfully
        // It verifies that all beans are properly configured and the application can start
    }
}
