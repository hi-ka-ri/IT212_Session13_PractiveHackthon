package com.hotel.management.service;

import com.hotel.management.dto.request.RoomRequest;
import com.hotel.management.dto.response.RoomResponse;
import com.hotel.management.entity.RoomStatus;
import com.hotel.management.entity.RoomType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface RoomService {
    RoomResponse createRoom(RoomRequest request);
    RoomResponse updateRoom(Long id, RoomRequest request);
    RoomResponse getRoomById(Long id);
    Page<RoomResponse> getRooms(RoomStatus status, RoomType type, Pageable pageable);
    List<RoomResponse> getAvailableRooms(LocalDate checkIn, LocalDate checkOut);
    void deleteRoom(Long id);
    RoomResponse updateStatus(Long id, RoomStatus status);
}
