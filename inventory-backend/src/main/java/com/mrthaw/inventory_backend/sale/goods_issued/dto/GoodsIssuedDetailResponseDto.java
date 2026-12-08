package com.mrthaw.inventory_backend.sale.goods_issued.dto;

import com.mrthaw.inventory_backend.common.util.constant.FormStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class GoodsIssuedDetailResponseDto {

    private Long id;

    private LocalDate goodsIssuedDate;

    private String goodsIssuedNo;

    private Long businessLocationId;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;

    private List<GoodsIssuedItemRequestDto> itemList;

    private String referenceFormNo;

    private FormStatus formStatus;

    private boolean editable;

}
