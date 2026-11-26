package com.mrthaw.inventory_backend.master_data.batch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class BatchCreateRequestDto {

    @NotBlank(message = "Batch No is required")
    private String batchNo;

    @NotNull(message = "Item is required")
    private Long itemId;

    @NotNull(message = "Expiry Date is required")
    private LocalDate expiryDate;
}
