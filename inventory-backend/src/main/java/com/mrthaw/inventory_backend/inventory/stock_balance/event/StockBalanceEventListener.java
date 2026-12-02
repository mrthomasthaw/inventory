package com.mrthaw.inventory_backend.inventory.stock_balance.event;

import com.mrthaw.inventory_backend.inventory.stock_balance.service.StockBalanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class StockBalanceEventListener {

    private final StockBalanceService stockBalanceService;

    //grn approval, grn direct submit
    @EventListener
    public void handleStockInEvent(StockTransactionEvent event) {
        log.info("Stock in event");

        stockBalanceService.handleStockIn(event);
    }
}
