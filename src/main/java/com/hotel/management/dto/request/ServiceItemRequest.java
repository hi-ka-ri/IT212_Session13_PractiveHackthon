package com.hotel.management.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceItemRequest {

    @NotNull(message = "Dịch vụ không được để trống")
    private Long serviceId;

    @Positive(message = "Số lượng phải lớn hơn 0")
    @Builder.Default
    private Integer quantity = 1;
}
