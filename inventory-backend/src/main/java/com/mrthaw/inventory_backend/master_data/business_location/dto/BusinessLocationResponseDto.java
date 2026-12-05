package com.mrthaw.inventory_backend.master_data.business_location.dto;

import com.mrthaw.inventory_backend.common.util.constant.LocationType;
import com.mrthaw.inventory_backend.common.util.constant.RecordStatus;
import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class BusinessLocationResponseDto {

    private Long id;

    private String code;

    private String name;

    private LocationType locationType;

    private RecordStatus status;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;

    public static BusinessLocationResponseDto toDto(BusinessLocation entity) {
        return BusinessLocationResponseDto.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .locationType(LocationType.getByCode(entity.getLocationType())
                        .orElse(null))
                .status(RecordStatus.getByCode(entity.getStatus())
                        .orElse(null))
                .createdTime(entity.getCreatedTime())
                .updatedTime(entity.getUpdatedTime())
                .build();

    }
}
