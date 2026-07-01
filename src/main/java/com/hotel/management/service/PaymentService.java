package com.hotel.management.service;

import com.hotel.management.dto.request.PaymentRequest;
import com.hotel.management.dto.response.PaymentResponse;

public interface PaymentService {
    PaymentResponse processPayment(PaymentRequest request);
    PaymentResponse getPaymentByBookingId(Long bookingId);
    PaymentResponse refundPayment(Long bookingId);
}
