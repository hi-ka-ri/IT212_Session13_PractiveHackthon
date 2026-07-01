package com.hotel.management.controller;

import com.hotel.management.dto.request.PaymentRequest;
import com.hotel.management.dto.response.ApiResponse;
import com.hotel.management.dto.response.PaymentResponse;
import com.hotel.management.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payment Management", description = "Thanh toán booking")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @Operation(summary = "Thanh toán cho booking")
    public ResponseEntity<ApiResponse<PaymentResponse>> processPayment(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Thanh toán thành công", paymentService.processPayment(request)));
    }

    @GetMapping("/booking/{bookingId}")
    @Operation(summary = "Xem thông tin thanh toán theo booking")
    public ResponseEntity<ApiResponse<PaymentResponse>> getPaymentByBooking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getPaymentByBookingId(bookingId)));
    }

    @PostMapping("/booking/{bookingId}/refund")
    @Operation(summary = "Hoàn tiền cho booking (Admin/Receptionist)")
    public ResponseEntity<ApiResponse<PaymentResponse>> refund(@PathVariable Long bookingId) {
        return ResponseEntity.ok(ApiResponse.success("Hoàn tiền thành công", paymentService.refundPayment(bookingId)));
    }
}
