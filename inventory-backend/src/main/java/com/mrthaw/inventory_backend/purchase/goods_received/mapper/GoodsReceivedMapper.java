package com.mrthaw.inventory_backend.purchase.goods_received.mapper;

import com.mrthaw.inventory_backend.common.util.constant.FormStatus;
import com.mrthaw.inventory_backend.purchase.goods_received.dto.GoodsReceivedDetailResponseDto;
import com.mrthaw.inventory_backend.purchase.goods_received.dto.GoodsReceivedItemRequestDto;
import com.mrthaw.inventory_backend.purchase.goods_received.dto.GoodsReceivedResponseDto;
import com.mrthaw.inventory_backend.purchase.goods_received.entity.GoodsReceived;
import com.mrthaw.inventory_backend.purchase.goods_received.entity.GoodsReceivedItem;
import com.mrthaw.inventory_backend.purchase.goods_received.event.GoodsReceivedEventItem;
import com.mrthaw.inventory_backend.purchase.goods_received.event.GoodsReceivedSubmittedEvent;
import com.mrthaw.inventory_backend.inventory.stock_balance.enum_constant.StockTransactionType;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;

import java.util.Map;

public class GoodsReceivedMapper {

    public static GoodsReceivedItem toGoodsReceivedItem(GoodsReceivedItemRequestDto itemDto) {
        return GoodsReceivedItem.builder()
                .item(new Item(itemDto.getItemId()))
                .batch(itemDto.getBatchId() != null ? new Batch(itemDto.getBatchId()) : null)
                .remark(itemDto.getRemark())
                .qty(itemDto.getQty())
                .build();
    }

    public static GoodsReceivedResponseDto toDto(GoodsReceived entity) {
        return GoodsReceivedResponseDto.builder()
                .id(entity.getId())
                .goodsReceivedNo(entity.getGoodsReceivedNo())
                .goodsReceivedDate(entity.getGoodsReceivedDate())
                .referenceFormNo(entity.getReferenceFormNo())
                .businessLocation(entity.getBusinessLocation() != null ?
                        entity.getBusinessLocation().getName() : "")
                .remark(entity.getRemark())
                .formStatus(FormStatus.getByCode(entity.getFormStatus())
                        .orElse(null))
                .build();
    }

    public static GoodsReceivedDetailResponseDto toDetailDto(GoodsReceived entity) {
        return GoodsReceivedDetailResponseDto.builder()
                .id(entity.getId())
                .goodsReceivedDate(entity.getGoodsReceivedDate())
                .goodsReceivedNo(entity.getGoodsReceivedNo())
                .referenceFormNo(entity.getReferenceFormNo())
                .formStatus(FormStatus.getByCode(entity.getFormStatus())
                        .orElse(null))
                .editable(entity.getFormStatus().equals(FormStatus.DRAFT.getCode()))
                .itemList(entity.getItems()
                        .stream()
                        .map(GoodsReceivedMapper::toItemDto)
                        .toList())
                .businessLocation(entity.getBusinessLocation() != null ?
                        entity.getBusinessLocation().getName() : "")
                .businessLocationId(entity.getBusinessLocation() != null ?
                        entity.getBusinessLocation().getId() : null)
                .remark(entity.getRemark())
                .build();
    }

    public static GoodsReceivedItemRequestDto toItemDto(GoodsReceivedItem item) {
        return GoodsReceivedItemRequestDto.builder()
                .id(item.getId())
                .itemId(item.getItem().getId())
                .batchId(item.getBatch() != null ? item.getBatch().getId() : null)
                .qty(item.getQty())
                .remark(item.getRemark())
                .build();
    }

    public static GoodsReceivedSubmittedEvent toGoodsReceivedSubmittedEvent(GoodsReceived goodsReceived, Map<Long, Integer> approversAndLevels, boolean formSubmitted) {
        return GoodsReceivedSubmittedEvent.builder()
                        .goodsReceivedId( goodsReceived.getId())
                        .referenceFormNo(goodsReceived.getReferenceFormNo())
                        .goodsReceivedNo(goodsReceived.getGoodsReceivedNo())
                        .goodsReceivedDate(goodsReceived.getGoodsReceivedDate())
                        .itemList( goodsReceived.getItems().stream()
                            .map(GoodsReceivedEventItem::toEventItem)
                            .toList())
                        .grnFormStatus(goodsReceived.getFormStatus())
                        .businessLocationId(goodsReceived.getBusinessLocation().getId())
                        .transactionType(StockTransactionType.TRANSACTION_IN.getCode())
                        .createdTime(goodsReceived.getCreatedTime())
                        .approversAndLevels(approversAndLevels)
                        .formSubmitted(formSubmitted)
                        .build();

    }
}
