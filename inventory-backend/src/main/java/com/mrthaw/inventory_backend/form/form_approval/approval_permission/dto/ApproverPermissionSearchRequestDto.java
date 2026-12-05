package com.mrthaw.inventory_backend.form.form_approval.approval_permission.dto;

import lombok.Getter;

import java.util.List;

@Getter
public class ApproverPermissionSearchRequestDto {

    private List<Long> approverLevels;

    private Integer formType;

}
