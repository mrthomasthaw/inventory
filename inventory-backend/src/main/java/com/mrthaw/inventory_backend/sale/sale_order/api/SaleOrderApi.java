package com.mrthaw.inventory_backend.sale.sale_order.api;


import com.mrthaw.inventory_backend.sale.sale_order.dto.SaleOrderDetailResponseDto;
import org.hibernate.LockMode;

import java.math.BigDecimal;
import java.util.Map;

public interface SaleOrderApi {

    Boolean isAllowProcess(String formNo);

    SaleOrderDetailResponseDto findBySONo(String formNo, LockMode lockMode);

    SaleOrderDetailResponseDto findById(Long id);

    void updateSaleOrderRemainingItemQty(String saleOrderNo, Map<Long, BigDecimal> issuedQtyMap);

    void updateSaleOrderStatus(String saleOrderNo);
}
