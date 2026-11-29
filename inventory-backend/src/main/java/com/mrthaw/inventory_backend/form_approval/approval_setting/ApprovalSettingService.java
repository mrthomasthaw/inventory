package com.mrthaw.inventory_backend.form_approval.approval_setting;


public interface ApprovalSettingService {

    ApprovalSettingResponseDto getApprovalSettingByFormType(Integer formType);
}
