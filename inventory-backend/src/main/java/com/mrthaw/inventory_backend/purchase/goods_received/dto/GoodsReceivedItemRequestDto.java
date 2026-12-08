package com.mrthaw.inventory_backend.purchase.goods_received.dto;


import com.mrthaw.inventory_backend.common.web.request.CommonItemListRequestDto;
import lombok.*;
import lombok.experimental.SuperBuilder;


@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class GoodsReceivedItemRequestDto extends CommonItemListRequestDto {

    private Long id;

    private Long batchId;

    private String remark;
}