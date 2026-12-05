package com.mrthaw.inventory_backend.form.form_approval.approval_setting.service;

import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.form.form_approval.approval_setting.dto.ApprovalSettingResponseDto;
import com.mrthaw.inventory_backend.form.form_approval.approval_setting.entity.ApprovalSetting;
import com.mrthaw.inventory_backend.form.form_approval.approval_setting.mapper.ApprovalSettingMapper;
import com.mrthaw.inventory_backend.form.form_approval.approval_setting.repo.ApprovalSettingRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class ApprovalSettingServiceImpl implements ApprovalSettingService {

    private final ApprovalSettingRepo approvalSettingRepo;

    public ApprovalSettingResponseDto getApprovalSettingByFormType(Integer formType) {
        return approvalSettingRepo.findByFormType(formType)
                .map(ApprovalSettingMapper::toDto)
                .orElseThrow(() -> new DataNotFoundException("No data found"));
    }

    @Override
    public boolean isApprovalRequired(Integer formType) {
        return approvalSettingRepo.findByFormType(formType)
                .map(ApprovalSetting::isApprovalRequired)
                .orElseThrow(() -> new DataNotFoundException("No data found"));
    }
}
