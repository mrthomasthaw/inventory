package com.mrthaw.inventory_backend.purchase_order.event;

import com.mrthaw.inventory_backend.common.enum_constant.FormType;
import com.mrthaw.inventory_backend.common.util.CommonUtils;
import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalReviewCompletionEvent;
import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalReviewedEvent;
import com.mrthaw.inventory_backend.form_approval.approval.event.SubmitForApprovalEvent;
import com.mrthaw.inventory_backend.form_approval.approval_setting.api.ApprovalSettingApi;
import com.mrthaw.inventory_backend.goods_received.event.GoodsReceivedSubmittedEvent;
import com.mrthaw.inventory_backend.purchase_order.mapper.PurchaseOrderMapper;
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

    @EventListener
    public void handleGoodsReceivedSubmittedEvent(GoodsReceivedSubmittedEvent event) {
        log.info("PurchaseOrderEventListener handleGoodsReceivedSubmittedEvent " + Thread.currentThread().getName());

        if(! CommonUtils.isValidString(event.getReferenceFormNo()))
            return;

        purchaseOrderService.updatePurchaseOrderOnGRNSubmit(event.getReferenceFormNo(), event.getItemList(), event.getGrnFormStatus());
    }

    @EventListener
    public void handleFormApprovalCompletionEvent(ApprovalReviewCompletionEvent event) {
        log.info("PO form approval completion event ");

        if(! event.formType().equals(FormType.PURCHASE_ORDER.getCode()))
            return;

        purchaseOrderService.onFormApprovalDone(PurchaseOrderMapper.toFormApprovalEvent(event));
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
