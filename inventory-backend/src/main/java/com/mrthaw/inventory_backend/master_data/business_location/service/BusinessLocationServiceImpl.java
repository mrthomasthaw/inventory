package com.mrthaw.inventory_backend.master_data.business_location.service;

import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.common.util.CommonUtils;
import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;
import com.mrthaw.inventory_backend.master_data.business_location.dto.BusinessLocationCreateRequestDto;
import com.mrthaw.inventory_backend.master_data.business_location.dto.BusinessLocationResponseDto;
import com.mrthaw.inventory_backend.master_data.business_location.dto.BusinessLocationSearchRequestDto;
import com.mrthaw.inventory_backend.master_data.business_location.dto.BusinessLocationUpdateRequestDto;
import com.mrthaw.inventory_backend.master_data.business_location.jpa_specification.BusinessLocationSpecification;
import com.mrthaw.inventory_backend.master_data.business_location.mapper.BusinessLocationMapper;
import com.mrthaw.inventory_backend.master_data.business_location.repo.BusinessLocationRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class BusinessLocationServiceImpl implements BusinessLocationService{

    private final BusinessLocationRepo businessLocationRepo;

    @Override
    public Long createBusinessLocation(BusinessLocationCreateRequestDto createRequestDto) {

        BusinessLocation businessLocation = BusinessLocation.builder()
                .name(createRequestDto.getName())
                .code(createRequestDto.getCode())
                .status(createRequestDto.getStatus())
                .locationType(createRequestDto.getLocationType())
                .build();

        businessLocationRepo.save(businessLocation);

        return businessLocation.getId();
    }

    @Override
    public void updateBusinessLocation(BusinessLocationUpdateRequestDto updateRequestDto) {
        BusinessLocation businessLocation = businessLocationRepo.findById(updateRequestDto.getId())
                    .orElseThrow(() -> new DataNotFoundException("Business location not found"));

        if(CommonUtils.isValidString(updateRequestDto.getName()))
            businessLocation.setName(updateRequestDto.getName());

        if(CommonUtils.isValidString(updateRequestDto.getCode()))
            businessLocation.setCode(updateRequestDto.getCode());

        if(updateRequestDto.getStatus() != null)
            businessLocation.setStatus(updateRequestDto.getStatus());

        if(updateRequestDto.getLocationType() != null)
            businessLocation.setLocationType(updateRequestDto.getLocationType());
    }

    @Override
    public PageResult<BusinessLocationResponseDto> searchBusinessLocations(BusinessLocationSearchRequestDto searchDto) {
        return PageResult.toPageResult(businessLocationRepo.findAll(BusinessLocationSpecification.createSearchSpecification(searchDto),
                PageResult.createPageable(searchDto, Sort.by("id").descending())), BusinessLocationResponseDto::toDto);
    }

    @Override
    public List<BusinessLocationResponseDto> getAllBusinessLocations() {
        return businessLocationRepo.findAll()
                .stream()
                .map(BusinessLocationMapper::toDto)
                .toList();
    }
}
