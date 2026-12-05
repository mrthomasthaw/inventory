package com.mrthaw.inventory_backend.sale_order.dto;

import com.mrthaw.inventory_backend.form.form_approval.approval.api.FormApprovalBasedRequestDto;
import com.mrthaw.inventory_backend.common.validator.UniqueItemList;
import jakarta.validation.Valid;
import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
public class SaleOrderUpdateRequestDto extends FormApprovalBasedRequestDto {

    private Long id;

    private Long customerId;

    private LocalDate saleOrderDate;

    private String remark;

    private Long businessLocationId;

    @Valid
    @UniqueItemList(message = "Duplicate item list")
    private List<SaleOrderRequestItemDto> itemList = new ArrayList<>();
}
