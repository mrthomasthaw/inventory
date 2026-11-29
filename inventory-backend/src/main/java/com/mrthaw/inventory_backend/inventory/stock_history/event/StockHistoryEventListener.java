package com.mrthaw.inventory_backend.inventory.stock_history.event;

import com.mrthaw.inventory_backend.inventory.stock_balance.event.StockTransactionEvent;
import com.mrthaw.inventory_backend.inventory.stock_history.service.StockHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class StockHistoryEventListener {

    private final StockHistoryService stockHistoryService;

    @EventListener
    public void handleStockTransactionEvent(StockTransactionEvent stockEvent) {
        log.info("stock transaction event..");

        stockHistoryService.recordStockTransaction(stockEvent);
    }
}
