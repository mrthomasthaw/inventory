package com.mrthaw.inventory_backend.master_data.batch.mapper;

import com.mrthaw.inventory_backend.master_data.batch.dto.BatchResponseDto;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;

public class BatchMapper {

    public static BatchResponseDto toDto(Batch entity) {
        return BatchResponseDto.builder()
                .id(entity.getId())
                .batchNo(entity.getBatchNo())
                .itemName(entity.getItem() != null ? entity.getItem().getItemName() : null)
                .itemCode(entity.getItem() != null ? entity.getItem().getItemCode() : null)
                .expiryDate(entity.getExpiryDate())
                .createdTime(entity.getCreatedTime())
                .updatedTime(entity.getUpdatedTime())
                .build();
    }
}
