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
    @EventListener(condition = "#event.transactionType == T(com.mrthaw.inventory_backend.inventory.stock_balance.enum_constant.StockTransactionType).TRANSACTION_IN.code")
    public void handleStockInEvent(StockTransactionEvent event) {
        log.info("Stock in event");

        stockBalanceService.handleStockIn(event);
    }

    @EventListener(condition = "#event.transactionType == T(com.mrthaw.inventory_backend.inventory.stock_balance.enum_constant.StockTransactionType).TRANSACTION_PENDING.code")
    public void handleStockPendingEvent(StockTransactionEvent event) {
        log.info("Stock pending event");

        stockBalanceService.handleStockPending(event);
    }

    @EventListener(condition = "#event.transactionType == T(com.mrthaw.inventory_backend.inventory.stock_balance.enum_constant.StockTransactionType).TRANSACTION_PENDING_ROLLBACK.code")
    public void handleStockPendingRollBack(StockTransactionEvent event) {
        log.info("Stock pending rollback");

        stockBalanceService.handleStockPendingRollback(event);
    }

    @EventListener(condition = "#event.transactionType == T(com.mrthaw.inventory_backend.inventory.stock_balance.enum_constant.StockTransactionType).TRANSACTION_OUT.code")
    public void handleStockOutEvent(StockTransactionEvent event) {
        log.info("Stock out event");

        stockBalanceService.handleStockOut(event);
    }

    @EventListener(condition = "#event.transactionType == T(com.mrthaw.inventory_backend.inventory.stock_balance.enum_constant.StockTransactionType).TRANSACTION_OUT_DIRECT.code")
    public void handleStockOutDirectEvent(StockTransactionEvent event) {
        log.info("Stock out direct event");

        stockBalanceService.handleStockOutDirect(event);
    }
}
