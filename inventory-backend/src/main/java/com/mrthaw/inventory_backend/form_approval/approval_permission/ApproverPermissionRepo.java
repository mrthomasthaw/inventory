package com.mrthaw.inventory_backend.form_approval.approval_permission;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApproverPermissionRepo extends JpaRepository<ApproverPermission, Long> {

    List<ApproverPermission> findAllByFormType(Integer formType);
}
