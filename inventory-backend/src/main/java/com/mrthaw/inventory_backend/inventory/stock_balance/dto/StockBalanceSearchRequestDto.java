package com.mrthaw.inventory_backend.inventory.stock_balance.dto;

import com.mrthaw.inventory_backend.common.web.request.CommonPageSearchRequestDto;
import lombok.Getter;

@Getter
public class StockBalanceSearchRequestDto extends CommonPageSearchRequestDto {

    private Long businessLocationId;

    private String itemCode;

    private String itemName;
}
