package com.mrthaw.inventory_backend.form_approval.approval;


import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.form_approval.approval.entity.Approval;
import com.mrthaw.inventory_backend.form_approval.approval.enum_costant.ApprovalStatus;
import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalEvent;
import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalReviewedEvent;
import com.mrthaw.inventory_backend.form_approval.approval.exception.AlreadyReviewedForApprovalException;
import com.mrthaw.inventory_backend.master_data.user_account.entity.UserAccount;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@Transactional
@RequiredArgsConstructor
public class ApprovalServiceImpl implements ApprovalService {

    private final ApprovalRepo approvalRepo;

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void createApproval(ApprovalEvent approvalEvent) {
        Map<Long, Integer> approversAndLevels = approvalEvent.approversAndLevels();

        approvalRepo.deleteAllByReferenceFormNo(approvalEvent.formNo());

        List<Approval> approvalList = approversAndLevels
                .entrySet()
                .stream().map((entry) -> Approval
                        .builder()
                        .approvalUser(new UserAccount(entry.getKey()))
                        .approverLevel(entry.getValue())
                        .referenceFormNo(approvalEvent.formNo())
                        .build())
                .toList();

        approvalRepo.saveAll(approvalList);
    }

    @Override
    public void reviewFormApproval(ApprovalRequestDto approvalRequestDto) throws AlreadyReviewedForApprovalException {
        Approval approval = approvalRepo.findByReferenceFormNo(approvalRequestDto.getFormNo())
                .orElseThrow(() -> new DataNotFoundException("Approval not found"));

        if(approval.getReviewedTime() != null)
            throw new AlreadyReviewedForApprovalException("Form already reviewed");

        approval.setApproverStatus(approvalRequestDto.getApprovalStatus());
        approval.setReviewedTime(LocalDateTime.now());
        approval.setRemark(approvalRequestDto.getRemark());

        if(approvalRequestDto.getApprovalStatus().equals(ApprovalStatus.APPROVED.getCode())) {
            applicationEventPublisher.publishEvent(
                    new ApprovalReviewedEvent(
                            approvalRequestDto.getFormNo(),
                            approvalRequestDto.getApprovalStatus(),
                            approvalRequestDto.getRemark(),
                            approval.getReviewedTime()
                    )
            );
        }
    }
}
