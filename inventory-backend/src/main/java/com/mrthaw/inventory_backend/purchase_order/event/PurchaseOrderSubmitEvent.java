package com.mrthaw.inventory_backend.purchase_order.event;

import java.util.Map;

public record PurchaseOrderSubmitEvent(
        String formNo,
        Map<Long, Integer> approversAndLevels,
        int formType
) {
}
