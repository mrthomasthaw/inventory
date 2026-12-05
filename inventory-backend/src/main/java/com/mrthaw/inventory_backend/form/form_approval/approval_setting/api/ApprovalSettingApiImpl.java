package com.mrthaw.inventory_backend.form.form_approval.approval_setting.api;


import com.mrthaw.inventory_backend.form.form_approval.approval_setting.service.ApprovalSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ApprovalSettingApiImpl implements ApprovalSettingApi {

    private final ApprovalSettingService approvalSettingService;

    @Override
    public boolean isApprovalRequired(Integer formType) {
        return approvalSettingService.isApprovalRequired(formType);
    }
}
