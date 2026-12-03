package com.mrthaw.inventory_backend.sale_order.service;

import com.mrthaw.inventory_backend.common.service.FormApprovalService;
import com.mrthaw.inventory_backend.common.util.PageResult;
import com.mrthaw.inventory_backend.goods_issued.event.GoodsIssuedSubmitEvent;
import com.mrthaw.inventory_backend.sale_order.dto.*;
import org.hibernate.LockMode;

public interface SaleOrderService extends FormApprovalService {

    PageResult<SaleOrderResponseDto> searchSaleOrders(SaleOrderSearchRequestDto searchDto);

    Long createSaleOrder(SaleOrderCreateRequestDto createRequestDto, String requestId);

    void updateSaleOrder(SaleOrderUpdateRequestDto updateRequestDto);

    SaleOrderDetailResponseDto findById(Long id);

    SaleOrderDetailResponseDto findBySONo(String formNo, LockMode lockMode);

    void updateSaleOrderOnGoodsIssuedSubmit(GoodsIssuedSubmitEvent event);
}
