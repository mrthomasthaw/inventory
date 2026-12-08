package com.mrthaw.inventory_backend.sale.goods_issued.controller;

import com.mrthaw.inventory_backend.common.util.constant.RequestHeaderConstant;
import com.mrthaw.inventory_backend.common.web.response.ApiResponse;
import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.sale.goods_issued.dto.*;
import com.mrthaw.inventory_backend.sale.goods_issued.service.GoodsIssuedService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/goods-issueds")
@CrossOrigin(origins = "${front-end.server-address}")
@RequiredArgsConstructor
public class GoodsIssuedController {

    private final GoodsIssuedService goodsIssuedService;

    @GetMapping("/{id}")
    public ApiResponse<GoodsIssuedDetailResponseDto> getGoodsIssued(@PathVariable Long id){
        return ApiResponse.success(goodsIssuedService.findById(id));
    }

    @PostMapping("/search")
    public ApiResponse<PageResult<GoodsIssuedResponseDto>> searchGoodsIssueds(@RequestBody GoodsIssuedSearchRequestDto searchDto) {
        return ApiResponse.success(goodsIssuedService.searchGoodsIssueds(searchDto));
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> createGoodsIssued(@Valid @RequestBody GoodsIssuedCreateRequestDto createRequestDto,
                                                              @RequestHeader(RequestHeaderConstant.CLIENT_REQUEST_ID) String requestId) {
        return ApiResponse.success(Map.of("goodsIssuedId", goodsIssuedService.createGoodsIssued(createRequestDto, requestId)));
    }

    @PatchMapping
    public ApiResponse<Void> updateGoodsIssued(@Valid @RequestBody GoodsIssuedUpdateRequestDto updateRequestDto,
                                                              @RequestHeader(RequestHeaderConstant.CLIENT_REQUEST_ID) String requestId) {
        goodsIssuedService.updateGoodsIssued(updateRequestDto, requestId);
        return ApiResponse.success();
    }
}
