package com.mrthaw.inventory_backend.form.form_approval.approval_setting.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApprovalSettingResponseDto {

    private Long id;

    private Integer formType;

    private boolean approvalRequired;

    private Integer numOfRequiredApprovers;
}
