package com.mrthaw.inventory_backend.purchase.purchase_order.mapper;

import com.mrthaw.inventory_backend.common.util.constant.FormStatus;
import com.mrthaw.inventory_backend.common.util.CommonUtils;
import com.mrthaw.inventory_backend.form.form_approval.approval.event.ApprovalReviewCompletionEvent;
import com.mrthaw.inventory_backend.form.form_approval.approval.event.ApprovalReviewedEvent;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;
import com.mrthaw.inventory_backend.master_data.unit.entity.Unit;
import com.mrthaw.inventory_backend.purchase.purchase_order.dto.PurchaseOrderDetailResponseDto;
import com.mrthaw.inventory_backend.purchase.purchase_order.dto.PurchaseOrderItemRequestDto;
import com.mrthaw.inventory_backend.purchase.purchase_order.dto.PurchaseOrderResponseDto;
import com.mrthaw.inventory_backend.purchase.purchase_order.entity.PurchaseOrder;
import com.mrthaw.inventory_backend.purchase.purchase_order.entity.PurchaseOrderItem;
import com.mrthaw.inventory_backend.purchase.purchase_order.event.PurchaseOrderFormApprovalEvent;

import java.math.BigDecimal;

public class PurchaseOrderMapper {

    public static PurchaseOrderResponseDto toDto(PurchaseOrder entity) {
        if(entity == null) return null;

        return PurchaseOrderResponseDto.builder()
                .id(entity.getId())
                .purchaseDate(entity.getPurchaseDate())
                .purchaseOrderNo(entity.getPurchaseOrderNo())
                .supplierName(entity.getSupplier() != null ? entity.getSupplier().getName(): null)
                .formStatus(FormStatus.getByCode(entity.getFormStatus())
                        .orElse(null))
                .totalQty(entity.getTotalQty())
                .totalAmount(entity.getTotalAmount())
                .discountRate(entity.getDiscountRate())
                .createdTime(entity.getCreatedTime())
                .updatedTime(entity.getUpdatedTime())
                .build();
    }

    public static PurchaseOrderDetailResponseDto toDetailDto(PurchaseOrder entity) {
        if(entity == null) return null;

        return PurchaseOrderDetailResponseDto.builder()
                .id(entity.getId())
                .purchaseDate(entity.getPurchaseDate())
                .purchaseOrderNo(entity.getPurchaseOrderNo())
                .supplierId(entity.getSupplier() != null ? entity.getSupplier().getId() : null)
                .formStatus(FormStatus.getByCode(entity.getFormStatus())
                        .orElse(null))
                .totalQty(entity.getTotalQty())
                .totalAmount(entity.getTotalAmount())
                .createdTime(entity.getCreatedTime())
                .updatedTime(entity.getUpdatedTime())
                .itemList(entity.getItems()
                        .stream()
                        .map(PurchaseOrderMapper::toItemDto)
                        .toList())
                .validToProcess(entity.isValidToProcess())
                .discountRate(entity.getDiscountRate())
                .remark(entity.getRemark())
                .submitted(entity.getFormStatus() == FormStatus.DRAFT.getCode())
                .approvalRequired(true)
                .numOfRequiredApprovalUsers(3)
                .build();
    }

    public static PurchaseOrderItemRequestDto toItemDto(PurchaseOrderItem entity) {
        return PurchaseOrderItemRequestDto.builder()
                .id(entity.getId())
                .itemId(entity.getItem().getId())
                .price(entity.getPrice())
                .qty(entity.getQty())
                .discountRate(entity.getDiscountRate())
                .unitId(entity.getUnit().getId())
                .receivedQty(entity.getReceivedQty() == null ? BigDecimal.ZERO : entity.getReceivedQty())
                .remark(entity.getRemark())
                .build();
    }

    public static PurchaseOrderItem toPurchaseOrderItem(PurchaseOrderItemRequestDto itemDto) {
        if(itemDto == null) return null;

        BigDecimal itemSubTotal = calculateItemSubTotal(itemDto);

        BigDecimal discountAmount = calculateDiscountAmount(itemDto, itemSubTotal);

        return PurchaseOrderItem.builder()
                .item(new Item(itemDto.getItemId()))
                .price(itemDto.getPrice())
                .qty(itemDto.getQty())
                .receivedQty(BigDecimal.ZERO)
                .discountRate(itemDto.getDiscountRate())
                .discountAmount(discountAmount)
                .totalAmount(itemSubTotal.subtract(discountAmount))
                .unit(new Unit(itemDto.getUnitId()))
                .remark(itemDto.getRemark())
                .build();
    }

    private static BigDecimal calculateItemSubTotal(PurchaseOrderItemRequestDto itemDto) {
        return itemDto.getPrice().multiply(itemDto.getQty());
    }

    private static BigDecimal calculateDiscountAmount(PurchaseOrderItemRequestDto itemDto, BigDecimal itemSubTotal) {
        return itemDto.getDiscountRate() == null ?
                BigDecimal.ZERO : CommonUtils.parseDiscount(itemSubTotal, itemDto.getDiscountRate());
    }

    public static PurchaseOrderFormApprovalEvent toFormApprovalEvent(ApprovalReviewedEvent event) {
        return new PurchaseOrderFormApprovalEvent(
                null,
                null,
                event.formNo(),
                event.approvalStatus()
        );
    }

    public static PurchaseOrderFormApprovalEvent toFormApprovalEvent(ApprovalReviewCompletionEvent event) {
        return new PurchaseOrderFormApprovalEvent(
                event.formId(),
                event.formType(),
                null,
                event.approvalStatus()

        );
    }
}
