package com.mrthaw.inventory_backend.inventory.stock_history.dto;


import com.mrthaw.inventory_backend.common.web.request.CommonPageSearchRequestDto;
import lombok.Getter;

@Getter
public class StockHistorySearchRequestDto extends CommonPageSearchRequestDto {

    private Integer transactionType;

    private String formNo;

    private String itemCode;

    private Long businessLocationId;
}
