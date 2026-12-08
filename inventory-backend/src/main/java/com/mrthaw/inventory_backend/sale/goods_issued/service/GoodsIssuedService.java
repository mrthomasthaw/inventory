package com.mrthaw.inventory_backend.sale.goods_issued.service;

import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.form.form_approval.approval.api.FormApprovalBasedService;
import com.mrthaw.inventory_backend.sale.goods_issued.dto.*;

public interface GoodsIssuedService extends FormApprovalBasedService {

    Long createGoodsIssued(GoodsIssuedCreateRequestDto createRequestDto, String requestId);

    PageResult<GoodsIssuedResponseDto> searchGoodsIssueds(GoodsIssuedSearchRequestDto searchDto);

    GoodsIssuedDetailResponseDto findById(Long id);

    void updateGoodsIssued(GoodsIssuedUpdateRequestDto updateRequestDto, String requestId);
}
