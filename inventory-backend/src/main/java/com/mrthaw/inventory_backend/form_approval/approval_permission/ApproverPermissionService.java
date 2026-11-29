package com.mrthaw.inventory_backend.form_approval.approval_permission;

import java.util.List;

public interface ApproverPermissionService {

    List<ApproverPermissionResponseDto> findAllByFormType(Integer formType);
}
