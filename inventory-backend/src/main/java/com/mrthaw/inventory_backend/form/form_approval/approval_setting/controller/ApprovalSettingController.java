package com.mrthaw.inventory_backend.form.form_approval.approval_setting.controller;

import com.mrthaw.inventory_backend.common.web.response.ApiResponse;
import com.mrthaw.inventory_backend.form.form_approval.approval_setting.dto.ApprovalSettingResponseDto;
import com.mrthaw.inventory_backend.form.form_approval.approval_setting.service.ApprovalSettingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/approval-settings")
@CrossOrigin(origins = "${front-end.server-address}")
@RequiredArgsConstructor
public class ApprovalSettingController {

    private final ApprovalSettingService approvalSettingService;

    @GetMapping
    public ApiResponse<ApprovalSettingResponseDto> getApprovalSetting(@RequestParam("formType") Integer formType) {
        System.out.println("formType : " + formType);
        return ApiResponse.success(approvalSettingService.getApprovalSettingByFormType(formType));
    }
}
