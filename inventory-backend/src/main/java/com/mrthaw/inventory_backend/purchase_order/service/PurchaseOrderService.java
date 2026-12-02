package com.mrthaw.inventory_backend.purchase_order.service;

import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.common.service.FormApprovalService;
import com.mrthaw.inventory_backend.common.util.PageResult;
import com.mrthaw.inventory_backend.form_approval.approval.event.ApprovalReviewedEvent;
import com.mrthaw.inventory_backend.goods_received.event.GoodsReceivedEventItem;
import com.mrthaw.inventory_backend.purchase_order.dto.*;
import com.mrthaw.inventory_backend.purchase_order.event.PurchaseOrderFormApprovalEvent;
import jakarta.persistence.LockModeType;
import jakarta.validation.Valid;

import java.util.List;

public interface PurchaseOrderService extends FormApprovalService {

    PageResult<PurchaseOrderResponseDto> searchPurchaseOrders(PurchaseOrderSearchRequestDto searchRequestDto);

    Long createPurchaseOrder(@Valid PurchaseOrderCreateRequestDto createRequestDto, String requestId);

    void updatePurchaseOrder(@Valid PurchaseOrderUpdateRequestDto updateRequestDto);

    PurchaseOrderDetailResponseDto findById(Long purchaseOrderId);

    PurchaseOrderDetailResponseDto findById(Long purchaseOrderId,  LockModeType lockModeType) throws DataNotFoundException;

    void updatePurchaseOrderOnGRNSubmit(String purchaseOrderNo, List<GoodsReceivedEventItem> itemList, Integer grnFormStatus);

    PurchaseOrderDetailResponseDto findByPONo(String purchaseOrderNo);

}
