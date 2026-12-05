package com.mrthaw.inventory_backend.form.form_approval.approval.event;


import java.time.LocalDateTime;

public record ApprovalReviewedEvent(
        String formNo,
        Integer approvalStatus,
        String remark,
        LocalDateTime reviewedTime
) {
}
