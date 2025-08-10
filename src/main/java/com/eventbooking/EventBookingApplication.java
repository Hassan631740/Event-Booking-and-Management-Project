package com.eventbooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Main Spring Boot Application class for Event Booking and Management System
 * 
 * This application provides a complete event booking solution with:
 * - User authentication and authorization
 * - Event and venue management
 * - Booking system with seat selection
 * - RESTful API with comprehensive documentation
 * - Responsive web interface
 * 
 * @author Your Name
 * @version 1.0
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableAsync
public class EventBookingApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventBookingApplication.class, args);
        System.out.println("🚀 Event Booking System is running!");
        System.out.println("📖 API Documentation: http://localhost:8080/swagger-ui.html");
        System.out.println("🌐 Frontend: http://localhost:8080");
        System.out.println("🔗 API Base URL: http://localhost:8080/api/v1");
    }
}
