package com.mrthaw.inventory_backend.form.form_approval.approval.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Map;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class ApprovalEvent {

    private Long formId;

    private String formNo;

    private Map<Long, Integer> approversAndLevels;

    private Map<String, Object> referenceEntityFields;

    private int formType;

    private boolean formSubmitted;
}
