package com.mrthaw.inventory_backend.form_approval.approval;

import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalEvent;
import com.mrthaw.inventory_backend.form_approval.approval_setting.ApprovalSetting;
import com.mrthaw.inventory_backend.form_approval.approval_setting.ApprovalSettingResponseDto;
import com.mrthaw.inventory_backend.purchase_order.event.PurchaseOrderSubmitEvent;

public class ApprovalMapper {

    public static ApprovalSettingResponseDto toDto(ApprovalSetting entity) {
        if(entity == null)
            return null;

        return ApprovalSettingResponseDto.builder()
                .id(entity.getId())
                .formType(entity.getFormType())
                .approvalRequired(entity.isApprovalRequired())
                .numOfRequiredApprovers(entity.getNumOfRequiredApprovers())
                .build();
    }

    public static ApprovalEvent toApprovalEvent(PurchaseOrderSubmitEvent event) {
        return new ApprovalEvent(
                event.formNo(),
                event.approversAndLevels(),
                event.formType()
        );
    }
}
