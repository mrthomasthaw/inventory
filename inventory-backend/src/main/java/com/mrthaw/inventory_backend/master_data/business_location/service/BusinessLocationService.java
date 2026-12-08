package com.mrthaw.inventory_backend.master_data.business_location.service;

import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.master_data.business_location.dto.BusinessLocationCreateRequestDto;
import com.mrthaw.inventory_backend.master_data.business_location.dto.BusinessLocationResponseDto;
import com.mrthaw.inventory_backend.master_data.business_location.dto.BusinessLocationSearchRequestDto;
import com.mrthaw.inventory_backend.master_data.business_location.dto.BusinessLocationUpdateRequestDto;
import jakarta.validation.Valid;

import java.util.List;


public interface BusinessLocationService {

    Long createBusinessLocation(@Valid BusinessLocationCreateRequestDto createRequestDto);

    void updateBusinessLocation(@Valid BusinessLocationUpdateRequestDto updateRequestDto);

    PageResult<BusinessLocationResponseDto> searchBusinessLocations(BusinessLocationSearchRequestDto searchDto);

    List<BusinessLocationResponseDto> getAllBusinessLocations();
}
