package com.mrthaw.inventory_backend.form.form_approval.approval_permission.service;

import com.mrthaw.inventory_backend.form.form_approval.approval_permission.dto.ApproverPermissionResponseDto;

import java.util.List;

public interface ApproverPermissionService {

    List<ApproverPermissionResponseDto> findAllByFormType(Integer formType);
}
