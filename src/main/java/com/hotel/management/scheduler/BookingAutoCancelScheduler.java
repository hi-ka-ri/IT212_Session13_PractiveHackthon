package com.hotel.management.scheduler;

import com.hotel.management.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Business rule: booking ở trạng thái PENDING quá 24 giờ sẽ tự động bị hủy.
 * Chạy mỗi 15 phút để kiểm tra và hủy các booking hết hạn.
 */
@Component
@RequiredArgsConstructor
public class BookingAutoCancelScheduler {

    private static final Logger logger = LoggerFactory.getLogger(BookingAutoCancelScheduler.class);

    private final BookingService bookingService;

    @Scheduled(fixedRate = 15 * 60 * 1000) // mỗi 15 phút
    public void cancelExpiredPendingBookings() {
        logger.debug("Đang kiểm tra các booking PENDING quá hạn...");
        bookingService.autoCancelExpiredPendingBookings();
    }
}
