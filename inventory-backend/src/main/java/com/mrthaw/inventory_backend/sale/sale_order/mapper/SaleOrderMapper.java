package com.mrthaw.inventory_backend.sale.sale_order.mapper;

import com.mrthaw.inventory_backend.common.util.CommonUtils;
import com.mrthaw.inventory_backend.common.util.constant.FormStatus;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;
import com.mrthaw.inventory_backend.master_data.unit.entity.Unit;
import com.mrthaw.inventory_backend.sale.sale_order.dto.SaleOrderDetailResponseDto;
import com.mrthaw.inventory_backend.sale.sale_order.dto.SaleOrderRequestItemDto;
import com.mrthaw.inventory_backend.sale.sale_order.dto.SaleOrderResponseDto;
import com.mrthaw.inventory_backend.sale.sale_order.entity.SaleOrder;
import com.mrthaw.inventory_backend.sale.sale_order.entity.SaleOrderItem;

import java.math.BigDecimal;

public class SaleOrderMapper {

    public static SaleOrderRequestItemDto toItemDto(SaleOrderItem item) {
        return SaleOrderRequestItemDto.builder()
                .id(item.getId())
                .itemId(item.getItem().getId())
                .qty(item.getQty())
                .remainingQty(item.getQty().subtract(item.getIssuedQty()))
                .price(item.getPrice())
                .totalAmount(item.getTotalAmount())
                .unitId(item.getUnit().getId())
                .batchId(item.getBatch() != null ? item.getBatch().getId() : null)
                .discountRate(item.getDiscountRate())
                .createdTime(item.getCreatedTime())
                .updatedTime(item.getUpdatedTime())
                .remark(item.getRemark())
                .build();
    }

    public static SaleOrderItem toItem(SaleOrderRequestItemDto itemDto) {

        BigDecimal itemSubTotal = itemDto.getQty().multiply(itemDto.getPrice());

        BigDecimal discountAmount = itemDto.getDiscountRate() == null ? BigDecimal.ZERO
                : CommonUtils.parseDiscount(itemSubTotal, itemDto.getDiscountRate());


        return SaleOrderItem.builder()
                .item(new Item(itemDto.getItemId()))
                .price(itemDto.getPrice())
                .qty(itemDto.getQty())
                .issuedQty(BigDecimal.ZERO)
                .unit(new Unit(itemDto.getUnitId()))
                .discountRate(itemDto.getDiscountRate())
                .discountAmount(discountAmount)
                .totalAmount(itemSubTotal.subtract(discountAmount))
                .remark(itemDto.getRemark())
                .batch(itemDto.getBatchId() != null ? new Batch(itemDto.getBatchId()) : null)
                .unit(new Unit(itemDto.getUnitId()))
                .build();

    }

//    public static SaleOrderItem toUpdateItemEntity(SaleOrderRequestItemDto itemDto) {
//
//        BigDecimal itemSubTotal = itemDto.getQty().multiply(itemDto.getPrice());
//
//        BigDecimal discountAmount = itemDto.getDiscountRate() == null ? BigDecimal.ZERO
//                : CommonUtils.parseDiscount(itemSubTotal, itemDto.getDiscountRate());
//
//
//        return SaleOrderItem.builder()
//                .id(itemDto.getId())
//                .item(new Item(itemDto.getItemId()))
//                .qty(itemDto.getQty())
//                .price(itemDto.getPrice())
//                .discountRate(itemDto.getDiscountRate())
//                .discount(discountAmount)
//                .totalAmount(discountAmount.subtract(itemSubTotal))
//                .remark(itemDto.getRemark())
//                .batch(itemDto.getBatchId() != null ? new Batch(itemDto.getBatchId()) : null)
//                .unit(new Unit(itemDto.getUnitId()))
//                .issuedQty(BigDecimal.ZERO)
//                .build();
//    }

    public static SaleOrderResponseDto toDto(SaleOrder entity) {
        return SaleOrderResponseDto.builder()
                .id(entity.getId())
                .saleOrderNo(entity.getSaleOrderNo())
                .saleOrderDate(entity.getSaleOrderDate())
                .customerId(entity.getCustomer() != null ? entity.getCustomer().getId() : null)
                .customerName(entity.getCustomer() != null ? entity.getCustomer().getName() : null)
                .formStatus(FormStatus.getByCode(entity.getFormStatus())
                        .orElse(null))
                .totalQty(entity.getTotalQty())
                .totalAmount(entity.getTotalAmount())
                .discountRate(entity.getDiscountRate())
                .createdTime(entity.getCreatedTime())
                .updatedTime(entity.getUpdatedTime())
                .validFormStatusToProcess(entity.isValidFormStatusToProcess())
                .businessLocationId(entity.getBusinessLocation().getId())
                .build();
    }

    public static SaleOrderDetailResponseDto toDetailDto(SaleOrder entity) {
        return SaleOrderDetailResponseDto.builder()
                .id(entity.getId())
                .saleOrderNo(entity.getSaleOrderNo())
                .saleOrderDate(entity.getSaleOrderDate())
                .customerId(entity.getCustomer() != null ? entity.getCustomer().getId() : null)
                .customerName(entity.getCustomer() != null ? entity.getCustomer().getName() : null)
                .itemList(entity.getAllItems()
                        .stream()
                        .map(SaleOrderMapper::toItemDto)
                        .toList())
                .formStatus(FormStatus.getByCode(entity.getFormStatus())
                        .orElse(null))
                .totalQty(entity.getTotalQty())
                .totalAmount(entity.getTotalAmount())
                .createdTime(entity.getCreatedTime())
                .updatedTime(entity.getUpdatedTime())
                .validFormStatusToProcess(entity.isValidFormStatusToProcess())
                .editable(entity.getFormStatus().equals(FormStatus.DRAFT.getCode()))
                .businessLocationId(entity.getBusinessLocation().getId())
                .discountRate(entity.getDiscountRate())
                .build();
    }
}
