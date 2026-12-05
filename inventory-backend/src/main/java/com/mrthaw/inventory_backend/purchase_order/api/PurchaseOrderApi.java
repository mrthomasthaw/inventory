package com.mrthaw.inventory_backend.purchase_order.api;

import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.goods_received.event.GoodsReceivedEventItem;
import com.mrthaw.inventory_backend.purchase_order.dto.PurchaseOrderDetailResponseDto;
import jakarta.persistence.LockModeType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface PurchaseOrderApi {

    PurchaseOrderDetailResponseDto findById(Long purchaseOrderId) throws DataNotFoundException;


    PurchaseOrderDetailResponseDto findById(Long purchaseOrderId, LockModeType lockModeType) throws DataNotFoundException;

    PurchaseOrderDetailResponseDto findByPONo(String purchaseOrderNo);


    void updatePurchaseOrderOnGRNSubmit(String purchaseOrderNo, Map<Long, BigDecimal> itemReceivedQtyMap, Integer grnFormStatus);
}
