package com.mrthaw.inventory_backend.inventory.stock_balance.dto;

import com.mrthaw.inventory_backend.inventory.stock_balance.entity.StockBalance;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class StockBalanceResponseDto {

    private Long id;

    private String itemCode;

    private String itemName;

    private String businessLocation;

    private BigDecimal availableQty;

    private BigDecimal pendingQty;

    private BigDecimal totalQty;

    public static StockBalanceResponseDto toDto(StockBalance entity) {
        return StockBalanceResponseDto.builder()
                .id(entity.getId())
                .businessLocation(entity.getBusinessLocation().getName())
                .availableQty(entity.getAvailableQty())
                .pendingQty(entity.getPendingQty())
                .totalQty(entity.getAvailableQty().add(entity.getPendingQty()))
                .itemCode(entity.getItem().getItemCode())
                .itemName(entity.getItem().getItemName())
                .build();
    }
}
