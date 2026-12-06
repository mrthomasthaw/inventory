package com.mrthaw.inventory_backend.master_data.unit_measure.service;


import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.master_data.unit_measure.dto.UnitMeasureCreateRequestDto;
import com.mrthaw.inventory_backend.master_data.unit_measure.dto.UnitMeasureResponseDto;
import com.mrthaw.inventory_backend.master_data.unit_measure.dto.UnitMeasureUpdateRequestDto;

public interface UnitMeasureService {

    void createUnitMeasure(UnitMeasureCreateRequestDto requestDto, String requestId);

    void updateUnitMeasure(UnitMeasureUpdateRequestDto requestDto, String requestId);

    PageResult<UnitMeasureResponseDto> getAllUnitMeasuresByItemId(Long itemId, int pageNo, int pageSize);
}
