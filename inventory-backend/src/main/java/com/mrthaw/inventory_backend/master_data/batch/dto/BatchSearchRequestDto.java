package com.mrthaw.inventory_backend.master_data.batch.dto;

import com.mrthaw.inventory_backend.common.web.request.CommonPageSearchRequestDto;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class BatchSearchRequestDto extends CommonPageSearchRequestDto {

    private String batchNo;

    private Long itemId;

    private LocalDate fromExpiryDate;

    private LocalDate toExpiryDate;
}
