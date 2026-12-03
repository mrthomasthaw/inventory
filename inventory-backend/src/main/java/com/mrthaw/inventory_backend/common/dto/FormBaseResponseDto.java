package com.mrthaw.inventory_backend.common.dto;

import lombok.Getter;

@Getter
public class FormBaseResponseDto {

    private boolean validFormStatusToProcess;

    private boolean editable;
}
