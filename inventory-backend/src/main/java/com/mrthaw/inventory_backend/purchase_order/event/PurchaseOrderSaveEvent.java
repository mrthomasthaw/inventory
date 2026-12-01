package com.mrthaw.inventory_backend.purchase_order.event;

import java.util.Map;

public record PurchaseOrderSaveEvent(
        Long formId,
        Map<Long, Integer> approversAndLevels,
        Map<String, Object> entityAttributes,
        Integer formType
) {
}
