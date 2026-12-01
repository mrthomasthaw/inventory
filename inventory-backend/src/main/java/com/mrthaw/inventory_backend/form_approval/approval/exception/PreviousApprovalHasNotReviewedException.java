package com.mrthaw.inventory_backend.form_approval.approval.exception;

public class PreviousApprovalHasNotReviewedException extends  RuntimeException {

    public PreviousApprovalHasNotReviewedException(String message) {
        super(message);
    }
}
