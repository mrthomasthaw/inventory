package com.mrthaw.inventory_backend.purchase.goods_received.event;

import com.mrthaw.inventory_backend.purchase.goods_received.entity.GoodsReceivedItem;

import java.math.BigDecimal;

public record GoodsReceivedEventItem(
        Long itemId,
        Long batchId,
        BigDecimal qty
) {
    public static GoodsReceivedEventItem toEventItem(GoodsReceivedItem item) {
        return new GoodsReceivedEventItem(item.getItem().getId(), item.getBatch() != null ?
                item.getBatch().getId() : null, item.getQty());
    }
}
