package com.hotel.management.repository;

import com.hotel.management.entity.HotelService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HotelServiceRepository extends JpaRepository<HotelService, Long> {

    Page<HotelService> findByActiveTrue(Pageable pageable);
}
