package com.mrthaw.inventory_backend.sale.sale_order.dto;

import com.mrthaw.inventory_backend.common.util.constant.CommonConstant;
import com.mrthaw.inventory_backend.common.web.request.CommonItemListRequestDto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@SuperBuilder
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class SaleOrderRequestItemDto extends CommonItemListRequestDto {

    private Long id;

    @DecimalMin(value = "0.01")
    private BigDecimal price;

    @DecimalMin(value = "0.01")
    private BigDecimal totalAmount;

    private BigDecimal remainingQty;

    private Long unitId;

    private Long batchId;

    @Pattern(regexp = CommonConstant.DISCOUNT_RATE_REGEX,
        message = "Invalid discount rate")
    private String discountRate;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;

    private String remark;

}
