package com.mrthaw.inventory_backend.form.form_approval.approval.api;

import com.mrthaw.inventory_backend.form.form_approval.approval.event.ApprovalReviewCompletionEvent;

public interface FormApprovalBasedService {

    void onFormApprovalDone(ApprovalReviewCompletionEvent event);
}
