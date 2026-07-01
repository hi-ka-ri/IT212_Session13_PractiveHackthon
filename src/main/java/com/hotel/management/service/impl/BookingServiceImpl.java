package com.hotel.management.service.impl;

import com.hotel.management.dto.request.BookingRequest;
import com.hotel.management.dto.request.ServiceItemRequest;
import com.hotel.management.dto.response.BookingResponse;
import com.hotel.management.dto.response.ServiceItemResponse;
import com.hotel.management.entity.*;
import com.hotel.management.exception.BadRequestException;
import com.hotel.management.exception.ConflictException;
import com.hotel.management.exception.ResourceNotFoundException;
import com.hotel.management.exception.UnauthorizedException;
import com.hotel.management.repository.BookingRepository;
import com.hotel.management.repository.HotelServiceRepository;
import com.hotel.management.repository.RoomRepository;
import com.hotel.management.repository.UserRepository;
import com.hotel.management.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookingServiceImpl implements BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingServiceImpl.class);
    private static final int PENDING_EXPIRY_HOURS = 24;

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final HotelServiceRepository hotelServiceRepository;

    @Override
    @Transactional
    public BookingResponse createBooking(String customerEmail, BookingRequest request) {
        // Business rule: check-out phải sau check-in
        if (!request.getCheckOutDate().isAfter(request.getCheckInDate())) {
            throw new BadRequestException("Ngày check-out phải sau ngày check-in");
        }

        User customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> ResourceNotFoundException.of("User", "email", customerEmail));

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> ResourceNotFoundException.of("Room", "id", request.getRoomId()));

        // Business rule: không đặt phòng đang Occupied / Maintenance
        if (room.getStatus() == RoomStatus.OCCUPIED || room.getStatus() == RoomStatus.MAINTENANCE) {
            throw new ConflictException("Phòng " + room.getRoomNumber() + " hiện không khả dụng để đặt");
        }

        // Business rule: một phòng chỉ có một booking active tại một thời điểm (không trùng lịch)
        boolean overlapping = bookingRepository.hasOverlappingBooking(
                room.getId(), request.getCheckInDate(), request.getCheckOutDate());
        if (overlapping) {
            throw new ConflictException(
                    "Phòng " + room.getRoomNumber() + " đã có booking trong khoảng thời gian này");
        }

        long nights = ChronoUnit.DAYS.between(request.getCheckInDate(), request.getCheckOutDate());
        BigDecimal roomTotal = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));

        Booking booking = Booking.builder()
                .customer(customer)
                .room(room)
                .checkInDate(request.getCheckInDate())
                .checkOutDate(request.getCheckOutDate())
                .status(BookingStatus.PENDING)
                .numberOfGuests(request.getNumberOfGuests())
                .note(request.getNote())
                .totalAmount(roomTotal)
                .build();

        BigDecimal servicesTotal = BigDecimal.ZERO;
        if (request.getServices() != null && !request.getServices().isEmpty()) {
            for (ServiceItemRequest itemReq : request.getServices()) {
                HotelService service = hotelServiceRepository.findById(itemReq.getServiceId())
                        .orElseThrow(() -> ResourceNotFoundException.of(
                                "HotelService", "id", itemReq.getServiceId()));
                int qty = itemReq.getQuantity() != null ? itemReq.getQuantity() : 1;
                BigDecimal subTotal = service.getPrice().multiply(BigDecimal.valueOf(qty));
                servicesTotal = servicesTotal.add(subTotal);

                BookingServiceItem item = BookingServiceItem.builder()
                        .booking(booking)
                        .service(service)
                        .quantity(qty)
                        .subTotal(subTotal)
                        .build();
                booking.getServiceItems().add(item);
            }
        }

        booking.setTotalAmount(roomTotal.add(servicesTotal));

        Booking saved = bookingRepository.save(booking);
        return toResponse(saved);
    }

    @Override
    public BookingResponse getBookingById(Long id) {
        return toResponse(findBooking(id));
    }

    @Override
    public Page<BookingResponse> getMyBookings(String customerEmail, Pageable pageable) {
        User customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() -> ResourceNotFoundException.of("User", "email", customerEmail));
        return bookingRepository.findByCustomerId(customer.getId(), pageable).map(this::toResponse);
    }

    @Override
    public Page<BookingResponse> getAllBookings(BookingStatus status, Pageable pageable) {
        Page<Booking> bookings = status != null
                ? bookingRepository.findByStatus(status, pageable)
                : bookingRepository.findAll(pageable);
        return bookings.map(this::toResponse);
    }

    @Override
    @Transactional
    public BookingResponse confirmBooking(Long id) {
        Booking booking = findBooking(id);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new BadRequestException("Chỉ có thể xác nhận booking đang ở trạng thái PENDING");
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        return toResponse(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingResponse checkIn(Long id) {
        Booking booking = findBooking(id);
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BadRequestException("Chỉ có thể check-in booking đã được xác nhận (CONFIRMED)");
        }
        booking.setStatus(BookingStatus.CHECKED_IN);

        Room room = booking.getRoom();
        room.setStatus(RoomStatus.OCCUPIED);
        roomRepository.save(room);

        return toResponse(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingResponse checkOut(Long id) {
        Booking booking = findBooking(id);
        if (booking.getStatus() != BookingStatus.CHECKED_IN) {
            throw new BadRequestException("Chỉ có thể check-out booking đang ở trạng thái CHECKED_IN");
        }
        booking.setStatus(BookingStatus.CHECKED_OUT);

        Room room = booking.getRoom();
        room.setStatus(RoomStatus.CLEANING);
        roomRepository.save(room);

        return toResponse(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingResponse cancelBooking(Long id, String requesterEmail) {
        Booking booking = findBooking(id);

        User requester = userRepository.findByEmail(requesterEmail)
                .orElseThrow(() -> ResourceNotFoundException.of("User", "email", requesterEmail));

        boolean isOwner = booking.getCustomer().getId().equals(requester.getId());
        boolean isStaff = requester.getRole() == Role.ADMIN || requester.getRole() == Role.RECEPTIONIST;
        if (!isOwner && !isStaff) {
            throw new UnauthorizedException("Bạn không có quyền hủy booking này");
        }

        if (booking.getStatus() == BookingStatus.CHECKED_IN || booking.getStatus() == BookingStatus.CHECKED_OUT) {
            throw new BadRequestException("Không thể hủy booking đã check-in hoặc check-out");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        return toResponse(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public void autoCancelExpiredPendingBookings() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(PENDING_EXPIRY_HOURS);
        List<Booking> expired = bookingRepository.findByStatusAndCreatedAtBefore(BookingStatus.PENDING, cutoff);
        for (Booking booking : expired) {
            booking.setStatus(BookingStatus.CANCELLED);
        }
        if (!expired.isEmpty()) {
            bookingRepository.saveAll(expired);
            logger.info("Đã tự động hủy {} booking PENDING quá {} giờ", expired.size(), PENDING_EXPIRY_HOURS);
        }
    }

    private Booking findBooking(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Booking", "id", id));
    }

    private BookingResponse toResponse(Booking booking) {
        List<ServiceItemResponse> services = booking.getServiceItems().stream()
                .map(item -> ServiceItemResponse.builder()
                        .serviceId(item.getService().getId())
                        .serviceName(item.getService().getName())
                        .quantity(item.getQuantity())
                        .subTotal(item.getSubTotal())
                        .build())
                .toList();

        return BookingResponse.builder()
                .id(booking.getId())
                .customerId(booking.getCustomer().getId())
                .customerName(booking.getCustomer().getFullName())
                .roomId(booking.getRoom().getId())
                .roomNumber(booking.getRoom().getRoomNumber())
                .checkInDate(booking.getCheckInDate())
                .checkOutDate(booking.getCheckOutDate())
                .status(booking.getStatus())
                .totalAmount(booking.getTotalAmount())
                .numberOfGuests(booking.getNumberOfGuests())
                .note(booking.getNote())
                .services(services)
                .build();
    }
}
