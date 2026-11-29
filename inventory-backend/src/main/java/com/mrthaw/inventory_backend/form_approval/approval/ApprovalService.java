package com.mrthaw.inventory_backend.form_approval.approval;

import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalEvent;
import com.mrthaw.inventory_backend.form_approval.approval.exception.AlreadyReviewedForApprovalException;

public interface ApprovalService {

    void createApproval(ApprovalEvent approvalEvent);

    void reviewFormApproval(ApprovalRequestDto approvalRequestDto) throws AlreadyReviewedForApprovalException;
}
