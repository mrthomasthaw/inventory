package com.mrthaw.inventory_backend.form.form_approval.approval_permission.mapper;

import com.mrthaw.inventory_backend.form.form_approval.approval_permission.dto.ApproverPermissionResponseDto;
import com.mrthaw.inventory_backend.form.form_approval.approval_permission.entity.ApproverPermission;

public class ApproverPermissionMapper {

    public static ApproverPermissionResponseDto toDto(ApproverPermission entity) {
        return ApproverPermissionResponseDto.builder()
                .id(entity.getId())
                .userId(entity.getApprover() != null ? entity.getApprover().getId() : null)
                .userName(entity.getApprover() != null ? entity.getApprover().getName() : null)
                .formType(entity.getFormType())
                .level(entity.getLevel())
                .build();
    }
}
