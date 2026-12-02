package com.mrthaw.inventory_backend.form_approval.approval.dto;

import com.mrthaw.inventory_backend.common.util.CommonPageSearchRequestDto;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class ApprovalSearchRequestDto extends CommonPageSearchRequestDto {

    private String formNo;

    private LocalDate fromCreatedTime;

    private LocalDate toCreatedTime;

    private Long approverId;

    private Integer formType;

    private boolean formSubmitted;
}
