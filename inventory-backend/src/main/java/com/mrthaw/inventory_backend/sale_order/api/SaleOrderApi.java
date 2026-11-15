package com.mrthaw.inventory_backend.sale_order.api;


import com.mrthaw.inventory_backend.sale_order.dto.SaleOrderDetailResponseDto;
import com.mrthaw.inventory_backend.sale_order.dto.SaleOrderResponseDto;
import org.hibernate.LockMode;

public interface SaleOrderApi {

    Boolean isAllowProcess(String formNo);

    SaleOrderDetailResponseDto findBySONo(String formNo, LockMode lockMode);

    SaleOrderDetailResponseDto findById(Long id);
}
