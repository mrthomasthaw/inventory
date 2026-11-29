package com.mrthaw.inventory_backend.form_approval.approval;

import lombok.Getter;

@Getter
public class ApprovalRequestDto {

    private String formNo;

    private Integer approvalStatus;

    private Integer approverLevel;

    private String remark;
}
