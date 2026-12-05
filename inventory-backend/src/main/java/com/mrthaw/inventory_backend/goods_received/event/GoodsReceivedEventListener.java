package com.mrthaw.inventory_backend.goods_received.event;

import com.mrthaw.inventory_backend.form.form_approval.approval.event.ApprovalReviewCompletionEvent;
import com.mrthaw.inventory_backend.form.form_approval.approval_setting.api.ApprovalSettingApi;
import com.mrthaw.inventory_backend.goods_received.service.GoodsReceivedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GoodsReceivedEventListener {

    private final ApplicationEventPublisher eventPublisher;

    private final GoodsReceivedService goodsReceivedService;

    private final ApprovalSettingApi approvalSettingApi;


    @EventListener(condition = "#event.formType == 2")
    public void handleFormApprovalCompletionEvent(ApprovalReviewCompletionEvent event) {
        log.info("GRN review completion event...");

        goodsReceivedService.onFormApprovalDone(event);
    }
}
