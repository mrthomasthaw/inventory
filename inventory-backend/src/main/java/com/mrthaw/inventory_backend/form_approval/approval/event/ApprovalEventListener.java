package com.mrthaw.inventory_backend.form_approval.approval.event;

import com.mrthaw.inventory_backend.form_approval.approval.mapper.ApprovalMapper;
import com.mrthaw.inventory_backend.form_approval.approval.service.ApprovalService;
import com.mrthaw.inventory_backend.form_approval.approval_setting.api.ApprovalSettingApi;
import com.mrthaw.inventory_backend.goods_received.event.GoodsReceivedSubmittedEvent;
import com.mrthaw.inventory_backend.purchase_order.event.PurchaseOrderSaveEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApprovalEventListener {

    private final ApprovalService approvalService;

    private final ApprovalSettingApi approvalSettingApi;

    @EventListener
    public void createApprovalOnFormSubmit(SubmitForApprovalEvent event) {
        log.info("form save event....");

        approvalService.handleApprovalCreation(ApprovalMapper.toApprovalEvent(event));
    }

}
