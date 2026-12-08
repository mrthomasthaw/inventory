package com.mrthaw.inventory_backend.master_data.business_location.controller;

import com.mrthaw.inventory_backend.common.web.response.ApiResponse;
import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.master_data.business_location.dto.BusinessLocationCreateRequestDto;
import com.mrthaw.inventory_backend.master_data.business_location.dto.BusinessLocationResponseDto;
import com.mrthaw.inventory_backend.master_data.business_location.dto.BusinessLocationSearchRequestDto;
import com.mrthaw.inventory_backend.master_data.business_location.dto.BusinessLocationUpdateRequestDto;
import com.mrthaw.inventory_backend.master_data.business_location.service.BusinessLocationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/business-locations")
@CrossOrigin(origins = "${front-end.server-address}")
@RequiredArgsConstructor
public class BusinessLocationController {

    private final BusinessLocationService businessLocationService;

    @GetMapping
    public ApiResponse<List<BusinessLocationResponseDto>> getAllBusinessLocations() {
        return ApiResponse.success(businessLocationService.getAllBusinessLocations());
    }

    @PostMapping("/search")
    public ApiResponse<PageResult<BusinessLocationResponseDto>> searchBusinessLocations(@RequestBody BusinessLocationSearchRequestDto searchDto) {
        return ApiResponse.success(businessLocationService.searchBusinessLocations(searchDto));
    }

    @PostMapping
    public ApiResponse<Map<String, Long>> createBusinessLocation(@Valid @RequestBody BusinessLocationCreateRequestDto createRequestDto) {
        return ApiResponse.success(Map.of("businessLocationId",  businessLocationService.createBusinessLocation(createRequestDto)));
    }

    @PatchMapping
    public ApiResponse<Void> updateBusinessLocation(@Valid @RequestBody BusinessLocationUpdateRequestDto updateRequestDto) {
        businessLocationService.updateBusinessLocation(updateRequestDto);
        return ApiResponse.success();
    }
}
