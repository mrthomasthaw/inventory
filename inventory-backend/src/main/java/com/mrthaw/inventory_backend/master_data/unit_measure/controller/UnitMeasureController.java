package com.mrthaw.inventory_backend.master_data.unit_measure.controller;

import com.mrthaw.inventory_backend.common.util.constant.RequestHeaderConstant;
import com.mrthaw.inventory_backend.common.web.response.ApiResponse;
import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.master_data.unit_measure.dto.UnitMeasureResponseDto;
import com.mrthaw.inventory_backend.master_data.unit_measure.service.UnitMeasureService;
import com.mrthaw.inventory_backend.master_data.unit_measure.dto.UnitMeasureCreateRequestDto;
import com.mrthaw.inventory_backend.master_data.unit_measure.dto.UnitMeasureUpdateRequestDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RequestMapping("/api/v1/unit-measures")
@CrossOrigin(origins = "${front-end.server-address}")
@RestController
@RequiredArgsConstructor
public class UnitMeasureController {

    private final UnitMeasureService unitMeasureService;


    @GetMapping
    public ApiResponse<PageResult<UnitMeasureResponseDto>> getAllUnitMeasuresByItemId(@RequestParam("itemId") Long itemId,
                                                                                      @RequestParam("pageNo") int pageNo, @RequestParam("pageSize") int pageSize) {
        return ApiResponse.success(unitMeasureService.getAllUnitMeasuresByItemId(itemId, pageNo, pageSize));
    }

    @PostMapping
    public ApiResponse<Void> createUnitMeasure(@Valid @RequestBody UnitMeasureCreateRequestDto requestDto,
                                               @RequestHeader(RequestHeaderConstant.CLIENT_REQUEST_ID) String requestId) {

        unitMeasureService.createUnitMeasure(requestDto, requestId);
        return ApiResponse.success();
    }

    @PutMapping
    public ApiResponse<Void> updateUnitMeasure(@Valid @RequestBody UnitMeasureUpdateRequestDto requestDto,
                                               @RequestHeader(RequestHeaderConstant.CLIENT_REQUEST_ID) String requestId) {

        unitMeasureService.updateUnitMeasure(requestDto, requestId);
        return ApiResponse.success();
    }
}
