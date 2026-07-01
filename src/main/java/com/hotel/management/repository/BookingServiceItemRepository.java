package com.hotel.management.repository;

import com.hotel.management.entity.BookingServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingServiceItemRepository extends JpaRepository<BookingServiceItem, Long> {

    List<BookingServiceItem> findByBookingId(Long bookingId);
}
