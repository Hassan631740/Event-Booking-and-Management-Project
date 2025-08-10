package com.eventbooking.repository;

import com.eventbooking.model.Venue;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Venue entity
 * 
 * Provides data access methods for venue management including
 * search, filtering, and capacity-based queries.
 */
@Repository
public interface VenueRepository extends JpaRepository<Venue, Long> {

    /**
     * Find venues by city
     * @param city the city to filter by
     * @return list of venues in the specified city
     */
    List<Venue> findByCity(String city);

    /**
     * Find venues by city with pagination
     * @param city the city to filter by
     * @param pageable pagination information
     * @return page of venues in the specified city
     */
    Page<Venue> findByCity(String city, Pageable pageable);

    /**
     * Find active venues
     * @param active whether the venue is active
     * @return list of active/inactive venues
     */
    List<Venue> findByActive(boolean active);

    /**
     * Find active venues with pagination
     * @param active whether the venue is active
     * @param pageable pagination information
     * @return page of active/inactive venues
     */
    Page<Venue> findByActive(boolean active, Pageable pageable);

    /**
     * Find venues by capacity range
     * @param minCapacity minimum capacity
     * @param maxCapacity maximum capacity
     * @return list of venues within the capacity range
     */
    @Query("SELECT v FROM Venue v WHERE v.capacity >= :minCapacity AND v.capacity <= :maxCapacity")
    List<Venue> findByCapacityRange(@Param("minCapacity") Integer minCapacity, 
                                   @Param("maxCapacity") Integer maxCapacity);

    /**
     * Find venues with capacity greater than or equal to specified value
     * @param capacity minimum capacity required
     * @return list of venues with sufficient capacity
     */
    List<Venue> findByCapacityGreaterThanEqual(Integer capacity);

    /**
     * Find venues by state
     * @param state the state to filter by
     * @return list of venues in the specified state
     */
    List<Venue> findByState(String state);

    /**
     * Find venues by country
     * @param country the country to filter by
     * @return list of venues in the specified country
     */
    List<Venue> findByCountry(String country);

    /**
     * Search venues by name or description
     * @param searchTerm the term to search for
     * @param pageable pagination information
     * @return page of venues matching the search criteria
     */
    @Query("SELECT v FROM Venue v WHERE " +
           "LOWER(v.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(v.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(v.city) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Venue> searchVenues(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find venues by city and active status
     * @param city the city to filter by
     * @param active whether the venue is active
     * @return list of venues matching both criteria
     */
    List<Venue> findByCityAndActive(String city, boolean active);

    /**
     * Find venues with amenities containing specific amenity
     * @param amenity the amenity to search for
     * @return list of venues with the specified amenity
     */
    @Query("SELECT v FROM Venue v WHERE LOWER(v.amenities) LIKE LOWER(CONCAT('%', :amenity, '%'))")
    List<Venue> findByAmenity(@Param("amenity") String amenity);

    /**
     * Count venues by city
     * @param city the city to count venues for
     * @return number of venues in the specified city
     */
    long countByCity(String city);

    /**
     * Count active venues
     * @param active whether the venue is active
     * @return number of active/inactive venues
     */
    long countByActive(boolean active);

    /**
     * Find venues with highest capacity
     * @param limit number of venues to return
     * @return list of venues ordered by capacity (descending)
     */
    @Query("SELECT v FROM Venue v ORDER BY v.capacity DESC")
    List<Venue> findTopVenuesByCapacity(Pageable pageable);

    /**
     * Find venues created after a specific date
     * @param date the date to filter by
     * @return list of venues created after the specified date
     */
    @Query("SELECT v FROM Venue v WHERE v.createdAt >= :date")
    List<Venue> findVenuesCreatedAfter(@Param("date") java.time.LocalDateTime date);

    /**
     * Find venues with image URLs
     * @return list of venues that have image URLs
     */
    @Query("SELECT v FROM Venue v WHERE v.imageUrl IS NOT NULL AND v.imageUrl != ''")
    List<Venue> findVenuesWithImages();
}
