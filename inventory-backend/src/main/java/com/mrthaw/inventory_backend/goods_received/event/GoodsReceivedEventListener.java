package com.mrthaw.inventory_backend.goods_received.event;

import com.mrthaw.inventory_backend.common.enum_constant.FormType;
import com.mrthaw.inventory_backend.form_approval.approval.event.SubmitForApprovalEvent;
import com.mrthaw.inventory_backend.form_approval.approval_permission.api.ApprovalPermissionApi;
import com.mrthaw.inventory_backend.form_approval.approval_setting.api.ApprovalSettingApi;
import com.mrthaw.inventory_backend.goods_received.service.GoodsReceivedService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class GoodsReceivedEventListener {

    private final ApplicationEventPublisher eventPublisher;

    private final GoodsReceivedService goodsReceivedService;

    private final ApprovalSettingApi approvalSettingApi;

    @EventListener
    public void handleGoodsReceivedSubmitEvent(GoodsReceivedSubmittedEvent event) {
        log.info("GRN submit event...");
        if(approvalSettingApi.isApprovalRequired(FormType.GOODS_RECEIVED.getCode())) {
            eventPublisher.publishEvent(SubmitForApprovalEvent.builder()
                                    .formId(event.getGoodsReceivedId())
                                    .formNo(event.getGoodsReceivedNo())
                                    .approversAndLevels(event.getApproversAndLevels())
                                    .entityAttributes(Map.of())
                                    .formSubmitted(event.isFormSubmitted())
                                    .formType(FormType.GOODS_RECEIVED.getCode())
                                    .build());
        }
    }
}
