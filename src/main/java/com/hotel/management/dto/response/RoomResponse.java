package com.hotel.management.dto.response;

import com.hotel.management.entity.RoomStatus;
import com.hotel.management.entity.RoomType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomResponse {

    private Long id;
    private String roomNumber;
    private RoomType roomType;
    private RoomStatus status;
    private BigDecimal pricePerNight;
    private Integer floor;
    private Integer capacity;
    private String description;
}
