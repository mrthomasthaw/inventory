package com.mrthaw.inventory_backend.master_data.unit_measure.mapper;

import com.mrthaw.inventory_backend.master_data.unit_measure.dto.UnitMeasureResponseDto;
import com.mrthaw.inventory_backend.master_data.unit_measure.entity.UnitMeasure;

public class UnitMeasureMapper {

    public static UnitMeasureResponseDto toDto(UnitMeasure entity) {
        return UnitMeasureResponseDto.builder()
                .id(entity.getId())
                .itemName(entity.getItem().getItemName())
                .unitId(entity.getUnit().getId())
                .unitName(entity.getUnit().getName())
                .value(entity.getValue())
                .build();
    }
}
