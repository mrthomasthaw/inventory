package com.mrthaw.inventory_backend.purchase_order.dto;

import com.mrthaw.inventory_backend.common.dto.FormApprovalBasedRequestDto;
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
import java.util.Map;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class PurchaseOrderCreateRequestDto extends FormApprovalBasedRequestDto {

    @NotNull(message = "Purchase date is required")
    private LocalDate purchaseDate;

    @NotNull(message = "Supplier is required")
    private Long supplierId;

    @Pattern(regexp = "^(?!0+(?:\\.0+)?%?$)[0-9]+(?:\\.[0-9]+)?%?$",
        message = "Invalid discount value")
    private String discountRate;

    private String remark;

    @Valid
    @NotEmpty(message = "Purchase order item is required")
    @UniqueItemList(message = "Duplicate item list")
    private List<PurchaseOrderItemRequestDto> itemList = new ArrayList<>();
}
