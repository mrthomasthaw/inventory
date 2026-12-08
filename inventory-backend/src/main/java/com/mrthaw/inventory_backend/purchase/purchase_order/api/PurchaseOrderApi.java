package com.mrthaw.inventory_backend.purchase.purchase_order.api;

import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.purchase.purchase_order.dto.PurchaseOrderDetailResponseDto;
import jakarta.persistence.LockModeType;

import java.math.BigDecimal;
import java.util.Map;

public interface PurchaseOrderApi {

    PurchaseOrderDetailResponseDto findById(Long purchaseOrderId) throws DataNotFoundException;


    PurchaseOrderDetailResponseDto findById(Long purchaseOrderId, LockModeType lockModeType) throws DataNotFoundException;

    PurchaseOrderDetailResponseDto findByPONo(String purchaseOrderNo);


    void updatePurchaseOrderOnGRNSubmit(String purchaseOrderNo, Map<Long, BigDecimal> itemReceivedQtyMap, Integer grnFormStatus);

    void updatePurchaseOrderReceivableQty(String purchaseOrderNo, Map<Long, BigDecimal> receivableQtyMap);

    void updatePurchaseOrderFormStatus(String purchaseOrderNo);
}
