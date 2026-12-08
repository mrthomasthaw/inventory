package com.mrthaw.inventory_backend.purchase.purchase_order.api;


import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.purchase.purchase_order.dto.PurchaseOrderDetailResponseDto;
import com.mrthaw.inventory_backend.purchase.purchase_order.service.PurchaseOrderService;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

@Service
@Transactional
@RequiredArgsConstructor
public class PurchaseOrderApiImpl implements PurchaseOrderApi {

    private final PurchaseOrderService purchaseOrderService;

    @Override
    public PurchaseOrderDetailResponseDto findById(Long purchaseOrderId) throws DataNotFoundException {
        return purchaseOrderService.findById(purchaseOrderId);
    }

    @Override
    public PurchaseOrderDetailResponseDto findById(Long purchaseOrderId, LockModeType lockModeType) throws DataNotFoundException {
        return purchaseOrderService.findById(purchaseOrderId, lockModeType);
    }

    @Override
    public PurchaseOrderDetailResponseDto findByPONo(String purchaseOrderNo) {
        return purchaseOrderService.findByPONo(purchaseOrderNo);
    }

    @Override
    public void updatePurchaseOrderOnGRNSubmit(String purchaseOrderNo, Map<Long, BigDecimal> itemQtyMap, Integer grnFormStatus) {
        purchaseOrderService.updatePurchaseOrderOnGRNSubmit(purchaseOrderNo, itemQtyMap, grnFormStatus);
    }

    @Override
    public void updatePurchaseOrderReceivableQty(String purchaseOrderNo, Map<Long, BigDecimal> receivableQtyMap) {
        purchaseOrderService.updatePurchaseOrderReceivableQty(purchaseOrderNo, receivableQtyMap);
    }

    @Override
    public void updatePurchaseOrderFormStatus(String purchaseOrderNo) {
        purchaseOrderService.updatePurchaseOrderFormStatus(purchaseOrderNo);
    }
}
