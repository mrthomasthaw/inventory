package com.mrthaw.inventory_backend.inventory.stock_balance.event;

import java.math.BigDecimal;

public record StockEventItem(
        long itemId,
        Long batchId, // it could be null
        BigDecimal qty
) {
}
