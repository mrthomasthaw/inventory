package com.mrthaw.inventory_backend.master_data.business_location.dto;

import com.mrthaw.inventory_backend.common.util.CommonPageSearchRequestDto;
import lombok.Getter;

@Getter
public class BusinessLocationSearchRequestDto extends CommonPageSearchRequestDto {

    private String code;

    private String name;

    private Integer status;

    private Integer locationType;
}
