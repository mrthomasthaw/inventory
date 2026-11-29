package com.mrthaw.inventory_backend.form_approval.approval_setting;


import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApprovalSettingRepo extends JpaRepository<ApprovalSetting, Long>
{
   Optional<ApprovalSetting> findByFormType(Integer formType);
}
