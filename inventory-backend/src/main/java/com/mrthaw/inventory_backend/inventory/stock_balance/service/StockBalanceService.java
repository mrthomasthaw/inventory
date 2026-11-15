package com.mrthaw.inventory_backend.inventory.stock_balance.service;

import com.mrthaw.inventory_backend.common.util.PageResult;
import com.mrthaw.inventory_backend.inventory.stock_balance.dto.StockBalanceResponseDto;
import com.mrthaw.inventory_backend.inventory.stock_balance.dto.StockBalanceSearchRequestDto;

public interface StockBalanceService {

    PageResult<StockBalanceResponseDto> searchStockBalances(StockBalanceSearchRequestDto searchDto);
}
