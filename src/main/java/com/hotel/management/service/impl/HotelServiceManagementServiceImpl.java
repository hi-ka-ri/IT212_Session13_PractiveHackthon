package com.hotel.management.service.impl;

import com.hotel.management.dto.request.HotelServiceRequest;
import com.hotel.management.dto.response.HotelServiceResponse;
import com.hotel.management.entity.HotelService;
import com.hotel.management.exception.ResourceNotFoundException;
import com.hotel.management.repository.HotelServiceRepository;
import com.hotel.management.service.HotelServiceManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HotelServiceManagementServiceImpl implements HotelServiceManagementService {

    private final HotelServiceRepository hotelServiceRepository;

    @Override
    @Transactional
    public HotelServiceResponse createService(HotelServiceRequest request) {
        HotelService service = HotelService.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .active(true)
                .build();
        return toResponse(hotelServiceRepository.save(service));
    }

    @Override
    @Transactional
    public HotelServiceResponse updateService(Long id, HotelServiceRequest request) {
        HotelService service = hotelServiceRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("HotelService", "id", id));
        service.setName(request.getName());
        service.setDescription(request.getDescription());
        service.setPrice(request.getPrice());
        return toResponse(hotelServiceRepository.save(service));
    }

    @Override
    public Page<HotelServiceResponse> getActiveServices(Pageable pageable) {
        return hotelServiceRepository.findByActiveTrue(pageable).map(this::toResponse);
    }

    @Override
    @Transactional
    public void deactivateService(Long id) {
        HotelService service = hotelServiceRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("HotelService", "id", id));
        service.setActive(false);
        hotelServiceRepository.save(service);
    }

    private HotelServiceResponse toResponse(HotelService service) {
        return HotelServiceResponse.builder()
                .id(service.getId())
                .name(service.getName())
                .description(service.getDescription())
                .price(service.getPrice())
                .active(service.isActive())
                .build();
    }
}
