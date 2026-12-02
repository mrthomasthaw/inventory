package com.mrthaw.inventory_backend.form_approval.approval.service;


import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.common.exception.InvalidFormStatusException;
import com.mrthaw.inventory_backend.common.util.PageResult;
import com.mrthaw.inventory_backend.form_approval.approval.dto.ApprovalRequestDto;
import com.mrthaw.inventory_backend.form_approval.approval.dto.ApprovalResponseDto;
import com.mrthaw.inventory_backend.form_approval.approval.dto.ApprovalSearchRequestDto;
import com.mrthaw.inventory_backend.form_approval.approval.entity.Approval;
import com.mrthaw.inventory_backend.form_approval.approval.entity.ApprovalReview;
import com.mrthaw.inventory_backend.form_approval.approval.enum_constant.ApprovalStatus;
import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalEvent;
import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalReviewCompletionEvent;
import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalReviewedEvent;
import com.mrthaw.inventory_backend.form_approval.approval.exception.AlreadyReviewedForApprovalException;
import com.mrthaw.inventory_backend.form_approval.approval.exception.ApprovalAlreadyRejectedException;
import com.mrthaw.inventory_backend.form_approval.approval.exception.PreviousApprovalHasNotReviewedException;
import com.mrthaw.inventory_backend.form_approval.approval.jpa_specification.ApprovalSpecification;
import com.mrthaw.inventory_backend.form_approval.approval.mapper.ApprovalMapper;
import com.mrthaw.inventory_backend.form_approval.approval.repo.ApprovalRepo;
import com.mrthaw.inventory_backend.form_approval.approval_permission.api.ApprovalPermissionApi;
import com.mrthaw.inventory_backend.form_approval.approval_permission.exception.ApprovalPermissionDeniedException;
import com.mrthaw.inventory_backend.master_data.user_account.entity.UserAccount;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

    private final ApprovalPermissionApi approvalPermissionApi;

    @Override
    public void handleApprovalCreation(ApprovalEvent approvalEvent) {

        Approval approval = approvalRepo.findByReferenceFormIdAndFormType(approvalEvent.getFormId(), approvalEvent.getFormType())
                        .orElse(buildApproval(approvalEvent));

        approvalRepo.save(approval);

        approval.setFormSubmitted(approvalEvent.isFormSubmitted());
        approval.setReferenceFormNo(approvalEvent.getFormNo());
        approval.setReferenceEntity(approvalEvent.getReferenceEntityFields());

        if(! approval.getApprovalReviews().isEmpty()) {
            approval.removeAllApprovalReviews();
        }

        Map<Long, Integer> approversAndLevels = approvalEvent.getApproversAndLevels();

        List<ApprovalReview> approvalReviewList = approversAndLevels
                .entrySet()
                .stream().map((entry) -> ApprovalReview
                        .builder()
                        .approvalUser(new UserAccount(entry.getKey()))
                        .approverLevel(entry.getValue())
                        .build())
                .toList();

        approval.addAllApprovalReviews(approvalReviewList);
    }


    private Approval buildApproval(ApprovalEvent approvalEvent) {

        return Approval.builder()
                .referenceFormId(approvalEvent.getFormId())
                .formType(approvalEvent.getFormType())
                .build();
    }


    @Override
    public void reviewFormApproval(ApprovalRequestDto approvalRequestDto) throws AlreadyReviewedForApprovalException, ApprovalPermissionDeniedException {
        Approval approval = approvalRepo.findByReferenceFormIdAndFormType(approvalRequestDto.getFormId(), approvalRequestDto.getFormType())
                .orElseThrow(() -> new DataNotFoundException("Approval not found for this form no"));

        if(! approval.isFormSubmitted())
            throw new InvalidFormStatusException("Current form is not in valid state");

        List<ApprovalReview> approvalReviewList = approval.getApprovalReviews();

        if(approvalReviewList.isEmpty())
            throw new DataNotFoundException("Approvals not found");

        ApprovalReview approvalReview = getApprovalReviewByApproverIdAndLevel(approvalRequestDto, approvalReviewList);

        if(approvalReview.getReviewedTime() != null)
            throw new AlreadyReviewedForApprovalException("Form already reviewed");

        //user id and level
        boolean hasPreviousApprovalsReviewed = approvalReviewList.stream()
                .filter(a -> a.getApproverLevel() < approvalRequestDto.getApproverLevel())
                .allMatch(a -> a.getReviewedTime() != null);

        if(! hasPreviousApprovalsReviewed)
            throw new PreviousApprovalHasNotReviewedException("Previous approvals have not reviewed");

        boolean hasRejectedReview = approvalReviewList.stream()
                        .anyMatch(a -> (a.getApproverStatus() != null && a.getApproverStatus().equals(ApprovalStatus.REJECTED.getCode())));

        if(hasRejectedReview)
            throw new ApprovalAlreadyRejectedException("This form no already rejected");

        approvalReview.setApproverStatus(approvalRequestDto.getApprovalStatus());
        approvalReview.setReviewedTime(LocalDateTime.now());
        approvalReview.setRemark(approvalRequestDto.getRemark());


        if(approvalRequestDto.getApprovalStatus().equals(ApprovalStatus.REJECTED.getCode())) {
            applicationEventPublisher.publishEvent(new ApprovalReviewCompletionEvent(
                    approvalRequestDto.getFormId(),
                    approvalRequestDto.getFormType(),
                    approvalRequestDto.getApprovalStatus(),
                    approvalReview.getReviewedTime()
            ));
        }
        else {
            boolean hasNextApproval = approval.hasNextApproval(approvalRequestDto.getApproverId(),  approvalRequestDto.getApproverLevel());

            if(! hasNextApproval) {
                applicationEventPublisher.publishEvent(new ApprovalReviewCompletionEvent(
                        approvalRequestDto.getFormId(),
                        approvalRequestDto.getFormType(),
                        approvalRequestDto.getApprovalStatus(),
                        approvalReview.getReviewedTime()
                ));
            }
        }
    }

    private ApprovalReview getApprovalReviewByApproverIdAndLevel(ApprovalRequestDto approvalRequestDto, List<ApprovalReview> approvalReviewList) {
        return approvalReviewList.stream()
                .filter(a -> a.getApprovalUser().getId().equals(approvalRequestDto.getApproverId())
                        && a.getApproverLevel().equals(approvalRequestDto.getApproverLevel()))
                .findFirst()
                .orElseThrow(() -> new ApprovalPermissionDeniedException("Approval denied"));
    }


    @Override
    public ApprovalResponseDto findSelectedApproval(Long referenceFormId, Integer formType) {
        return approvalRepo.findBySelectedApproval(referenceFormId, formType)
                .map(ApprovalMapper::toDto)
                .orElse(null);
    }

    @Override
    public PageResult<ApprovalResponseDto> searchApprovals(ApprovalSearchRequestDto searchDto) {

        Page<Approval> page = approvalRepo.findAll(ApprovalSpecification.createSpecification(searchDto), PageResult.createPageable(searchDto, Sort.by("id").descending()));

        return PageResult.toPageResult(page, ApprovalMapper::toDto);
    }
}
