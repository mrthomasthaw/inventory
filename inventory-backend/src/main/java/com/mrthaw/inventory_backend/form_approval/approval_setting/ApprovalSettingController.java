package com.mrthaw.inventory_backend.form_approval.approval_setting;

import com.mrthaw.inventory_backend.common.response.ApiResponse;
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
