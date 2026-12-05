package com.mrthaw.inventory_backend.inventory.stock_history.controller;

import com.mrthaw.inventory_backend.common.web.response.ApiResponse;
import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.inventory.stock_history.dto.StockHistoryResponseDto;
import com.mrthaw.inventory_backend.inventory.stock_history.dto.StockHistorySearchRequestDto;
import com.mrthaw.inventory_backend.inventory.stock_history.service.StockHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/stock-histories")
@CrossOrigin(origins = "${front-end.server-address}")
@RequiredArgsConstructor
public class StockHistoryController {

    private final StockHistoryService stockHistoryService;

    @PostMapping("/search")
    public ApiResponse<PageResult<StockHistoryResponseDto>> searchStockHistories(@RequestBody StockHistorySearchRequestDto searchDto) {
        return ApiResponse.success(stockHistoryService.searchStockHistories(searchDto));
    }
}
