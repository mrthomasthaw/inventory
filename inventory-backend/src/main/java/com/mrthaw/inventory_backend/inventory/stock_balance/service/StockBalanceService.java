package com.mrthaw.inventory_backend.inventory.stock_balance.service;

import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.inventory.stock_balance.dto.StockBalanceResponseDto;
import com.mrthaw.inventory_backend.inventory.stock_balance.dto.StockBalanceSearchRequestDto;
import com.mrthaw.inventory_backend.inventory.stock_balance.event.StockTransactionEvent;

public interface StockBalanceService {

    PageResult<StockBalanceResponseDto> searchStockBalances(StockBalanceSearchRequestDto searchDto);

    void handleStockIn(StockTransactionEvent stockEvent);

    void handleStockPending(StockTransactionEvent stockEvent);

    void handleStockPendingRollback(StockTransactionEvent stockEvent);

    void handleStockOut(StockTransactionEvent event);

    void handleStockOutDirect(StockTransactionEvent event);
}
