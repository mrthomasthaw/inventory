package com.mrthaw.inventory_backend.purchase_order.dto;

import com.mrthaw.inventory_backend.common.dto.FormApprovalBasedRequestDto;
import com.mrthaw.inventory_backend.common.validator.UniqueItemList;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Getter
public class PurchaseOrderUpdateRequestDto extends FormApprovalBasedRequestDto {

    @NotNull(message = "Id is required")
    private Long id;

    private LocalDate purchaseDate;

    private Long supplierId;

    @Pattern(regexp = "^(?!0+(?:\\.0+)?%?$)[0-9]+(?:\\.[0-9]+)?%?$",
            message = "Invalid discount value")
    private String discountRate;

    private String remark;

    @Valid
    @UniqueItemList(message = "Duplicate item list")
    private List<PurchaseOrderItemRequestDto> itemList = new ArrayList<>();
}
