package com.mrthaw.inventory_backend.master_data.batch.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class BatchUpdateRequestDto {

    @NotNull(message = "Id is required")
    private Long id;

    private String batchNo;

    private Long itemId;

    private LocalDate expiryDate;
}
