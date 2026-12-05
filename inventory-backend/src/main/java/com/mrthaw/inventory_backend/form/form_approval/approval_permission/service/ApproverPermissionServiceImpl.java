package com.mrthaw.inventory_backend.form.form_approval.approval_permission.service;

import com.mrthaw.inventory_backend.form.form_approval.approval_permission.mapper.ApproverPermissionMapper;
import com.mrthaw.inventory_backend.form.form_approval.approval_permission.repo.ApproverPermissionRepo;
import com.mrthaw.inventory_backend.form.form_approval.approval_permission.dto.ApproverPermissionResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class ApproverPermissionServiceImpl implements ApproverPermissionService {

    private final ApproverPermissionRepo approverPermissionRepo;

    @Override
    public List<ApproverPermissionResponseDto> findAllByFormType(Integer formType) {
        return approverPermissionRepo.findAllByFormType(formType)
                .stream()
                .map(ApproverPermissionMapper::toDto)
                .toList();
    }
}
