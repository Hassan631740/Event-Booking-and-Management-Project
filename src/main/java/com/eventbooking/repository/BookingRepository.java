package com.eventbooking.repository;

import com.eventbooking.model.Booking;
import com.eventbooking.model.BookingStatus;
import com.eventbooking.model.PaymentStatus;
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
 * Repository interface for Booking entity
 * 
 * Provides data access methods for booking management including
 * user bookings, event bookings, and status-based queries.
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    /**
     * Find bookings by user
     * @param userId the user ID
     * @return list of bookings for the specified user
     */
    List<Booking> findByUserId(Long userId);

    /**
     * Find bookings by user with pagination
     * @param userId the user ID
     * @param pageable pagination information
     * @return page of bookings for the specified user
     */
    Page<Booking> findByUserId(Long userId, Pageable pageable);

    /**
     * Find bookings by event
     * @param eventId the event ID
     * @return list of bookings for the specified event
     */
    List<Booking> findByEventId(Long eventId);

    /**
     * Find bookings by event with pagination
     * @param eventId the event ID
     * @param pageable pagination information
     * @return page of bookings for the specified event
     */
    Page<Booking> findByEventId(Long eventId, Pageable pageable);

    /**
     * Find bookings by status
     * @param status the booking status
     * @return list of bookings with the specified status
     */
    List<Booking> findByStatus(BookingStatus status);

    /**
     * Find bookings by status with pagination
     * @param status the booking status
     * @param pageable pagination information
     * @return page of bookings with the specified status
     */
    Page<Booking> findByStatus(BookingStatus status, Pageable pageable);

    /**
     * Find bookings by payment status
     * @param paymentStatus the payment status
     * @return list of bookings with the specified payment status
     */
    List<Booking> findByPaymentStatus(PaymentStatus paymentStatus);

    /**
     * Find bookings by payment status with pagination
     * @param paymentStatus the payment status
     * @param pageable pagination information
     * @return page of bookings with the specified payment status
     */
    Page<Booking> findByPaymentStatus(PaymentStatus paymentStatus, Pageable pageable);

    /**
     * Find bookings by user and status
     * @param userId the user ID
     * @param status the booking status
     * @return list of bookings matching both criteria
     */
    List<Booking> findByUserIdAndStatus(Long userId, BookingStatus status);

    /**
     * Find bookings by event and status
     * @param eventId the event ID
     * @param status the booking status
     * @return list of bookings matching both criteria
     */
    List<Booking> findByEventIdAndStatus(Long eventId, BookingStatus status);

    /**
     * Find bookings by user and payment status
     * @param userId the user ID
     * @param paymentStatus the payment status
     * @return list of bookings matching both criteria
     */
    List<Booking> findByUserIdAndPaymentStatus(Long userId, PaymentStatus paymentStatus);

    /**
     * Find bookings by event and payment status
     * @param eventId the event ID
     * @param paymentStatus the payment status
     * @return list of bookings matching both criteria
     */
    List<Booking> findByEventIdAndPaymentStatus(Long eventId, PaymentStatus paymentStatus);

    /**
     * Find bookings by date range
     * @param startDate start of date range
     * @param endDate end of date range
     * @return list of bookings within the date range
     */
    @Query("SELECT b FROM Booking b WHERE b.bookingDate BETWEEN :startDate AND :endDate")
    List<Booking> findByBookingDateBetween(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);

    /**
     * Find bookings by amount range
     * @param minAmount minimum amount
     * @param maxAmount maximum amount
     * @return list of bookings within the amount range
     */
    @Query("SELECT b FROM Booking b WHERE b.totalAmount BETWEEN :minAmount AND :maxAmount")
    List<Booking> findByTotalAmountBetween(@Param("minAmount") BigDecimal minAmount, 
                                        @Param("maxAmount") BigDecimal maxAmount);

    /**
     * Count bookings by user
     * @param userId the user ID
     * @return number of bookings for the specified user
     */
    long countByUserId(Long userId);

    /**
     * Count bookings by event
     * @param eventId the event ID
     * @return number of bookings for the specified event
     */
    long countByEventId(Long eventId);

    /**
     * Count bookings by status
     * @param status the booking status
     * @return number of bookings with the specified status
     */
    long countByStatus(BookingStatus status);

    /**
     * Count bookings by payment status
     * @param paymentStatus the payment status
     * @return number of bookings with the specified payment status
     */
    long countByPaymentStatus(PaymentStatus paymentStatus);

    /**
     * Count confirmed bookings by event
     * @param eventId the event ID
     * @return number of confirmed bookings for the specified event
     */
    long countByEventIdAndStatus(Long eventId, BookingStatus status);

    /**
     * Calculate total revenue for an event
     * @param eventId the event ID
     * @return total revenue from paid bookings for the event
     */
    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE b.event.id = :eventId AND b.paymentStatus = 'PAID'")
    BigDecimal calculateEventRevenue(@Param("eventId") Long eventId);

    /**
     * Calculate total revenue for a user
     * @param userId the user ID
     * @return total amount spent by the user on paid bookings
     */
    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Booking b WHERE b.user.id = :userId AND b.paymentStatus = 'PAID'")
    BigDecimal calculateUserSpending(@Param("userId") Long userId);

    /**
     * Find recent bookings
     * @param pageable pagination information
     * @return list of bookings ordered by booking date (descending)
     */
    @Query("SELECT b FROM Booking b ORDER BY b.bookingDate DESC")
    List<Booking> findRecentBookings(Pageable pageable);

    /**
     * Find bookings created after a specific date
     * @param date the date to filter by
     * @return list of bookings created after the specified date
     */
    @Query("SELECT b FROM Booking b WHERE b.createdAt >= :date")
    List<Booking> findBookingsCreatedAfter(@Param("date") LocalDateTime date);

    /**
     * Find cancelled bookings
     * @return list of cancelled bookings
     */
    @Query("SELECT b FROM Booking b WHERE b.status = 'CANCELLED'")
    List<Booking> findCancelledBookings();

    /**
     * Find pending payments
     * @return list of bookings with pending payment status
     */
    @Query("SELECT b FROM Booking b WHERE b.paymentStatus = 'PENDING'")
    List<Booking> findPendingPayments();
}
