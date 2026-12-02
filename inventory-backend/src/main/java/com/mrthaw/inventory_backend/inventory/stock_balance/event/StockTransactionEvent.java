package com.mrthaw.inventory_backend.inventory.stock_balance.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class StockTransactionEvent {

    private String formNo;

    private int transactionType;

    private List<StockEventItem> eventItems;

    private long businessLocationId;

}
