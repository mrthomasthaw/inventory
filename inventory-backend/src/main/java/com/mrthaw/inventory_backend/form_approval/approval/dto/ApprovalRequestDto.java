package com.mrthaw.inventory_backend.form_approval.approval.dto;

import lombok.Getter;

@Getter
public class ApprovalRequestDto {

    private Long formId;

    private Integer formType;

    private String formNo;

    private Integer approvalStatus;

    private Integer approverLevel;

    private Long approverId;

    private String remark;
}
