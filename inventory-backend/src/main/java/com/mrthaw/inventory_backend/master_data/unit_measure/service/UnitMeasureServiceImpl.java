package com.mrthaw.inventory_backend.master_data.unit_measure.service;


import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;
import com.mrthaw.inventory_backend.master_data.item.repo.ItemRepo;
import com.mrthaw.inventory_backend.master_data.unit.entity.Unit;
import com.mrthaw.inventory_backend.master_data.unit_measure.dto.UnitMeasureResponseDto;
import com.mrthaw.inventory_backend.master_data.unit_measure.exception.UnitMeasureAlreadyExistForItemException;
import com.mrthaw.inventory_backend.master_data.unit_measure.dto.UnitMeasureCreateRequestDto;
import com.mrthaw.inventory_backend.master_data.unit_measure.dto.UnitMeasureUpdateRequestDto;
import com.mrthaw.inventory_backend.master_data.unit_measure.entity.UnitMeasure;
import com.mrthaw.inventory_backend.master_data.unit_measure.mapper.UnitMeasureMapper;
import com.mrthaw.inventory_backend.master_data.unit_measure.repo.UnitMeasureRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class UnitMeasureServiceImpl implements UnitMeasureService {

    private final UnitMeasureRepo unitMeasureRepo;


    @Override
    public void createUnitMeasure(UnitMeasureCreateRequestDto requestDto, String requestId) {

        if(unitMeasureRepo.existsByItemIdAndUnitId(requestDto.getItemId(), requestDto.getUnitId()))
            throw new UnitMeasureAlreadyExistForItemException("This unit already exist for this item");

        UnitMeasure unitMeasure = UnitMeasure.builder()
                .item(new Item(requestDto.getItemId()))
                .unit(new Unit(requestDto.getUnitId()))
                .value(requestDto.getValue())
                .idempotentKey(requestId)
                .build();

        unitMeasureRepo.save(unitMeasure);
    }

    @Override
    public void updateUnitMeasure(UnitMeasureUpdateRequestDto requestDto, String requestId) {

        UnitMeasure unitMeasure = unitMeasureRepo.findById(requestDto.getId())
                        .orElseThrow(() -> new DataNotFoundException("Unit measure not found"));

        if(unitMeasureRepo.existsByItemIdAndUnitIdAndIdNot(requestDto.getItemId(), requestDto.getUnitId(), requestDto.getId()))
            throw new UnitMeasureAlreadyExistForItemException("This unit already exist for this item");

        unitMeasure.setUnit(new Unit(requestDto.getUnitId()));
        unitMeasure.setValue(requestDto.getValue());
    }

    @Override
    public PageResult<UnitMeasureResponseDto> getAllUnitMeasuresByItemId(Long itemId, int pageNo, int pageSize) {
        Page<UnitMeasure> page = unitMeasureRepo.findAllByItemId(itemId, PageResult.createPageable(pageNo, pageSize));
        return PageResult.toPageResult(page, UnitMeasureMapper::toDto);
    }
}
