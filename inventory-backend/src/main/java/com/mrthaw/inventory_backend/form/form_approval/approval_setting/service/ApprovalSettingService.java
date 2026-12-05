package com.mrthaw.inventory_backend.form.form_approval.approval_setting.service;


import com.mrthaw.inventory_backend.form.form_approval.approval_setting.dto.ApprovalSettingResponseDto;

public interface ApprovalSettingService {

    ApprovalSettingResponseDto getApprovalSettingByFormType(Integer formType);

    boolean isApprovalRequired(Integer formType);
}
