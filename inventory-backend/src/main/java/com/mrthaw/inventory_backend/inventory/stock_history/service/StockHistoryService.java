package com.mrthaw.inventory_backend.inventory.stock_history.service;

import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.inventory.stock_balance.event.StockTransactionEvent;
import com.mrthaw.inventory_backend.inventory.stock_history.dto.StockHistoryResponseDto;
import com.mrthaw.inventory_backend.inventory.stock_history.dto.StockHistorySearchRequestDto;

public interface StockHistoryService {

    void recordStockTransaction(StockTransactionEvent stockEvent);

    PageResult<StockHistoryResponseDto> searchStockHistories(StockHistorySearchRequestDto searchDto);
}
