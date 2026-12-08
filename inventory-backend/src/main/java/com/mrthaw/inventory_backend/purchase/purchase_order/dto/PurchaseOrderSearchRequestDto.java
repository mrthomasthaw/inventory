package com.mrthaw.inventory_backend.purchase.purchase_order.dto;

import com.mrthaw.inventory_backend.common.web.request.CommonPageSearchRequestDto;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
public class PurchaseOrderSearchRequestDto extends CommonPageSearchRequestDto {

    private String purchaseOrderNo;

    private LocalDate fromDate;

    private LocalDate toDate;

    private Long supplierId;

    private List<Integer> formStatus;
}
