package com.mrthaw.inventory_backend.sale.sale_order.event;

import com.mrthaw.inventory_backend.form.form_approval.approval.event.ApprovalReviewCompletionEvent;
import com.mrthaw.inventory_backend.sale.sale_order.service.SaleOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class SaleOrderEventHandler {

    private final SaleOrderService saleOrderService;

    @EventListener(condition = "#event.formType == 3")
    public void handleFormApprovalCompletionEvent(ApprovalReviewCompletionEvent event) {
        log.info("sale order form approval complete.........");

        saleOrderService.onFormApprovalDone(event);
    }
}
