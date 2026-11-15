package com.mrthaw.inventory_backend.goods_issued.dto;

import com.mrthaw.inventory_backend.common.enum_constant.FormStatus;
import com.mrthaw.inventory_backend.goods_issued.entity.GoodsIssued;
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

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;

    private List<GoodsIssuedItemRequestDto> itemList;

    private String referenceFormNo;

    private FormStatus formStatus;

    public static GoodsIssuedDetailResponseDto toDto(GoodsIssued goodsIssued){
        return GoodsIssuedDetailResponseDto.builder()
                .id(goodsIssued.getId())
                .goodsIssuedDate(goodsIssued.getGoodsIssuedDate())
                .goodsIssuedNo(goodsIssued.getGoodsIssuedNo())
                .createdTime(goodsIssued.getCreatedTime())
                .updatedTime(goodsIssued.getUpdatedTime())
                .referenceFormNo(goodsIssued.getReferenceFormNo())
                .formStatus(FormStatus.getByCode(goodsIssued.getFormStatus())
                        .orElse(null))
                .itemList(goodsIssued.getAllItems()
                        .stream()
                        .map(GoodsIssuedItemRequestDto::toDto)
                        .toList())
                .build();
    }
}
