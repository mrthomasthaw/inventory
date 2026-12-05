package com.mrthaw.inventory_backend.form.form_approval.approval_permission.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class ApproverPermissionResponseDto {

    private Long id;

    private Long userId;

    private String userName;

    private Integer formType;

    private Integer level;
}
