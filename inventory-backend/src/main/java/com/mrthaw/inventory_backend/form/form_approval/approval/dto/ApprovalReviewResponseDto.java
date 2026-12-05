package com.mrthaw.inventory_backend.form.form_approval.approval.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class ApprovalReviewResponseDto {

    private Long id;

    private Long approverId;

    private Integer level;

    private Integer approvalStatus;

    private String remark;

    private LocalDateTime reviewedTime;
}
