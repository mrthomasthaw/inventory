package com.mrthaw.inventory_backend.form.form_approval.approval_setting.repo;


import com.mrthaw.inventory_backend.form.form_approval.approval_setting.entity.ApprovalSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApprovalSettingRepo extends JpaRepository<ApprovalSetting, Long>
{
   Optional<ApprovalSetting> findByFormType(Integer formType);
}
