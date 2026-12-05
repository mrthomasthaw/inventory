package com.mrthaw.inventory_backend.master_data.batch.service;

import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.common.util.CommonUtils;
import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.master_data.batch.dto.BatchCreateRequestDto;
import com.mrthaw.inventory_backend.master_data.batch.dto.BatchResponseDto;
import com.mrthaw.inventory_backend.master_data.batch.dto.BatchSearchRequestDto;
import com.mrthaw.inventory_backend.master_data.batch.dto.BatchUpdateRequestDto;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;
import com.mrthaw.inventory_backend.master_data.batch.jpa_specification.BatchSpecification;
import com.mrthaw.inventory_backend.master_data.batch.mapper.BatchMapper;
import com.mrthaw.inventory_backend.master_data.batch.repo.BatchRepo;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
@Validated
public class BatchServiceImpl implements BatchService {

    private final BatchRepo batchRepo;

    @Override
    public List<BatchResponseDto> getAllBatches() {
        return batchRepo.findAll()
                .stream()
                .map(BatchMapper::toDto)
                .toList();
    }

    @Override
    public Long createBatch(@Valid BatchCreateRequestDto createRequestDto) {
        Batch batch = Batch.builder()
                .batchNo(createRequestDto.getBatchNo())
                .item(new Item(createRequestDto.getItemId()))
                .expiryDate(createRequestDto.getExpiryDate())
                .build();

        batchRepo.save(batch);
        return batch.getId();
    }

    @Override
    public void updateBatch(@Valid BatchUpdateRequestDto updateRequestDto) {
        Batch batch = batchRepo.findById(updateRequestDto.getId())
                .orElseThrow(() -> new DataNotFoundException("Batch not found"));

        if(CommonUtils.isValidString(updateRequestDto.getBatchNo()))
            batch.setBatchNo(updateRequestDto.getBatchNo());

        if(updateRequestDto.getExpiryDate() != null)
            batch.setExpiryDate(updateRequestDto.getExpiryDate());

        if(updateRequestDto.getItemId() != null)
            batch.setItem(new Item(updateRequestDto.getItemId()));
    }

    @Override
    public PageResult<BatchResponseDto> searchBatches(BatchSearchRequestDto searchRequestDto) {
        return PageResult.toPageResult(batchRepo.findAll(BatchSpecification.createSearchSpecification(searchRequestDto),
                PageResult.createPageable(searchRequestDto, Sort.by("id").descending())), BatchMapper::toDto);
    }

    @Override
    public BatchResponseDto getBatch(Long id) {
        return batchRepo.findById(id)
                .map(BatchMapper::toDto)
                .orElseThrow(() -> new DataNotFoundException("Batch not found"));
    }
}
