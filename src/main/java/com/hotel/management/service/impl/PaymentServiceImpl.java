package com.hotel.management.service.impl;

import com.hotel.management.dto.request.PaymentRequest;
import com.hotel.management.dto.response.PaymentResponse;
import com.hotel.management.entity.Booking;
import com.hotel.management.entity.BookingStatus;
import com.hotel.management.entity.Payment;
import com.hotel.management.entity.PaymentStatus;
import com.hotel.management.exception.BadRequestException;
import com.hotel.management.exception.ConflictException;
import com.hotel.management.exception.ResourceNotFoundException;
import com.hotel.management.repository.BookingRepository;
import com.hotel.management.repository.PaymentRepository;
import com.hotel.management.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    @Override
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> ResourceNotFoundException.of("Booking", "id", request.getBookingId()));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BadRequestException("Không thể thanh toán cho booking đã bị hủy");
        }

        if (paymentRepository.findByBookingId(booking.getId())
                .filter(p -> p.getStatus() == PaymentStatus.PAID).isPresent()) {
            throw new ConflictException("Booking này đã được thanh toán");
        }

        Payment payment = paymentRepository.findByBookingId(booking.getId())
                .orElse(Payment.builder().booking(booking).build());

        payment.setAmount(booking.getTotalAmount());
        payment.setMethod(request.getMethod());
        payment.setStatus(PaymentStatus.PAID);
        payment.setTransactionRef("TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        payment.setPaidAt(LocalDateTime.now());

        Payment saved = paymentRepository.save(payment);

        // Confirm booking automatically once paid, if still pending
        if (booking.getStatus() == BookingStatus.PENDING) {
            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);
        }

        return toResponse(saved);
    }

    @Override
    public PaymentResponse getPaymentByBookingId(Long bookingId) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> ResourceNotFoundException.of("Payment", "bookingId", bookingId));
        return toResponse(payment);
    }

    @Override
    @Transactional
    public PaymentResponse refundPayment(Long bookingId) {
        Payment payment = paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> ResourceNotFoundException.of("Payment", "bookingId", bookingId));

        if (payment.getStatus() != PaymentStatus.PAID) {
            throw new BadRequestException("Chỉ có thể hoàn tiền cho thanh toán đã ở trạng thái PAID");
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        return toResponse(paymentRepository.save(payment));
    }

    private PaymentResponse toResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .bookingId(payment.getBooking().getId())
                .amount(payment.getAmount())
                .method(payment.getMethod())
                .status(payment.getStatus())
                .transactionRef(payment.getTransactionRef())
                .paidAt(payment.getPaidAt())
                .build();
    }
}
