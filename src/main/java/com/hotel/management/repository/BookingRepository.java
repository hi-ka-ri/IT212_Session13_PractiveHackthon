package com.hotel.management.repository;

import com.hotel.management.entity.Booking;
import com.hotel.management.entity.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Page<Booking> findByCustomerId(Long customerId, Pageable pageable);

    Page<Booking> findByStatus(BookingStatus status, Pageable pageable);

    Page<Booking> findByRoomId(Long roomId, Pageable pageable);

    @Query("""
            SELECT COUNT(b) > 0 FROM Booking b
            WHERE b.room.id = :roomId
            AND b.status IN ('PENDING', 'CONFIRMED', 'CHECKED_IN')
            AND b.checkInDate < :checkOutDate
            AND b.checkOutDate > :checkInDate
            """)
    boolean hasOverlappingBooking(@Param("roomId") Long roomId,
                                   @Param("checkInDate") LocalDate checkInDate,
                                   @Param("checkOutDate") LocalDate checkOutDate);

    List<Booking> findByStatusAndCreatedAtBefore(BookingStatus status, LocalDateTime cutoff);

    @Query("""
            SELECT b FROM Booking b
            WHERE b.status = 'CHECKED_OUT'
            AND b.checkOutDate BETWEEN :fromDate AND :toDate
            """)
    List<Booking> findCompletedBookingsBetween(@Param("fromDate") LocalDate fromDate,
                                                @Param("toDate") LocalDate toDate);

    long countByStatus(BookingStatus status);
}
