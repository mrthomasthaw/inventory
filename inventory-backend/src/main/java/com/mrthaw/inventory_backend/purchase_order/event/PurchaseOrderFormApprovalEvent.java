package com.mrthaw.inventory_backend.purchase_order.event;

public record PurchaseOrderFormApprovalEvent(
        String formNo,
        Integer approvalStatus
) {
}
