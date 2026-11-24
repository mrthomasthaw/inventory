package com.mrthaw.inventory_backend.purchase_order.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mrthaw.inventory_backend.common.dto.CommonItemListRequestDto;
import com.mrthaw.inventory_backend.purchase_order.entity.PurchaseOrderItem;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@JsonInclude(JsonInclude.Include.NON_NULL)
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class PurchaseOrderItemRequestDto extends CommonItemListRequestDto {

    private Long id;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "1")
    private BigDecimal price;

    private BigDecimal receivedQty;

    @NotNull(message = "Unit is required")
    private Long unitId;


    @Pattern(regexp = "^(?!0+(?:\\.0+)?%?$)[0-9]+(?:\\.[0-9]+)?%?$",
            message = "Invalid discount value")
    private String discountRate;

    private String remark;
}
