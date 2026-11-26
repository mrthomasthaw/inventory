package com.mrthaw.inventory_backend.master_data.batch.dto;

import com.mrthaw.inventory_backend.common.enum_constant.RecordStatus;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BatchResponseDto {

    private Long id;

    private Integer no;

    private String batchNo;

    private String itemName;

    private String itemCode;

    private LocalDate expiryDate;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}
