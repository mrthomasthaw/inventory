package com.mrthaw.inventory_backend.common.service;

import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalReviewCompletionEvent;
import com.mrthaw.inventory_backend.purchase_order.event.PurchaseOrderFormApprovalEvent;

public interface FormApprovalService {

    void onFormApprovalDone(ApprovalReviewCompletionEvent event);
}
