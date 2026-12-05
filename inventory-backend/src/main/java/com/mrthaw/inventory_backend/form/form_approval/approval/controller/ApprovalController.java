package com.mrthaw.inventory_backend.form.form_approval.approval.controller;

import com.mrthaw.inventory_backend.common.web.response.ApiResponse;
import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.form.form_approval.approval.dto.ApprovalRequestDto;
import com.mrthaw.inventory_backend.form.form_approval.approval.dto.ApprovalResponseDto;
import com.mrthaw.inventory_backend.form.form_approval.approval.dto.ApprovalSearchRequestDto;
import com.mrthaw.inventory_backend.form.form_approval.approval.service.ApprovalService;
import com.mrthaw.inventory_backend.form.form_approval.approval.exception.AlreadyReviewedForApprovalException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/approvals")
@CrossOrigin(origins = "${front-end.server-address}")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;


    @GetMapping
    public ApiResponse<ApprovalResponseDto> getSelectedApprovers(@RequestParam("formId") Long referenceFormId,
                                                                 @RequestParam("formType") Integer formType) {
        return ApiResponse.success(approvalService.findSelectedApproval(referenceFormId, formType));
    }


    @PostMapping("/review-form-approval")
    public ApiResponse<Void> reviewFormApproval(@RequestBody ApprovalRequestDto approvalRequestDto) throws AlreadyReviewedForApprovalException {
        approvalService.reviewFormApproval(approvalRequestDto);
        return ApiResponse.success();
    }

    @PostMapping("/search")
    public ApiResponse<PageResult<ApprovalResponseDto>> searchApprovals(@RequestBody ApprovalSearchRequestDto searchDto) {
        return ApiResponse.success(approvalService.searchApprovals(searchDto));
    }
}
