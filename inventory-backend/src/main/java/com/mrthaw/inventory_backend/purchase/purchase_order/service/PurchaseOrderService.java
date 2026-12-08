package com.mrthaw.inventory_backend.purchase.purchase_order.service;

import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.form.form_approval.approval.api.FormApprovalBasedService;
import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.purchase.purchase_order.dto.*;
import jakarta.persistence.LockModeType;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.Map;

public interface PurchaseOrderService extends FormApprovalBasedService {

    PageResult<PurchaseOrderResponseDto> searchPurchaseOrders(PurchaseOrderSearchRequestDto searchRequestDto);

    Long createPurchaseOrder(@Valid PurchaseOrderCreateRequestDto createRequestDto, String requestId);

    void updatePurchaseOrder(@Valid PurchaseOrderUpdateRequestDto updateRequestDto);

    PurchaseOrderDetailResponseDto findById(Long purchaseOrderId);

    PurchaseOrderDetailResponseDto findById(Long purchaseOrderId,  LockModeType lockModeType) throws DataNotFoundException;

    void updatePurchaseOrderOnGRNSubmit(String purchaseOrderNo, Map<Long, BigDecimal> itemQtyMap, Integer grnFormStatus);

    PurchaseOrderDetailResponseDto findByPONo(String purchaseOrderNo);

    void updatePurchaseOrderReceivableQty(String purchaseOrderNo, Map<Long, BigDecimal> receivableQtyMap);

    void updatePurchaseOrderFormStatus(String purchaseOrderNo);

}
