package com.mrthaw.inventory_backend.purchase.purchase_order.event;

public record PurchaseOrderFormApprovalEvent(
        Long formId,
        Integer formType,
        String formNo,
        Integer approvalStatus
) {
}
