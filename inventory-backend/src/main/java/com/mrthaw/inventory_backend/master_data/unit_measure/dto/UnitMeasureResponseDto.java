package com.mrthaw.inventory_backend.master_data.unit_measure.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class UnitMeasureResponseDto {

    private Long id;

    private String itemName;

    private String unitName;

    private Long unitId;

    private BigDecimal value;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}
