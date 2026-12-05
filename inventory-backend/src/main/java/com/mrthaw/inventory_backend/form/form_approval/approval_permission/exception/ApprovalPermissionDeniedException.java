package com.mrthaw.inventory_backend.form.form_approval.approval_permission.exception;

import com.mrthaw.inventory_backend.form.form_approval.approval.exception.ApprovalException;

public class ApprovalPermissionDeniedException extends ApprovalException {

    public ApprovalPermissionDeniedException(String message) {
        super(message);
    }
}
