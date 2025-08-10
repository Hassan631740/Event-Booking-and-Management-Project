package com.eventbooking.repository;

import com.eventbooking.model.Event;
import com.eventbooking.model.EventStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Event entity
 * 
 * Provides data access methods for event management including
 * search, filtering, and date-based queries.
 */
@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    /**
     * Find events by status
     * @param status the event status to filter by
     * @return list of events with the specified status
     */
    List<Event> findByStatus(EventStatus status);

    /**
     * Find events by status with pagination
     * @param status the event status to filter by
     * @param pageable pagination information
     * @return page of events with the specified status
     */
    Page<Event> findByStatus(EventStatus status, Pageable pageable);

    /**
     * Find events by category
     * @param category the category to filter by
     * @return list of events in the specified category
     */
    List<Event> findByCategory(String category);

    /**
     * Find events by category with pagination
     * @param category the category to filter by
     * @param pageable pagination information
     * @return page of events in the specified category
     */
    Page<Event> findByCategory(String category, Pageable pageable);

    /**
     * Find events by organizer
     * @param organizerId the organizer's user ID
     * @return list of events organized by the specified user
     */
    List<Event> findByOrganizerId(Long organizerId);

    /**
     * Find events by organizer with pagination
     * @param organizerId the organizer's user ID
     * @param pageable pagination information
     * @return page of events organized by the specified user
     */
    Page<Event> findByOrganizerId(Long organizerId, Pageable pageable);

    /**
     * Find events by venue
     * @param venueId the venue ID
     * @return list of events at the specified venue
     */
    List<Event> findByVenueId(Long venueId);

    /**
     * Find events by venue with pagination
     * @param venueId the venue ID
     * @param pageable pagination information
     * @return page of events at the specified venue
     */
    Page<Event> findByVenueId(Long venueId, Pageable pageable);

    /**
     * Find upcoming events (status = UPCOMING and event date in future)
     * @return list of upcoming events
     */
    @Query("SELECT e FROM Event e WHERE e.status = 'UPCOMING' AND e.eventDate > :now")
    List<Event> findUpcomingEvents(@Param("now") LocalDateTime now);

    /**
     * Find upcoming events with pagination
     * @param now current date/time
     * @param pageable pagination information
     * @return page of upcoming events
     */
    @Query("SELECT e FROM Event e WHERE e.status = 'UPCOMING' AND e.eventDate > :now")
    Page<Event> findUpcomingEvents(@Param("now") LocalDateTime now, Pageable pageable);

    /**
     * Find events by date range
     * @param startDate start of date range
     * @param endDate end of date range
     * @return list of events within the date range
     */
    @Query("SELECT e FROM Event e WHERE e.eventDate BETWEEN :startDate AND :endDate")
    List<Event> findByEventDateBetween(@Param("startDate") LocalDateTime startDate, 
                                     @Param("endDate") LocalDateTime endDate);

    /**
     * Find events by price range
     * @param minPrice minimum price
     * @param maxPrice maximum price
     * @return list of events within the price range
     */
    @Query("SELECT e FROM Event e WHERE e.price BETWEEN :minPrice AND :maxPrice")
    List<Event> findByPriceBetween(@Param("minPrice") BigDecimal minPrice, 
                                 @Param("maxPrice") BigDecimal maxPrice);

    /**
     * Find events with available seats
     * @param minSeats minimum number of available seats
     * @return list of events with at least the specified number of available seats
     */
    @Query("SELECT e FROM Event e WHERE e.availableSeats >= :minSeats")
    List<Event> findByAvailableSeatsGreaterThanEqual(@Param("minSeats") Integer minSeats);

    /**
     * Search events by title or description
     * @param searchTerm the term to search for
     * @param pageable pagination information
     * @return page of events matching the search criteria
     */
    @Query("SELECT e FROM Event e WHERE " +
           "LOWER(e.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.category) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Event> searchEvents(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find events by status and category
     * @param status the event status
     * @param category the event category
     * @return list of events matching both criteria
     */
    List<Event> findByStatusAndCategory(EventStatus status, String category);

    /**
     * Find events by organizer and status
     * @param organizerId the organizer's user ID
     * @param status the event status
     * @return list of events matching both criteria
     */
    List<Event> findByOrganizerIdAndStatus(Long organizerId, EventStatus status);

    /**
     * Find events by venue and status
     * @param venueId the venue ID
     * @param status the event status
     * @return list of events matching both criteria
     */
    List<Event> findByVenueIdAndStatus(Long venueId, EventStatus status);

    /**
     * Count events by status
     * @param status the event status to count
     * @return number of events with the specified status
     */
    long countByStatus(EventStatus status);

    /**
     * Count events by category
     * @param category the category to count
     * @return number of events in the specified category
     */
    long countByCategory(String category);

    /**
     * Count events by organizer
     * @param organizerId the organizer's user ID
     * @return number of events organized by the specified user
     */
    long countByOrganizerId(Long organizerId);

    /**
     * Find events with highest attendance (lowest available seats)
     * @param pageable pagination information
     * @return list of events ordered by available seats (ascending)
     */
    @Query("SELECT e FROM Event e ORDER BY e.availableSeats ASC")
    List<Event> findEventsByPopularity(Pageable pageable);

    /**
     * Find events created after a specific date
     * @param date the date to filter by
     * @return list of events created after the specified date
     */
    @Query("SELECT e FROM Event e WHERE e.createdAt >= :date")
    List<Event> findEventsCreatedAfter(@Param("date") LocalDateTime date);

    /**
     * Find events with image URLs
     * @return list of events that have image URLs
     */
    @Query("SELECT e FROM Event e WHERE e.imageUrl IS NOT NULL AND e.imageUrl != ''")
    List<Event> findEventsWithImages();
}
