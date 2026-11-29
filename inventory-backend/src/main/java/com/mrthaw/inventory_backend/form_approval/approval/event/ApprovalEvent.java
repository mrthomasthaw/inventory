package com.mrthaw.inventory_backend.form_approval.approval.event;

import java.util.Map;

public record ApprovalEvent(
        String formNo,
        Map<Long, Integer> approversAndLevels,
        int formType
) {
}
