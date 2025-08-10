package com.eventbooking.controller;

import com.eventbooking.model.Event;
import com.eventbooking.repository.EventRepository;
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
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Event Controller
 * 
 * Handles event-related API endpoints with comprehensive CRUD operations,
 * search functionality, and filtering capabilities.
 */
@RestController
@RequestMapping("/api/v1/events")
@Tag(name = "Events", description = "Event management APIs")
@CrossOrigin(origins = "*")
public class EventController {

    @Autowired
    private EventRepository eventRepository;

    /**
     * Get all events with pagination and sorting
     */
    @GetMapping
    @Operation(summary = "Get all events", description = "Retrieve all events with pagination, sorting, and filtering")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Events retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters")
    })
    public ResponseEntity<Page<Event>> getAllEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "eventDate") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search) {
        
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<Event> events;
            
            if (search != null && !search.trim().isEmpty()) {
                events = eventRepository.searchEvents(search.trim(), pageable);
            } else if (category != null && !category.trim().isEmpty()) {
                events = eventRepository.findByCategory(category.trim(), pageable);
            } else {
                events = eventRepository.findAll(pageable);
            }
            
            return ResponseEntity.ok(events);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get event by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get event by ID", description = "Retrieve a specific event by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Event found",
                    content = @Content(schema = @Schema(implementation = Event.class))),
        @ApiResponse(responseCode = "404", description = "Event not found")
    })
    public ResponseEntity<Event> getEventById(@PathVariable Long id) {
        Optional<Event> event = eventRepository.findById(id);
        return event.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get all events (no pagination)
     */
    @GetMapping("/all")
    @Operation(summary = "Get all events", description = "Retrieve all events without pagination")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Events retrieved successfully",
                    content = @Content(schema = @Schema(implementation = List.class)))
    })
    public ResponseEntity<List<Event>> getAllEventsList() {
        List<Event> events = eventRepository.findAll();
        return ResponseEntity.ok(events);
    }

    /**
     * Get upcoming events
     */
    @GetMapping("/upcoming")
    @Operation(summary = "Get upcoming events", description = "Retrieve all upcoming events")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Upcoming events retrieved successfully",
                    content = @Content(schema = @Schema(implementation = List.class)))
    })
    public ResponseEntity<List<Event>> getUpcomingEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Event> events = eventRepository.findUpcomingEvents(LocalDateTime.now(), pageable);
        return ResponseEntity.ok(events.getContent());
    }

    /**
     * Search events by title, description, or category
     */
    @GetMapping("/search")
    @Operation(summary = "Search events", description = "Search events by title, description, or category")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search results retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))),
        @ApiResponse(responseCode = "400", description = "Invalid search parameters")
    })
    public ResponseEntity<Page<Event>> searchEvents(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        if (q == null || q.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Event> events = eventRepository.searchEvents(q.trim(), pageable);
        return ResponseEntity.ok(events);
    }

    /**
     * Get events by category
     */
    @GetMapping("/category/{category}")
    @Operation(summary = "Get events by category", description = "Retrieve all events in a specific category")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Events retrieved successfully",
                    content = @Content(schema = @Schema(implementation = List.class))),
        @ApiResponse(responseCode = "404", description = "No events found in category")
    })
    public ResponseEntity<List<Event>> getEventsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Event> events = eventRepository.findByCategory(category, pageable);
        
        if (events.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(events.getContent());
    }

    /**
     * Get events by venue
     */
    @GetMapping("/venue/{venueId}")
    @Operation(summary = "Get events by venue", description = "Retrieve all events at a specific venue")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Events retrieved successfully",
                    content = @Content(schema = @Schema(implementation = List.class))),
        @ApiResponse(responseCode = "404", description = "No events found at venue")
    })
    public ResponseEntity<List<Event>> getEventsByVenue(
            @PathVariable Long venueId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Event> events = eventRepository.findByVenueId(venueId, pageable);
        
        if (events.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(events.getContent());
    }

    /**
     * Get event statistics
     */
    @GetMapping("/stats")
    @Operation(summary = "Get event statistics", description = "Retrieve event statistics and counts")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getEventStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalEvents", eventRepository.count());
        stats.put("upcomingEvents", eventRepository.findUpcomingEvents(LocalDateTime.now()).size());
        stats.put("categories", eventRepository.findAll().stream()
                .map(Event::getCategory)
                .distinct()
                .count());
        
        return ResponseEntity.ok(stats);
    }

    /**
     * Health check endpoint for events service
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if events service is running")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Events Service");
        response.put("timestamp", String.valueOf(System.currentTimeMillis()));
        response.put("totalEvents", String.valueOf(eventRepository.count()));
        return ResponseEntity.ok(response);
    }
}
