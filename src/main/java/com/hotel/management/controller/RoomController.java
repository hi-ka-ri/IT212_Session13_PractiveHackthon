package com.hotel.management.controller;

import com.hotel.management.dto.request.RoomRequest;
import com.hotel.management.dto.response.ApiResponse;
import com.hotel.management.dto.response.RoomResponse;
import com.hotel.management.entity.RoomStatus;
import com.hotel.management.entity.RoomType;
import com.hotel.management.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
@Tag(name = "Room Management", description = "Quản lý phòng khách sạn")
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    @Operation(summary = "Tạo phòng mới (Admin)")
    public ResponseEntity<ApiResponse<RoomResponse>> createRoom(@Valid @RequestBody RoomRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo phòng thành công", roomService.createRoom(request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật thông tin phòng (Admin)")
    public ResponseEntity<ApiResponse<RoomResponse>> updateRoom(
            @PathVariable Long id, @Valid @RequestBody RoomRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Cập nhật phòng thành công", roomService.updateRoom(id, request)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lấy thông tin phòng theo ID")
    public ResponseEntity<ApiResponse<RoomResponse>> getRoomById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(roomService.getRoomById(id)));
    }

    @GetMapping
    @Operation(summary = "Lấy danh sách phòng (lọc theo trạng thái/loại)")
    public ResponseEntity<ApiResponse<Page<RoomResponse>>> getRooms(
            @RequestParam(required = false) RoomStatus status,
            @RequestParam(required = false) RoomType type,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(roomService.getRooms(status, type, pageable)));
    }

    @GetMapping("/available")
    @Operation(summary = "Tìm phòng còn trống theo khoảng ngày")
    public ResponseEntity<ApiResponse<List<RoomResponse>>> getAvailableRooms(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {
        return ResponseEntity.ok(ApiResponse.success(roomService.getAvailableRooms(checkIn, checkOut)));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Cập nhật trạng thái phòng (Admin/Receptionist)")
    public ResponseEntity<ApiResponse<RoomResponse>> updateStatus(
            @PathVariable Long id, @RequestParam RoomStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trạng thái thành công",
                roomService.updateStatus(id, status)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa phòng (Admin)")
    public ResponseEntity<ApiResponse<Void>> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa phòng thành công", null));
    }
}
