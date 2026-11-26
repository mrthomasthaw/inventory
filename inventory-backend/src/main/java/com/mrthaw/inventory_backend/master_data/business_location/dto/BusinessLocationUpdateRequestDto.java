package com.mrthaw.inventory_backend.master_data.business_location.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class BusinessLocationUpdateRequestDto {

    @NotNull(message = "Id is required")
    private Long id;

    @NotBlank(message = "Code is required")
    private String code;

    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Location Type is required")
    private Integer locationType;

    @NotNull(message = "Status is required")
    private Integer status;
}
