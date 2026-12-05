package com.mrthaw.inventory_backend.form.form_approval.approval.service;

import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.form.form_approval.approval.dto.ApprovalRequestDto;
import com.mrthaw.inventory_backend.form.form_approval.approval.dto.ApprovalResponseDto;
import com.mrthaw.inventory_backend.form.form_approval.approval.dto.ApprovalSearchRequestDto;
import com.mrthaw.inventory_backend.form.form_approval.approval.event.ApprovalEvent;
import com.mrthaw.inventory_backend.form.form_approval.approval.exception.AlreadyReviewedForApprovalException;
import com.mrthaw.inventory_backend.form.form_approval.approval_permission.exception.ApprovalPermissionDeniedException;

public interface ApprovalService {

    void handleApprovalCreation(ApprovalEvent approvalEvent);

    void reviewFormApproval(ApprovalRequestDto approvalRequestDto) throws AlreadyReviewedForApprovalException, ApprovalPermissionDeniedException;

    ApprovalResponseDto findSelectedApproval(Long referenceFormId, Integer formType);

    PageResult<ApprovalResponseDto> searchApprovals(ApprovalSearchRequestDto searchDto);
}
