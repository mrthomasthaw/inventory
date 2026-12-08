package com.mrthaw.inventory_backend.master_data.business_location.mapper;

import com.mrthaw.inventory_backend.common.util.constant.RecordStatus;
import com.mrthaw.inventory_backend.master_data.business_location.dto.BusinessLocationResponseDto;
import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;

public class BusinessLocationMapper {

    public static BusinessLocationResponseDto toDto(BusinessLocation entity) {
        return BusinessLocationResponseDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .code(entity.getCode())
                .status(RecordStatus.getByCode(entity.getStatus())
                        .orElse(null))
                .createdTime(entity.getCreatedTime())
                .updatedTime(entity.getUpdatedTime())
                .build();
    }
}
