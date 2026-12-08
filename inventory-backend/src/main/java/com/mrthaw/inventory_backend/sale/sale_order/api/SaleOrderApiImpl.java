package com.mrthaw.inventory_backend.sale.sale_order.api;


import com.mrthaw.inventory_backend.common.exception.InvalidFormStatusException;
import com.mrthaw.inventory_backend.sale.sale_order.dto.SaleOrderDetailResponseDto;
import com.mrthaw.inventory_backend.sale.sale_order.service.SaleOrderService;
import lombok.RequiredArgsConstructor;
import org.hibernate.LockMode;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SaleOrderApiImpl implements SaleOrderApi {

    private final SaleOrderService saleOrderService;


    @Override
    public Boolean isAllowProcess(String formNo) {
        boolean allow = saleOrderService.findBySONo(formNo, LockMode.PESSIMISTIC_WRITE)
                .isValidFormStatusToProcess();

        if(! allow)
            throw new InvalidFormStatusException("Invalid form status");

        return allow;
    }

    @Override
    public SaleOrderDetailResponseDto findBySONo(String formNo, LockMode lockMode) {
        return saleOrderService.findBySONo(formNo, lockMode);
    }

    @Override
    public SaleOrderDetailResponseDto findById(Long id) {
        return saleOrderService.findById(id);
    }

    @Override
    public void updateSaleOrderRemainingItemQty(String saleOrderNo, Map<Long, BigDecimal> issuedQtyMap) {
        saleOrderService.updateSaleOrderRemainingItemQty(saleOrderNo, issuedQtyMap);
    }

    @Override
    public void updateSaleOrderStatus(String saleOrderNo) {
        saleOrderService.updateSaleOrderStatus(saleOrderNo);
    }
}
