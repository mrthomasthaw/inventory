package com.mrthaw.inventory_backend.form_approval.approval_setting;

import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.form_approval.approval.ApprovalMapper;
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
                .map(ApprovalMapper::toDto)
                .orElseThrow(() -> new DataNotFoundException("No data found"));
    }
}
