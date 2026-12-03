package com.mrthaw.inventory_backend.common.dto;

import lombok.Getter;

import java.util.Map;

@Getter
public class FormApprovalBasedRequestDto {

    private boolean formSubmit;

    private Map<Long, Integer> approvalUserIdAndLevel;

}
