package com.mrthaw.inventory_backend.inventory.stock_balance.controller;

import com.mrthaw.inventory_backend.common.response.ApiResponse;
import com.mrthaw.inventory_backend.common.util.PageResult;
import com.mrthaw.inventory_backend.goods_received.event.GoodsReceivedEventItem;
import com.mrthaw.inventory_backend.inventory.stock_balance.dto.StockBalanceResponseDto;
import com.mrthaw.inventory_backend.inventory.stock_balance.dto.StockBalanceSearchRequestDto;
import com.mrthaw.inventory_backend.inventory.stock_balance.service.StockBalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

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

    @GetMapping("/test")
    public String test() throws InterruptedException {

        ExecutorService executorService = Executors.newFixedThreadPool(2);

        for(int i = 0; i < 3; i++){
            executorService.submit(() -> {
                System.out.println(Thread.currentThread().getName() + ".... running .....");
                stockBalanceService.updateStockBalanceAvailableQty(3L, List.of(
                        new GoodsReceivedEventItem(5L, null, BigDecimal.valueOf(10))
                ));
            });
        }

        executorService.shutdown();

        boolean wait = executorService.awaitTermination(60L, TimeUnit.SECONDS);

        return "success";
    }
}
