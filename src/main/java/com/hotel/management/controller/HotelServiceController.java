package com.hotel.management.controller;

import com.hotel.management.dto.request.HotelServiceRequest;
import com.hotel.management.dto.response.ApiResponse;
import com.hotel.management.dto.response.HotelServiceResponse;
import com.hotel.management.service.HotelServiceManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
@Tag(name = "Service Management", description = "Quản lý dịch vụ khách sạn (spa, ăn sáng, giặt ủi,...)")
public class HotelServiceController {

    private final HotelServiceManagementService hotelServiceManagementService;

    @PostMapping
    @Operation(summary = "Tạo dịch vụ mới (Admin)")
    public ResponseEntity<ApiResponse<HotelServiceResponse>> createService(
            @Valid @RequestBody HotelServiceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo dịch vụ thành công",
                        hotelServiceManagementService.createService(request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật dịch vụ (Admin)")
    public ResponseEntity<ApiResponse<HotelServiceResponse>> updateService(
            @PathVariable Long id, @Valid @RequestBody HotelServiceRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Cập nhật dịch vụ thành công",
                hotelServiceManagementService.updateService(id, request)));
    }

    @GetMapping
    @Operation(summary = "Danh sách dịch vụ đang hoạt động")
    public ResponseEntity<ApiResponse<Page<HotelServiceResponse>>> getActiveServices(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(hotelServiceManagementService.getActiveServices(pageable)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Vô hiệu hóa dịch vụ (Admin)")
    public ResponseEntity<ApiResponse<Void>> deactivateService(@PathVariable Long id) {
        hotelServiceManagementService.deactivateService(id);
        return ResponseEntity.ok(ApiResponse.success("Đã vô hiệu hóa dịch vụ", null));
    }
}
