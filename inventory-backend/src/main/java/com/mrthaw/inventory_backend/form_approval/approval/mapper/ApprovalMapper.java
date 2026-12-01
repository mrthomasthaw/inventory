package com.mrthaw.inventory_backend.form_approval.approval.mapper;

import com.mrthaw.inventory_backend.form_approval.approval.dto.ApprovalResponseDto;
import com.mrthaw.inventory_backend.form_approval.approval.dto.ApprovalReviewResponseDto;
import com.mrthaw.inventory_backend.form_approval.approval.entity.Approval;
import com.mrthaw.inventory_backend.form_approval.approval.entity.ApprovalReview;
import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalEvent;
import com.mrthaw.inventory_backend.purchase_order.event.PurchaseOrderSaveEvent;

public class ApprovalMapper {

    public static ApprovalResponseDto toDto(Approval entity) {
        if(entity == null)
            return null;

        return ApprovalResponseDto.builder()
                .id(entity.getId())
                .formId(entity.getReferenceFormId())
                .formType(entity.getFormType())
                .approvalReviewList(entity.getApprovalReviews()
                        .stream()
                        .map(ApprovalMapper::toReviewDto)
                        .toList())
                .referenceEntityAttributes(entity.getReferenceEntity())
                .build();
    }

    public static ApprovalEvent toApprovalEvent(PurchaseOrderSaveEvent event) {
        return new ApprovalEvent(
                event.formId(),
                event.approversAndLevels(),
                event.entityAttributes(),
                event.formType()
        );
    }

    public static ApprovalReviewResponseDto toReviewDto(ApprovalReview entity) {
        if(entity == null)
            return null;

        return ApprovalReviewResponseDto.builder()
                .id(entity.getId())
                .approverId(entity.getApprovalUser() != null ?  entity.getApprovalUser().getId() : null)
                .level(entity.getApproverLevel())
                .approvalStatus(entity.getApproverStatus())
                .reviewedTime(entity.getReviewedTime())
                .build();
    }
}
