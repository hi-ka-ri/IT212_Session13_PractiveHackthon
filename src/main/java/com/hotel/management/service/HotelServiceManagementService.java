package com.hotel.management.service;

import com.hotel.management.dto.request.HotelServiceRequest;
import com.hotel.management.dto.response.HotelServiceResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface HotelServiceManagementService {
    HotelServiceResponse createService(HotelServiceRequest request);
    HotelServiceResponse updateService(Long id, HotelServiceRequest request);
    Page<HotelServiceResponse> getActiveServices(Pageable pageable);
    void deactivateService(Long id);
}
