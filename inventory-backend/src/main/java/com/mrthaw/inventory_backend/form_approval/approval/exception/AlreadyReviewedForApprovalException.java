package com.mrthaw.inventory_backend.form_approval.approval.exception;

public class AlreadyReviewedForApprovalException extends RuntimeException {

    public AlreadyReviewedForApprovalException(String message) {
        super(message);
    }
}
