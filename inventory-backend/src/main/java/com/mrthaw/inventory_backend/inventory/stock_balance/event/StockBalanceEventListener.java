package com.mrthaw.inventory_backend.inventory.stock_balance.event;

import com.mrthaw.inventory_backend.common.enum_constant.FormStatus;
import com.mrthaw.inventory_backend.goods_received.event.GoodsReceivedSubmittedEvent;
import com.mrthaw.inventory_backend.inventory.stock_balance.mapper.StockMapper;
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

    @EventListener
    public void handleGoodsReceivedSubmitEvent(GoodsReceivedSubmittedEvent event) {
        log.info("GRN submit event");

        if(! event.getGrnFormStatus().equals(FormStatus.COMPLETE.getCode()))
            return;

        stockBalanceService.handleStockIn(StockMapper.toStockEvent(event));
    }
}
