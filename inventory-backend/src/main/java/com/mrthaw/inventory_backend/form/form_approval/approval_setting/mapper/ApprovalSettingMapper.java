package com.mrthaw.inventory_backend.form.form_approval.approval_setting.mapper;

import com.mrthaw.inventory_backend.form.form_approval.approval_setting.entity.ApprovalSetting;
import com.mrthaw.inventory_backend.form.form_approval.approval_setting.dto.ApprovalSettingResponseDto;

public class ApprovalSettingMapper {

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
}
