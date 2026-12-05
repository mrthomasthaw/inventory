package com.mrthaw.inventory_backend.form.form_approval.approval.api;

import lombok.Getter;

import java.util.Map;

@Getter
public class FormApprovalBasedRequestDto {

    private boolean formSubmit;

    private Map<Long, Integer> approvalUserIdAndLevel;

}
