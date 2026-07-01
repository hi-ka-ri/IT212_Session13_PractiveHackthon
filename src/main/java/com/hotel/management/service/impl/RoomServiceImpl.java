package com.hotel.management.service.impl;

import com.hotel.management.dto.request.RoomRequest;
import com.hotel.management.dto.response.RoomResponse;
import com.hotel.management.entity.Room;
import com.hotel.management.entity.RoomStatus;
import com.hotel.management.entity.RoomType;
import com.hotel.management.exception.ConflictException;
import com.hotel.management.exception.ResourceNotFoundException;
import com.hotel.management.repository.RoomRepository;
import com.hotel.management.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;

    @Override
    @Transactional
    public RoomResponse createRoom(RoomRequest request) {
        if (roomRepository.existsByRoomNumber(request.getRoomNumber())) {
            throw new ConflictException("Số phòng đã tồn tại: " + request.getRoomNumber());
        }
        Room room = Room.builder()
                .roomNumber(request.getRoomNumber())
                .roomType(request.getRoomType())
                .status(request.getStatus() != null ? request.getStatus() : RoomStatus.AVAILABLE)
                .pricePerNight(request.getPricePerNight())
                .floor(request.getFloor())
                .capacity(request.getCapacity())
                .description(request.getDescription())
                .build();
        return toResponse(roomRepository.save(room));
    }

    @Override
    @Transactional
    public RoomResponse updateRoom(Long id, RoomRequest request) {
        Room room = findRoom(id);

        if (!room.getRoomNumber().equals(request.getRoomNumber())
                && roomRepository.existsByRoomNumber(request.getRoomNumber())) {
            throw new ConflictException("Số phòng đã tồn tại: " + request.getRoomNumber());
        }

        room.setRoomNumber(request.getRoomNumber());
        room.setRoomType(request.getRoomType());
        if (request.getStatus() != null) {
            room.setStatus(request.getStatus());
        }
        room.setPricePerNight(request.getPricePerNight());
        room.setFloor(request.getFloor());
        room.setCapacity(request.getCapacity());
        room.setDescription(request.getDescription());

        return toResponse(roomRepository.save(room));
    }

    @Override
    public RoomResponse getRoomById(Long id) {
        return toResponse(findRoom(id));
    }

    @Override
    public Page<RoomResponse> getRooms(RoomStatus status, RoomType type, Pageable pageable) {
        Page<Room> rooms;
        if (status != null) {
            rooms = roomRepository.findByStatus(status, pageable);
        } else if (type != null) {
            rooms = roomRepository.findByRoomType(type, pageable);
        } else {
            rooms = roomRepository.findAll(pageable);
        }
        return rooms.map(this::toResponse);
    }

    @Override
    public List<RoomResponse> getAvailableRooms(LocalDate checkIn, LocalDate checkOut) {
        if (!checkOut.isAfter(checkIn)) {
            throw new com.hotel.management.exception.BadRequestException(
                    "Ngày check-out phải sau ngày check-in");
        }
        return roomRepository.findAvailableRooms(checkIn, checkOut)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public void deleteRoom(Long id) {
        Room room = findRoom(id);
        roomRepository.delete(room);
    }

    @Override
    @Transactional
    public RoomResponse updateStatus(Long id, RoomStatus status) {
        Room room = findRoom(id);
        room.setStatus(status);
        return toResponse(roomRepository.save(room));
    }

    private Room findRoom(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Room", "id", id));
    }

    private RoomResponse toResponse(Room room) {
        return RoomResponse.builder()
                .id(room.getId())
                .roomNumber(room.getRoomNumber())
                .roomType(room.getRoomType())
                .status(room.getStatus())
                .pricePerNight(room.getPricePerNight())
                .floor(room.getFloor())
                .capacity(room.getCapacity())
                .description(room.getDescription())
                .build();
    }
}
