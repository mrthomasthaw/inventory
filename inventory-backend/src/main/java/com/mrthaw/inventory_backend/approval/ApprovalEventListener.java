package com.mrthaw.inventory_backend.approval;

import com.mrthaw.inventory_backend.purchase_order.event.PurchaseOrderSubmitEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ApprovalEventListener {

    @EventListener
    public void createApprovalOnPurchaseOrderSubmit(PurchaseOrderSubmitEvent event) {
        log.info("purchase order submit event");
    }
}
