package com.mrthaw.inventory_backend.sale.goods_issued.event;

import com.mrthaw.inventory_backend.form.form_approval.approval.event.ApprovalReviewCompletionEvent;
import com.mrthaw.inventory_backend.sale.goods_issued.service.GoodsIssuedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GoodsIssuedEventHandler {

    private final GoodsIssuedService goodsIssuedService;

    @EventListener(condition = "#event.formType == T(com.mrthaw.inventory_backend.common.util.constant.FormType).GOODS_ISSUED.code")
    public void handleApprovalCompletionEvent(ApprovalReviewCompletionEvent event) {
        log.info("Goods issued approval completed");

        goodsIssuedService.onFormApprovalDone(event);
    }
}
