package com.mrthaw.inventory_backend.goods_received.event;

import java.time.LocalDateTime;
import java.util.List;

public record GoodsReceivedSubmittedEvent(
        long goodsReceivedId,
        String referenceFormNo,
        String goodsReceivedNo,
        List<GoodsReceivedEventItem> itemList,
        Integer grnFormStatus,
        Long businessLocationId,
        int transactionType,
        LocalDateTime createdTime
) {
}
