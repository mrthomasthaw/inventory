package com.mrthaw.inventory_backend.form_approval.approval.event;

import java.util.Map;

public record ApprovalEvent(
        Long formId,
        Map<Long, Integer> approversAndLevels,
        Map<String, Object> referenceEntityFields,
        int formType
) {
}
