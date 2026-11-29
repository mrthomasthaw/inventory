package com.mrthaw.inventory_backend.inventory.stock_balance.mapper;

import com.mrthaw.inventory_backend.goods_received.event.GoodsReceivedEventItem;
import com.mrthaw.inventory_backend.goods_received.event.GoodsReceivedSubmittedEvent;
import com.mrthaw.inventory_backend.inventory.stock_balance.enum_constant.StockTransactionType;
import com.mrthaw.inventory_backend.inventory.stock_balance.event.StockEventItem;
import com.mrthaw.inventory_backend.inventory.stock_balance.event.StockTransactionEvent;

public class StockMapper {

    public static StockTransactionEvent toStockEvent(GoodsReceivedSubmittedEvent event) {
        return new StockTransactionEvent(
                event.goodsReceivedNo(),
                event.transactionType(),
                event.itemList()
                        .stream()
                        .map(StockMapper::toStockEventItem)
                        .toList(),
                event.businessLocationId()
        );
    }

    public static StockEventItem toStockEventItem(GoodsReceivedEventItem eventItem) {
        return new StockEventItem(
                eventItem.itemId(),
                eventItem.batchId(),
                eventItem.qty()
        );
    }
}
