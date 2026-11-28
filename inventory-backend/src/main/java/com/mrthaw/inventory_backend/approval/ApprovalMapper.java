package com.mrthaw.inventory_backend.approval;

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
}
