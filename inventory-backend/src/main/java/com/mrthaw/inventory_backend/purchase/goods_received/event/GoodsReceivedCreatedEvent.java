package com.mrthaw.inventory_backend.purchase.goods_received.event;


import java.time.LocalDateTime;
import java.util.List;

public record GoodsReceivedCreatedEvent(
        long goodsReceivedId,
        String referenceFormNo,
        String goodsReceivedNo,
        List<GoodsReceivedEventItem> itemList,
        LocalDateTime createdTime) {
}
