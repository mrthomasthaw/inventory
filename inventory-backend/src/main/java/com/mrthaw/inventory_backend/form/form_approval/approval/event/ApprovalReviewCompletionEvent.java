package com.mrthaw.inventory_backend.form.form_approval.approval.event;

import java.time.LocalDateTime;

public record ApprovalReviewCompletionEvent(
        Long formId,
        Integer formType,
        Integer approvalStatus,
        LocalDateTime reviewedTime
) {
}
