package com.mrthaw.inventory_backend.inventory.stock_history.mapper;

import com.mrthaw.inventory_backend.inventory.stock_balance.enum_constant.StockTransactionType;
import com.mrthaw.inventory_backend.inventory.stock_history.dto.StockHistoryResponseDto;
import com.mrthaw.inventory_backend.inventory.stock_history.entity.StockHistory;

public class StockHistoryMapper {

    public static StockHistoryResponseDto toDto(StockHistory entity) {
        return StockHistoryResponseDto.builder()
                .id(entity.getId())
                .formNo(entity.getFormNo())
                .itemCode(entity.getItem() != null ? entity.getItem().getItemCode() : null)
                .businessLocation(entity.getBusinessLocation() != null ? entity.getBusinessLocation().getName() : null)
                .batch(entity.getBatch() != null ? entity.getBatch().getBatchNo() : null)
                .qty(entity.getQty())
                .transactionType(StockTransactionType.getByCode(entity.getTransactionType())
                        .orElse(null))
                .build();
    }
}
