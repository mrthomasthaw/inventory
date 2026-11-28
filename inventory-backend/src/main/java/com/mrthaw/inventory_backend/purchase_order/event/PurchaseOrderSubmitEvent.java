package com.mrthaw.inventory_backend.purchase_order.event;

import java.util.Map;

public record PurchaseOrderSubmitEvent(
        Long id,
        Map<Long, Integer> approvers
) {
}
