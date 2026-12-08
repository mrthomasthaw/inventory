package com.mrthaw.inventory_backend.sale.goods_issued.dto;

import com.mrthaw.inventory_backend.common.web.request.CommonItemListRequestDto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class GoodsIssuedItemRequestDto extends CommonItemListRequestDto {

    private Long id;

    @NotNull(message = "price is required")
    @DecimalMin(value = "1", message = "Value must be at least 1")
    private BigDecimal price;

    private Long batchId;

    private BigDecimal totalAmount;

    private String itemName;

    private String itemCode;
}
