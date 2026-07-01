package com.hotel.management.service.impl;

import com.hotel.management.dto.response.RevenueReportResponse;
import com.hotel.management.entity.Booking;
import com.hotel.management.entity.BookingStatus;
import com.hotel.management.exception.BadRequestException;
import com.hotel.management.repository.BookingRepository;
import com.hotel.management.repository.RoomRepository;
import com.hotel.management.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;

    @Override
    public RevenueReportResponse getRevenueReport(LocalDate fromDate, LocalDate toDate) {
        if (fromDate.isAfter(toDate)) {
            throw new BadRequestException("fromDate phải trước hoặc bằng toDate");
        }

        List<Booking> completed = bookingRepository.findCompletedBookingsBetween(fromDate, toDate);

        BigDecimal totalRevenue = completed.stream()
                .map(Booking::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalCheckIns = bookingRepository.countByStatus(BookingStatus.CHECKED_IN);
        long totalCancellations = bookingRepository.countByStatus(BookingStatus.CANCELLED);

        long totalRooms = roomRepository.count();
        long occupiedRooms = bookingRepository.countByStatus(BookingStatus.CHECKED_IN);
        BigDecimal occupancyRate = totalRooms > 0
                ? BigDecimal.valueOf(occupiedRooms)
                        .divide(BigDecimal.valueOf(totalRooms), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;

        Map<LocalDate, List<Booking>> byDate = completed.stream()
                .collect(Collectors.groupingBy(Booking::getCheckOutDate, TreeMap::new, Collectors.toList()));

        List<RevenueReportResponse.DailyRevenue> dailyBreakdown = byDate.entrySet().stream()
                .map(entry -> RevenueReportResponse.DailyRevenue.builder()
                        .date(entry.getKey())
                        .revenue(entry.getValue().stream()
                                .map(Booking::getTotalAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add))
                        .bookingCount((long) entry.getValue().size())
                        .build())
                .toList();

        return RevenueReportResponse.builder()
                .fromDate(fromDate)
                .toDate(toDate)
                .totalRevenue(totalRevenue)
                .totalBookings((long) completed.size())
                .totalCheckIns(totalCheckIns)
                .totalCancellations(totalCancellations)
                .occupancyRate(occupancyRate)
                .dailyBreakdown(dailyBreakdown)
                .build();
    }
}
