package com.mrthaw.inventory_backend.inventory.stock_history.dto;

import com.mrthaw.inventory_backend.inventory.stock_balance.enum_constant.StockTransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class StockHistoryResponseDto {

    private Long id;

    private String formNo;

    private String itemCode;

    private String businessLocation;

    private String batch;

    private BigDecimal qty;

    private StockTransactionType transactionType;
}
