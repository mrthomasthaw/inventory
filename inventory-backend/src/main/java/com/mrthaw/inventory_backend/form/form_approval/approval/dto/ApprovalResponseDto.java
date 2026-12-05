package com.mrthaw.inventory_backend.form.form_approval.approval.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class ApprovalResponseDto {

    private Long id;

    private String formNo;

    private Long formId;

    private Integer formType;

    private Map<String, Object> referenceEntityAttributes;

    @Builder.Default
    private List<ApprovalReviewResponseDto> approvalReviewList = new ArrayList<>();
}
