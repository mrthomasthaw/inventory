package com.mrthaw.inventory_backend.inventory.stock_balance.controller;

import com.mrthaw.inventory_backend.common.response.ApiResponse;
import com.mrthaw.inventory_backend.common.util.PageResult;
import com.mrthaw.inventory_backend.inventory.stock_balance.dto.StockBalanceResponseDto;
import com.mrthaw.inventory_backend.inventory.stock_balance.dto.StockBalanceSearchRequestDto;
import com.mrthaw.inventory_backend.inventory.stock_balance.service.StockBalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/stock-balances")
@CrossOrigin(origins = "${front-end.server-address}")
@RequiredArgsConstructor
public class StockBalanceController {

    private final StockBalanceService stockBalanceService;

    @PostMapping("/search")
    public ApiResponse<PageResult<StockBalanceResponseDto>> searchStockBalances(@RequestBody StockBalanceSearchRequestDto searchDto){
        return ApiResponse.success(stockBalanceService.searchStockBalances(searchDto));
    }
}
