package com.mrthaw.inventory_backend.inventory.stock_balance.service;

import com.mrthaw.inventory_backend.common.util.PageResult;
import com.mrthaw.inventory_backend.inventory.stock_balance.dto.StockBalanceResponseDto;
import com.mrthaw.inventory_backend.inventory.stock_balance.dto.StockBalanceSearchRequestDto;
import com.mrthaw.inventory_backend.inventory.stock_balance.jpa_specification.StockBalanceSpecification;
import com.mrthaw.inventory_backend.inventory.stock_balance.repo.StockBalanceRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class StockBalanceServiceImpl implements StockBalanceService {

    private final StockBalanceRepo stockBalanceRepo;

    @Override
    public PageResult<StockBalanceResponseDto> searchStockBalances(StockBalanceSearchRequestDto searchDto) {
        return PageResult.toPageResult(stockBalanceRepo.findAll(StockBalanceSpecification.createSearchSpecification(searchDto),
                PageResult.createPageable(searchDto, Sort.by("id").descending())), StockBalanceResponseDto::toDto);
    }
}
