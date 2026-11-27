package com.mrthaw.inventory_backend.goods_received.dto;


import com.mrthaw.inventory_backend.common.dto.CommonItemListRequestDto;
import com.mrthaw.inventory_backend.goods_received.entity.GoodsReceivedItem;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@ToString
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class GoodsReceivedItemRequestDto extends CommonItemListRequestDto {

    private Long id;

    private Long batchId;

    private String remark;
}