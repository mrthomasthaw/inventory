package com.mrthaw.inventory_backend.master_data.unit_measure.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class UnitMeasureUpdateRequestDto {

    @NotNull(message = "Id is required")
    private Long id;

    @NotNull(message = "Item is required")
    private Long itemId;

    @NotNull(message = "Unit is required")
    private Long unitId;

    @DecimalMin(value = "0.001", message = "Invalid value")
    private BigDecimal value;
}
