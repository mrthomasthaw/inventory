package com.mrthaw.inventory_backend.form_approval.approval.event;

import com.mrthaw.inventory_backend.form_approval.approval.ApprovalMapper;
import com.mrthaw.inventory_backend.form_approval.approval.ApprovalService;
import com.mrthaw.inventory_backend.purchase_order.event.PurchaseOrderSubmitEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApprovalEventListener {

    private final ApprovalService approvalService;

    @EventListener
    public void createApprovalOnPurchaseOrderSubmit(PurchaseOrderSubmitEvent event) {
        log.info("purchase order submit event");

        approvalService.createApproval(ApprovalMapper.toApprovalEvent(event));
    }
}
