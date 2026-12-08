package com.mrthaw.inventory_backend.sale.sale_order.dto;

import com.mrthaw.inventory_backend.common.util.constant.CommonConstant;
import com.mrthaw.inventory_backend.form.form_approval.approval.api.FormApprovalBasedRequestDto;
import com.mrthaw.inventory_backend.common.validator.UniqueItemList;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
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

    @Pattern(regexp = CommonConstant.DISCOUNT_RATE_REGEX,
            message = "Invalid discount rate")
    private String discountRate;

    @Valid
    @UniqueItemList(message = "Duplicate item list")
    private List<SaleOrderRequestItemDto> itemList = new ArrayList<>();
}
