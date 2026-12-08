package com.mrthaw.inventory_backend.purchase.goods_received.dto;

import com.mrthaw.inventory_backend.common.util.constant.FormStatus;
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
public class GoodsReceivedDetailResponseDto {

    private Long id;

    private String goodsReceivedNo;

    private LocalDate goodsReceivedDate;

    private String referenceFormNo;

    private FormStatus formStatus;

    private Long businessLocationId;

    private String businessLocation;

    private boolean editable;

    private String remark;

    private List<GoodsReceivedItemRequestDto> itemList = new ArrayList<>();

}
