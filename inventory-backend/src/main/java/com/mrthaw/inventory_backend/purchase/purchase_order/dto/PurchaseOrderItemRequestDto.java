package com.mrthaw.inventory_backend.purchase.purchase_order.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mrthaw.inventory_backend.common.util.constant.CommonConstant;
import com.mrthaw.inventory_backend.common.web.request.CommonItemListRequestDto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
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


    @Pattern(regexp = CommonConstant.DISCOUNT_RATE_REGEX,
            message = "Invalid discount value")
    private String discountRate;

    private String remark;
}
