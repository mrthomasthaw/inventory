package com.mrthaw.inventory_backend.purchase.goods_received.service;

import com.mrthaw.inventory_backend.form.form_approval.approval.api.FormApprovalBasedService;
import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.purchase.goods_received.dto.*;
import jakarta.validation.Valid;

public interface GoodsReceivedService extends FormApprovalBasedService {
    
    GoodsReceivedDetailResponseDto findById(Long goodsReceivedId);

    PageResult<GoodsReceivedResponseDto> searchGoodsReceiveds(GoodsReceivedSearchRequestDto searchRequestDto);

    Long createGoodsReceived(@Valid GoodsReceivedCreateRequestDto createRequestDto);

    void updateGoodsReceived(@Valid GoodsReceivedUpdateRequestDto updateRequestDto);

}
