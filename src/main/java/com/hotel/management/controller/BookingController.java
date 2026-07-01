package com.hotel.management.controller;

import com.hotel.management.dto.request.BookingRequest;
import com.hotel.management.dto.response.ApiResponse;
import com.hotel.management.dto.response.BookingResponse;
import com.hotel.management.entity.BookingStatus;
import com.hotel.management.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "Booking Management", description = "Đặt phòng, check-in/out, hủy booking")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @Operation(summary = "Đặt phòng (Customer)")
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
            Authentication authentication, @Valid @RequestBody BookingRequest request) {
        BookingResponse response = bookingService.createBooking(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Đặt phòng thành công", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem chi tiết booking")
    public ResponseEntity<ApiResponse<BookingResponse>> getBookingById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.getBookingById(id)));
    }

    @GetMapping("/my")
    @Operation(summary = "Xem danh sách booking của tôi (Customer)")
    public ResponseEntity<ApiResponse<Page<BookingResponse>>> getMyBookings(
            Authentication authentication, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.getMyBookings(authentication.getName(), pageable)));
    }

    @GetMapping
    @Operation(summary = "Xem tất cả booking (Admin/Receptionist)")
    public ResponseEntity<ApiResponse<Page<BookingResponse>>> getAllBookings(
            @RequestParam(required = false) BookingStatus status, Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.getAllBookings(status, pageable)));
    }

    @PatchMapping("/{id}/confirm")
    @Operation(summary = "Xác nhận booking (Admin/Receptionist)")
    public ResponseEntity<ApiResponse<BookingResponse>> confirmBooking(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Xác nhận booking thành công", bookingService.confirmBooking(id)));
    }

    @PatchMapping("/{id}/check-in")
    @Operation(summary = "Check-in (Receptionist/Admin)")
    public ResponseEntity<ApiResponse<BookingResponse>> checkIn(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Check-in thành công", bookingService.checkIn(id)));
    }

    @PatchMapping("/{id}/check-out")
    @Operation(summary = "Check-out (Receptionist/Admin)")
    public ResponseEntity<ApiResponse<BookingResponse>> checkOut(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Check-out thành công", bookingService.checkOut(id)));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Hủy booking")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelBooking(
            @PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success("Hủy booking thành công",
                bookingService.cancelBooking(id, authentication.getName())));
    }
}
