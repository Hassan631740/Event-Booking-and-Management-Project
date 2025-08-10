package com.eventbooking.controller;

import com.eventbooking.model.Booking;
import com.eventbooking.repository.BookingRepository;
import com.eventbooking.repository.EventRepository;
import com.eventbooking.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Booking Controller
 * 
 * Handles booking-related API endpoints with comprehensive CRUD operations,
 * booking management, and analytics capabilities.
 */
@RestController
@RequestMapping("/api/v1/bookings")
@Tag(name = "Bookings", description = "Booking management APIs")
@CrossOrigin(origins = "*")
public class BookingController {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Get all bookings with pagination
     */
    @GetMapping
    @Operation(summary = "Get all bookings", description = "Retrieve all bookings with pagination")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Bookings retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters")
    })
    public ResponseEntity<Page<Booking>> getAllBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Booking> bookings = bookingRepository.findAll(pageable);
            return ResponseEntity.ok(bookings);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get booking by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get booking by ID", description = "Retrieve a specific booking by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Booking found",
                    content = @Content(schema = @Schema(implementation = Booking.class))),
        @ApiResponse(responseCode = "404", description = "Booking not found")
    })
    public ResponseEntity<Booking> getBookingById(@PathVariable Long id) {
        Optional<Booking> booking = bookingRepository.findById(id);
        return booking.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get bookings by user
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get bookings by user", description = "Retrieve all bookings for a specific user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User bookings retrieved successfully",
                    content = @Content(schema = @Schema(implementation = List.class))),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<List<Booking>> getBookingsByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        if (!userRepository.existsById(userId)) {
            return ResponseEntity.notFound().build();
        }
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Booking> bookings = bookingRepository.findByUserId(userId, pageable);
        return ResponseEntity.ok(bookings.getContent());
    }

    /**
     * Get bookings by event
     */
    @GetMapping("/event/{eventId}")
    @Operation(summary = "Get bookings by event", description = "Retrieve all bookings for a specific event")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Event bookings retrieved successfully",
                    content = @Content(schema = @Schema(implementation = List.class))),
        @ApiResponse(responseCode = "404", description = "Event not found")
    })
    public ResponseEntity<List<Booking>> getBookingsByEvent(
            @PathVariable Long eventId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        if (!eventRepository.existsById(eventId)) {
            return ResponseEntity.notFound().build();
        }
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Booking> bookings = bookingRepository.findByEventId(eventId, pageable);
        return ResponseEntity.ok(bookings.getContent());
    }

    /**
     * Create a new booking
     */
    @PostMapping
    @Operation(summary = "Create booking", description = "Create a new booking for an event")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Booking created successfully",
                    content = @Content(schema = @Schema(implementation = Booking.class))),
        @ApiResponse(responseCode = "400", description = "Invalid booking data"),
        @ApiResponse(responseCode = "404", description = "Event or user not found"),
        @ApiResponse(responseCode = "409", description = "Insufficient seats available")
    })
    public ResponseEntity<?> createBooking(@RequestBody Map<String, Object> bookingRequest) {
        try {
            Long eventId = Long.valueOf(bookingRequest.get("eventId").toString());
            Long userId = Long.valueOf(bookingRequest.get("userId").toString());
            Integer numberOfSeats = Integer.valueOf(bookingRequest.get("numberOfSeats").toString());
            
            // Validate event exists
            Optional<com.eventbooking.model.Event> eventOpt = eventRepository.findById(eventId);
            if (eventOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            com.eventbooking.model.Event event = eventOpt.get();
            
            // Check seat availability
            if (event.getAvailableSeats() < numberOfSeats) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Insufficient seats available");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
            }
            
            // Calculate total amount
            BigDecimal totalAmount = event.getPrice().multiply(BigDecimal.valueOf(numberOfSeats));
            
            // Create booking
            Booking booking = new Booking(numberOfSeats, totalAmount, 
                userRepository.findById(userId).orElse(null), event);
            
            // Update event availability
            event.setAvailableSeats(event.getAvailableSeats() - numberOfSeats);
            eventRepository.save(event);
            
            Booking savedBooking = bookingRepository.save(booking);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedBooking);
            
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Invalid booking data: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Cancel a booking
     */
    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancel booking", description = "Cancel an existing booking")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Booking cancelled successfully",
                    content = @Content(schema = @Schema(implementation = Booking.class))),
        @ApiResponse(responseCode = "404", description = "Booking not found"),
        @ApiResponse(responseCode = "400", description = "Booking cannot be cancelled")
    })
    public ResponseEntity<?> cancelBooking(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {
        
        Optional<Booking> bookingOpt = bookingRepository.findById(id);
        if (bookingOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Booking booking = bookingOpt.get();
        
        if (!booking.canBeCancelled()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Booking cannot be cancelled");
            return ResponseEntity.badRequest().body(error);
        }
        
        booking.cancel(reason != null ? reason : "Cancelled by user");
        
        // Update event availability
        com.eventbooking.model.Event event = booking.getEvent();
        event.setAvailableSeats(event.getAvailableSeats() + booking.getNumberOfSeats());
        eventRepository.save(event);
        
        Booking savedBooking = bookingRepository.save(booking);
        return ResponseEntity.ok(savedBooking);
    }

    /**
     * Get booking statistics
     */
    @GetMapping("/stats")
    @Operation(summary = "Get booking statistics", description = "Retrieve booking statistics and analytics")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getBookingStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalBookings", bookingRepository.count());
        stats.put("confirmedBookings", bookingRepository.countByStatus(com.eventbooking.model.BookingStatus.CONFIRMED));
        stats.put("cancelledBookings", bookingRepository.countByStatus(com.eventbooking.model.BookingStatus.CANCELLED));
        stats.put("pendingBookings", bookingRepository.countByStatus(com.eventbooking.model.BookingStatus.PENDING));
        stats.put("paidBookings", bookingRepository.countByPaymentStatus(com.eventbooking.model.PaymentStatus.PAID));
        
        return ResponseEntity.ok(stats);
    }

    /**
     * Get recent bookings
     */
    @GetMapping("/recent")
    @Operation(summary = "Get recent bookings", description = "Retrieve recent bookings ordered by booking date")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Recent bookings retrieved successfully",
                    content = @Content(schema = @Schema(implementation = List.class)))
    })
    public ResponseEntity<List<Booking>> getRecentBookings(
            @RequestParam(defaultValue = "10") int limit) {
        
        Pageable pageable = PageRequest.of(0, limit);
        List<Booking> bookings = bookingRepository.findRecentBookings(pageable);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Get bookings by status
     */
    @GetMapping("/status/{status}")
    @Operation(summary = "Get bookings by status", description = "Retrieve bookings with a specific status")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Bookings retrieved successfully",
                    content = @Content(schema = @Schema(implementation = List.class))),
        @ApiResponse(responseCode = "400", description = "Invalid status")
    })
    public ResponseEntity<List<Booking>> getBookingsByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        try {
            com.eventbooking.model.BookingStatus bookingStatus = 
                com.eventbooking.model.BookingStatus.valueOf(status.toUpperCase());
            
            Pageable pageable = PageRequest.of(page, size);
            Page<Booking> bookings = bookingRepository.findByStatus(bookingStatus, pageable);
            return ResponseEntity.ok(bookings.getContent());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Health check endpoint for bookings service
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if bookings service is running")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Bookings Service");
        response.put("timestamp", String.valueOf(System.currentTimeMillis()));
        response.put("totalBookings", String.valueOf(bookingRepository.count()));
        return ResponseEntity.ok(response);
    }
}
