package com.mrthaw.inventory_backend.form_approval.approval;

import com.mrthaw.inventory_backend.common.response.ApiResponse;
import com.mrthaw.inventory_backend.form_approval.approval.exception.AlreadyReviewedForApprovalException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/approvals")
@CrossOrigin(origins = "${front-end.server-address}")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;

    @PatchMapping
    public ApiResponse<Void> reviewFormApproval(@RequestBody ApprovalRequestDto approvalRequestDto) throws AlreadyReviewedForApprovalException {
        approvalService.reviewFormApproval(approvalRequestDto);
        return ApiResponse.success();
    }
}
