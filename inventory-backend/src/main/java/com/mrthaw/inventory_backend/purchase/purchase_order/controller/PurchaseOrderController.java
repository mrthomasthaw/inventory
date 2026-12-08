package com.mrthaw.inventory_backend.purchase.purchase_order.controller;

import com.mrthaw.inventory_backend.common.util.constant.RequestHeaderConstant;
import com.mrthaw.inventory_backend.common.web.response.ApiResponse;
import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.purchase.purchase_order.dto.*;
import com.mrthaw.inventory_backend.purchase.purchase_order.service.PurchaseOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/purchase-orders")
@CrossOrigin(origins = "${front-end.server-address}")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    @GetMapping("/{id}")
    public ApiResponse<PurchaseOrderDetailResponseDto> getPurchaseOrder(@PathVariable("id") Long purchaseOrderId) {
        return ApiResponse.success(purchaseOrderService.findById(purchaseOrderId));
    }

    @GetMapping("/code/{purchaseOrderNo}")
    public ApiResponse<PurchaseOrderDetailResponseDto> getPurchaseOrder(@PathVariable("purchaseOrderNo") String purchaseOrderNo) {
        return ApiResponse.success(purchaseOrderService.findByPONo(purchaseOrderNo));
    }

    @PostMapping("/search")
    public ApiResponse<PageResult<PurchaseOrderResponseDto>> searchPurchaseOrders(@RequestBody PurchaseOrderSearchRequestDto searchRequestDto) {
        return ApiResponse.success(purchaseOrderService.searchPurchaseOrders(searchRequestDto));
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> createPurchaseOrder(@Valid @RequestBody PurchaseOrderCreateRequestDto createRequestDto,
                                                                @RequestHeader(RequestHeaderConstant.CLIENT_REQUEST_ID) String requestId) {
        return ApiResponse.success(Map.of("purchaseOrderId", purchaseOrderService.createPurchaseOrder(createRequestDto, requestId)));
    }

    @PatchMapping
    public ApiResponse<Void> updatePurchaseOrder(@Valid @RequestBody PurchaseOrderUpdateRequestDto updateRequestDto) {
        purchaseOrderService.updatePurchaseOrder(updateRequestDto);
        return ApiResponse.success();
    }
}
