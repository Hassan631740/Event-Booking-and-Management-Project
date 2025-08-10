package com.eventbooking.controller;

import com.eventbooking.model.Venue;
import com.eventbooking.repository.VenueRepository;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Venue Controller
 * 
 * Handles venue-related API endpoints with comprehensive CRUD operations,
 * search functionality, and filtering capabilities.
 */
@RestController
@RequestMapping("/api/v1/venues")
@Tag(name = "Venues", description = "Venue management APIs")
@CrossOrigin(origins = "*")
public class VenueController {

    @Autowired
    private VenueRepository venueRepository;

    /**
     * Get all venues with pagination and sorting
     */
    @GetMapping
    @Operation(summary = "Get all venues", description = "Retrieve all venues with pagination, sorting, and filtering")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Venues retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters")
    })
    public ResponseEntity<Page<Venue>> getAllVenues(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String search) {
        
        try {
            Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<Venue> venues;
            
            if (search != null && !search.trim().isEmpty()) {
                venues = venueRepository.searchVenues(search.trim(), pageable);
            } else if (city != null && !city.trim().isEmpty()) {
                venues = venueRepository.findByCity(city.trim(), pageable);
            } else {
                venues = venueRepository.findAll(pageable);
            }
            
            return ResponseEntity.ok(venues);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Get venue by ID
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get venue by ID", description = "Retrieve a specific venue by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Venue found",
                    content = @Content(schema = @Schema(implementation = Venue.class))),
        @ApiResponse(responseCode = "404", description = "Venue not found")
    })
    public ResponseEntity<Venue> getVenueById(@PathVariable Long id) {
        Optional<Venue> venue = venueRepository.findById(id);
        return venue.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get all venues (no pagination)
     */
    @GetMapping("/all")
    @Operation(summary = "Get all venues", description = "Retrieve all venues without pagination")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Venues retrieved successfully",
                    content = @Content(schema = @Schema(implementation = List.class)))
    })
    public ResponseEntity<List<Venue>> getAllVenuesList() {
        List<Venue> venues = venueRepository.findAll();
        return ResponseEntity.ok(venues);
    }

    /**
     * Get active venues only
     */
    @GetMapping("/active")
    @Operation(summary = "Get active venues", description = "Retrieve only active venues")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Active venues retrieved successfully",
                    content = @Content(schema = @Schema(implementation = List.class)))
    })
    public ResponseEntity<List<Venue>> getActiveVenues(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Venue> venues = venueRepository.findByActive(true, pageable);
        return ResponseEntity.ok(venues.getContent());
    }

    /**
     * Search venues by name, description, or city
     */
    @GetMapping("/search")
    @Operation(summary = "Search venues", description = "Search venues by name, description, or city")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Search results retrieved successfully",
                    content = @Content(schema = @Schema(implementation = Page.class))),
        @ApiResponse(responseCode = "400", description = "Invalid search parameters")
    })
    public ResponseEntity<Page<Venue>> searchVenues(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        if (q == null || q.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Venue> venues = venueRepository.searchVenues(q.trim(), pageable);
        return ResponseEntity.ok(venues);
    }

    /**
     * Get venues by city
     */
    @GetMapping("/city/{city}")
    @Operation(summary = "Get venues by city", description = "Retrieve all venues in a specific city")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Venues retrieved successfully",
                    content = @Content(schema = @Schema(implementation = List.class))),
        @ApiResponse(responseCode = "404", description = "No venues found in city")
    })
    public ResponseEntity<List<Venue>> getVenuesByCity(
            @PathVariable String city,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Venue> venues = venueRepository.findByCity(city, pageable);
        
        if (venues.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(venues.getContent());
    }

    /**
     * Get venues by capacity range
     */
    @GetMapping("/capacity")
    @Operation(summary = "Get venues by capacity range", description = "Retrieve venues within a specific capacity range")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Venues retrieved successfully",
                    content = @Content(schema = @Schema(implementation = List.class))),
        @ApiResponse(responseCode = "400", description = "Invalid capacity parameters")
    })
    public ResponseEntity<List<Venue>> getVenuesByCapacity(
            @RequestParam Integer minCapacity,
            @RequestParam Integer maxCapacity) {
        
        if (minCapacity == null || maxCapacity == null || minCapacity > maxCapacity) {
            return ResponseEntity.badRequest().build();
        }
        
        List<Venue> venues = venueRepository.findByCapacityRange(minCapacity, maxCapacity);
        return ResponseEntity.ok(venues);
    }

    /**
     * Get venues with specific amenity
     */
    @GetMapping("/amenity/{amenity}")
    @Operation(summary = "Get venues by amenity", description = "Retrieve venues that have a specific amenity")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Venues retrieved successfully",
                    content = @Content(schema = @Schema(implementation = List.class))),
        @ApiResponse(responseCode = "404", description = "No venues found with amenity")
    })
    public ResponseEntity<List<Venue>> getVenuesByAmenity(@PathVariable String amenity) {
        List<Venue> venues = venueRepository.findByAmenity(amenity);
        
        if (venues.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(venues);
    }

    /**
     * Get venue statistics
     */
    @GetMapping("/stats")
    @Operation(summary = "Get venue statistics", description = "Retrieve venue statistics and counts")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getVenueStats() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalVenues", venueRepository.count());
        stats.put("activeVenues", venueRepository.countByActive(true));
        stats.put("inactiveVenues", venueRepository.countByActive(false));
        stats.put("cities", venueRepository.findAll().stream()
                .map(Venue::getCity)
                .distinct()
                .count());
        
        return ResponseEntity.ok(stats);
    }

    /**
     * Get top venues by capacity
     */
    @GetMapping("/top-capacity")
    @Operation(summary = "Get top venues by capacity", description = "Retrieve venues ordered by capacity (highest first)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Top venues retrieved successfully",
                    content = @Content(schema = @Schema(implementation = List.class)))
    })
    public ResponseEntity<List<Venue>> getTopVenuesByCapacity(
            @RequestParam(defaultValue = "5") int limit) {
        
        Pageable pageable = PageRequest.of(0, limit);
        List<Venue> venues = venueRepository.findTopVenuesByCapacity(pageable);
        return ResponseEntity.ok(venues);
    }

    /**
     * Health check endpoint for venues service
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if venues service is running")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "Venues Service");
        response.put("timestamp", String.valueOf(System.currentTimeMillis()));
        response.put("totalVenues", String.valueOf(venueRepository.count()));
        return ResponseEntity.ok(response);
    }
}
