package com.mrthaw.inventory_backend.purchase_order.event;

import com.mrthaw.inventory_backend.common.enum_constant.FormType;
import com.mrthaw.inventory_backend.common.util.CommonUtils;
import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalReviewCompletionEvent;
import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalReviewedEvent;
import com.mrthaw.inventory_backend.goods_received.event.GoodsReceivedSubmittedEvent;
import com.mrthaw.inventory_backend.purchase_order.mapper.PurchaseOrderMapper;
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

    @EventListener
    public void handleGoodsReceivedSubmittedEvent(GoodsReceivedSubmittedEvent event) {
        log.info("PurchaseOrderEventListener handleGoodsReceivedSubmittedEvent " + Thread.currentThread().getName());

        if(! CommonUtils.isValidString(event.referenceFormNo()))
            return;

        purchaseOrderService.updatePurchaseOrderOnGRNSubmit(event.referenceFormNo(), event.itemList(), event.grnFormStatus());
    }

    @EventListener
    public void handleFormApprovalCompletionEvent(ApprovalReviewCompletionEvent event) {
        log.info("PO form approval completion event ");

        if(! event.formType().equals(FormType.PURCHASE_ORDER.getCode()))
            return;

        purchaseOrderService.onFormApprovalDone(PurchaseOrderMapper.toFormApprovalEvent(event));
    }

}
