package com.mrthaw.inventory_backend.sale.goods_issued.mapper;

import com.mrthaw.inventory_backend.common.util.constant.FormStatus;
import com.mrthaw.inventory_backend.sale.goods_issued.dto.GoodsIssuedDetailResponseDto;
import com.mrthaw.inventory_backend.sale.goods_issued.dto.GoodsIssuedItemRequestDto;
import com.mrthaw.inventory_backend.sale.goods_issued.dto.GoodsIssuedResponseDto;
import com.mrthaw.inventory_backend.sale.goods_issued.entity.GoodsIssued;
import com.mrthaw.inventory_backend.sale.goods_issued.entity.GoodsIssuedItem;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;

public class GoodsIssuedMapper {

    public static GoodsIssuedItem toItem(GoodsIssuedItemRequestDto item) {
        return GoodsIssuedItem.builder()
                .item(new Item(item.getItemId()))
                .batch(item.getBatchId() != null ? new Batch(item.getBatchId()) : null)
                .qty(item.getQty())
                .price(item.getPrice())
                .totalAmount(item.getQty().multiply(item.getPrice()))
                .build();
    }

    public static GoodsIssuedItemRequestDto toItemDto(GoodsIssuedItem goodsIssuedItem) {
        return GoodsIssuedItemRequestDto
                .builder()
                .id(goodsIssuedItem.getId())
                .itemCode(goodsIssuedItem.getItem().getItemCode())
                .itemName(goodsIssuedItem.getItem().getItemName())
                .itemId(goodsIssuedItem.getItem().getId())
                .batchId(goodsIssuedItem.getBatch() != null ? goodsIssuedItem.getBatch().getId() : null)
                .qty(goodsIssuedItem.getQty())
                .price(goodsIssuedItem.getPrice())
                .totalAmount(goodsIssuedItem.getTotalAmount())
                .build();
    }

    public static GoodsIssuedDetailResponseDto toDetailDto(GoodsIssued goodsIssued){
        return GoodsIssuedDetailResponseDto.builder()
                .id(goodsIssued.getId())
                .goodsIssuedDate(goodsIssued.getGoodsIssuedDate())
                .goodsIssuedNo(goodsIssued.getGoodsIssuedNo())
                .businessLocationId(goodsIssued.getBusinessLocation().getId())
                .createdTime(goodsIssued.getCreatedTime())
                .updatedTime(goodsIssued.getUpdatedTime())
                .referenceFormNo(goodsIssued.getReferenceFormNo())
                .formStatus(FormStatus.getByCode(goodsIssued.getFormStatus())
                        .orElse(null))
                .itemList(goodsIssued.getAllItems()
                        .stream()
                        .map(GoodsIssuedMapper::toItemDto)
                        .toList())
                .editable(goodsIssued.getFormStatus().equals(FormStatus.DRAFT.getCode()))
                .build();
    }

    public static GoodsIssuedResponseDto toDto(GoodsIssued goodsIssued) {
        return GoodsIssuedResponseDto.builder()
                .id(goodsIssued.getId())
                .goodsIssuedNo(goodsIssued.getGoodsIssuedNo())
                .goodsIssuedDate(goodsIssued.getGoodsIssuedDate())
                .referenceFormNo(goodsIssued.getReferenceFormNo())
                .createdTime(goodsIssued.getCreatedTime())
                .updatedTime(goodsIssued.getUpdatedTime())
                .formStatus(FormStatus.getByCode(goodsIssued.getFormStatus())
                        .orElse(null))
                .build();
    }
}
