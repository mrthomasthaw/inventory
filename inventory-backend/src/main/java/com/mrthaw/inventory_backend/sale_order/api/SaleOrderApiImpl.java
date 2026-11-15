package com.mrthaw.inventory_backend.sale_order.api;


import com.mrthaw.inventory_backend.common.exception.InvalidFormStatusException;
import com.mrthaw.inventory_backend.sale_order.dto.SaleOrderDetailResponseDto;
import com.mrthaw.inventory_backend.sale_order.dto.SaleOrderResponseDto;
import com.mrthaw.inventory_backend.sale_order.service.SaleOrderService;
import lombok.RequiredArgsConstructor;
import org.hibernate.LockMode;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SaleOrderApiImpl implements SaleOrderApi {

    private final SaleOrderService saleOrderService;


    @Override
    public Boolean isAllowProcess(String formNo) {
        boolean allow = saleOrderService.findBySONo(formNo, LockMode.PESSIMISTIC_WRITE)
                .isValidFormStatusToProcess();

        if(! allow)
            throw new InvalidFormStatusException("");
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
}
