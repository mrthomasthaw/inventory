package com.mrthaw.inventory_backend.inventory.stock_history.service;

import com.mrthaw.inventory_backend.common.web.response.PageResult;
import com.mrthaw.inventory_backend.inventory.stock_balance.event.StockEventItem;
import com.mrthaw.inventory_backend.inventory.stock_balance.event.StockTransactionEvent;
import com.mrthaw.inventory_backend.inventory.stock_history.dto.StockHistoryResponseDto;
import com.mrthaw.inventory_backend.inventory.stock_history.dto.StockHistorySearchRequestDto;
import com.mrthaw.inventory_backend.inventory.stock_history.entity.StockHistory;
import com.mrthaw.inventory_backend.inventory.stock_history.jpa_specification.StockHistorySpecification;
import com.mrthaw.inventory_backend.inventory.stock_history.mapper.StockHistoryMapper;
import com.mrthaw.inventory_backend.inventory.stock_history.repo.StockHistoryRepo;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;
import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class StockHistoryServiceImpl implements StockHistoryService {

    private final StockHistoryRepo stockHistoryRepo;

    @Override
    public void recordStockTransaction(StockTransactionEvent stockEvent) {

        List<StockHistory> histories = new ArrayList<>();
        for(StockEventItem eventItem : stockEvent.getEventItems()) {
            StockHistory stockHistory = StockHistory.builder()
                    .formNo(stockEvent.getFormNo())
                    .businessLocation(new BusinessLocation(stockEvent.getBusinessLocationId()))
                    .transactionType(stockEvent.getTransactionType())
                    .batch(eventItem.batchId() != null ? new Batch(eventItem.batchId()) : null)
                    .item(new Item(eventItem.itemId()))
                    .qty(eventItem.qty())
                    .build();

            histories.add(stockHistory);
        }

        stockHistoryRepo.saveAll(histories);
    }

    @Override
    public PageResult<StockHistoryResponseDto> searchStockHistories(StockHistorySearchRequestDto searchDto) {
        Page<StockHistory> page = stockHistoryRepo.findAll(StockHistorySpecification.createSpecification(searchDto), PageResult.createPageable(searchDto, Sort.by("id").descending()));
        return PageResult.toPageResult(page, StockHistoryMapper::toDto);
    }
}
