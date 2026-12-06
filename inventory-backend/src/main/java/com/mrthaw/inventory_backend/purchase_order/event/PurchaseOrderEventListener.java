package com.mrthaw.inventory_backend.purchase_order.event;

import com.mrthaw.inventory_backend.common.util.constant.FormType;
import com.mrthaw.inventory_backend.form.form_approval.approval.event.ApprovalReviewCompletionEvent;
import com.mrthaw.inventory_backend.form.form_approval.approval.event.SubmitForApprovalEvent;
import com.mrthaw.inventory_backend.form.form_approval.approval_setting.api.ApprovalSettingApi;

import com.mrthaw.inventory_backend.purchase_order.service.PurchaseOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;


@Component
@Slf4j
@RequiredArgsConstructor
public class PurchaseOrderEventListener {

    private final PurchaseOrderService purchaseOrderService;


    @EventListener(condition = "#event.formType == T(com.mrthaw.inventory_backend.common.util.constant.FormType).PURCHASE_ORDER.code")
    public void handleFormApprovalCompletionEvent(ApprovalReviewCompletionEvent event) {
        log.info("PO form approval completion event ");
        purchaseOrderService.onFormApprovalDone(event);
    }

//    @EventListener
//    public void handlePurchaseOrderSubmittedEvent(PurchaseOrderSaveEvent event) {
//        if(approvalSettingApi.isApprovalRequired(event.getFormType())) {
//            applicationEventPublisher.publishEvent(SubmitForApprovalEvent.builder()
//                    .formId(event.getFormId())
//                    .formNo(event.getFormNo())
//                    .approversAndLevels(event.getApproversAndLevels())
//                    .formSubmitted(true)
//                    .formType(FormType.PURCHASE_ORDER.getCode())
//                    .build());
//        }
//    }
}
