package com.mrthaw.inventory_backend.purchase.purchase_order.dto;

import com.mrthaw.inventory_backend.common.util.constant.CommonConstant;
import com.mrthaw.inventory_backend.form.form_approval.approval.api.FormApprovalBasedRequestDto;
import com.mrthaw.inventory_backend.common.validator.UniqueItemList;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class PurchaseOrderCreateRequestDto extends FormApprovalBasedRequestDto {

    @NotNull(message = "Purchase date is required")
    private LocalDate purchaseDate;

    @NotNull(message = "Supplier is required")
    private Long supplierId;

    @Pattern(regexp = CommonConstant.DISCOUNT_RATE_REGEX,
        message = "Invalid discount value")
    private String discountRate;

    private String remark;

    @Valid
    @NotEmpty(message = "Purchase order item is required")
    @UniqueItemList(message = "Duplicate item list")
    private List<PurchaseOrderItemRequestDto> itemList = new ArrayList<>();
}
