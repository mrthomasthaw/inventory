package com.mrthaw.inventory_backend.inventory.stock_balance.event;

import java.math.BigDecimal;
import java.util.List;

public record StockTransactionEvent(
        String formNo,
        int transactionType,
        List<StockEventItem> eventItems,
        long businessLocationId
) {
}
