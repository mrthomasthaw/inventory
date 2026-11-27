package com.mrthaw.inventory_backend.inventory.stock_balance.event;

import com.mrthaw.inventory_backend.common.enum_constant.FormStatus;
import com.mrthaw.inventory_backend.goods_received.event.GoodsReceivedSubmittedEvent;
import com.mrthaw.inventory_backend.inventory.stock_balance.service.StockBalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StockBalanceEventListener {

    private final StockBalanceService stockBalanceService;

    @EventListener
    public void handleGoodsReceivedSubmitEvent(GoodsReceivedSubmittedEvent event) {
        System.out.println("My event");

        if(! event.grnFormStatus().equals(FormStatus.COMPLETE.getCode()))
            return;

        stockBalanceService.updateStockBalanceAvailableQty(event.businessLocationId(), event.itemList());
    }
}
