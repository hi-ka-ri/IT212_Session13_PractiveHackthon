package com.hotel.management.service;

import com.hotel.management.dto.request.BookingRequest;
import com.hotel.management.dto.response.BookingResponse;
import com.hotel.management.entity.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface BookingService {
    BookingResponse createBooking(String customerEmail, BookingRequest request);
    BookingResponse getBookingById(Long id);
    Page<BookingResponse> getMyBookings(String customerEmail, Pageable pageable);
    Page<BookingResponse> getAllBookings(BookingStatus status, Pageable pageable);
    BookingResponse confirmBooking(Long id);
    BookingResponse checkIn(Long id);
    BookingResponse checkOut(Long id);
    BookingResponse cancelBooking(Long id, String requesterEmail);
    void autoCancelExpiredPendingBookings();
}
