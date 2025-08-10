package com.eventbooking.repository;

import com.eventbooking.model.User;
import com.eventbooking.model.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity
 * 
 * Provides data access methods for user management including
 * authentication, authorization, and user search functionality.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find user by username
     * @param username the username to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByUsername(String username);

    /**
     * Find user by email
     * @param email the email to search for
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if username exists
     * @param username the username to check
     * @return true if username exists, false otherwise
     */
    boolean existsByUsername(String username);

    /**
     * Check if email exists
     * @param email the email to check
     * @return true if email exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Find users by role
     * @param role the role to filter by
     * @return list of users with the specified role
     */
    List<User> findByRole(UserRole role);

    /**
     * Find users by role with pagination
     * @param role the role to filter by
     * @param pageable pagination information
     * @return page of users with the specified role
     */
    Page<User> findByRole(UserRole role, Pageable pageable);

    /**
     * Find enabled users
     * @param enabled whether the user is enabled
     * @return list of enabled/disabled users
     */
    List<User> findByEnabled(boolean enabled);

    /**
     * Find users by enabled status with pagination
     * @param enabled whether the user is enabled
     * @param pageable pagination information
     * @return page of enabled/disabled users
     */
    Page<User> findByEnabled(boolean enabled, Pageable pageable);

    /**
     * Search users by name (first name or last name contains the search term)
     * @param searchTerm the term to search for in names
     * @param pageable pagination information
     * @return page of users matching the search criteria
     */
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<User> searchUsers(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find users by role and enabled status
     * @param role the role to filter by
     * @param enabled whether the user is enabled
     * @return list of users matching both criteria
     */
    List<User> findByRoleAndEnabled(UserRole role, boolean enabled);

    /**
     * Count users by role
     * @param role the role to count
     * @return number of users with the specified role
     */
    long countByRole(UserRole role);

    /**
     * Count enabled users
     * @param enabled whether the user is enabled
     * @return number of enabled/disabled users
     */
    long countByEnabled(boolean enabled);

    /**
     * Find users created after a specific date
     * @param date the date to filter by
     * @return list of users created after the specified date
     */
    @Query("SELECT u FROM User u WHERE u.createdAt >= :date")
    List<User> findUsersCreatedAfter(@Param("date") java.time.LocalDateTime date);

    /**
     * Find users with phone number
     * @return list of users who have provided phone numbers
     */
    @Query("SELECT u FROM User u WHERE u.phoneNumber IS NOT NULL AND u.phoneNumber != ''")
    List<User> findUsersWithPhoneNumber();
}
