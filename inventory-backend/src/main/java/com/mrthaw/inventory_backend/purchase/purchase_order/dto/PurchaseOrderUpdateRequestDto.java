package com.mrthaw.inventory_backend.purchase.purchase_order.dto;

import com.mrthaw.inventory_backend.common.util.constant.CommonConstant;
import com.mrthaw.inventory_backend.form.form_approval.approval.api.FormApprovalBasedRequestDto;
import com.mrthaw.inventory_backend.common.validator.UniqueItemList;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
public class PurchaseOrderUpdateRequestDto extends FormApprovalBasedRequestDto {

    @NotNull(message = "Id is required")
    private Long id;

    private LocalDate purchaseDate;

    private Long supplierId;

    @Pattern(regexp = CommonConstant.DISCOUNT_RATE_REGEX,
            message = "Invalid discount value")
    private String discountRate;

    private String remark;

    @Valid
    @UniqueItemList(message = "Duplicate item list")
    private List<PurchaseOrderItemRequestDto> itemList = new ArrayList<>();
}
