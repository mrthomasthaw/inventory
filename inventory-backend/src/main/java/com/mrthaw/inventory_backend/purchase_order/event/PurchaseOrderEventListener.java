package com.mrthaw.inventory_backend.purchase_order.event;

import com.mrthaw.inventory_backend.common.enum_constant.FormType;
import com.mrthaw.inventory_backend.common.util.CommonUtils;
import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalReviewCompletionEvent;
import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalReviewedEvent;
import com.mrthaw.inventory_backend.form_approval.approval.event.SubmitForApprovalEvent;
import com.mrthaw.inventory_backend.form_approval.approval_setting.api.ApprovalSettingApi;

import com.mrthaw.inventory_backend.purchase_order.service.PurchaseOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.swing.text.html.FormSubmitEvent;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class PurchaseOrderEventListener {

    private final PurchaseOrderService purchaseOrderService;

    private final ApprovalSettingApi approvalSettingApi;

    private final ApplicationEventPublisher applicationEventPublisher;

    @EventListener(condition = "#event.formType == 1")
    public void handleFormApprovalCompletionEvent(ApprovalReviewCompletionEvent event) {
        log.info("PO form approval completion event ");
        purchaseOrderService.onFormApprovalDone(event);
    }

    @EventListener
    public void handlePurchaseOrderSubmittedEvent(PurchaseOrderSaveEvent event) {
        if(approvalSettingApi.isApprovalRequired(event.getFormType())) {
            applicationEventPublisher.publishEvent(SubmitForApprovalEvent.builder()
                    .formId(event.getFormId())
                    .formNo(event.getFormNo())
                    .approversAndLevels(event.getApproversAndLevels())
                    .entityAttributes(Map.of())
                    .formSubmitted(true)
                    .formType(FormType.PURCHASE_ORDER.getCode())
                    .build());
        }
    }
}
