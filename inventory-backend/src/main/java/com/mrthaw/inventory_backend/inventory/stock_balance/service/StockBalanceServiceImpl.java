package com.mrthaw.inventory_backend.inventory.stock_balance.service;

import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.common.util.PageResult;
import com.mrthaw.inventory_backend.inventory.stock_balance.aop.StockLogging;
import com.mrthaw.inventory_backend.inventory.stock_balance.dto.StockBalanceResponseDto;
import com.mrthaw.inventory_backend.inventory.stock_balance.dto.StockBalanceSearchRequestDto;
import com.mrthaw.inventory_backend.inventory.stock_balance.entity.StockBalance;
import com.mrthaw.inventory_backend.inventory.stock_balance.event.StockEventItem;
import com.mrthaw.inventory_backend.inventory.stock_balance.event.StockTransactionEvent;
import com.mrthaw.inventory_backend.inventory.stock_balance.jpa_specification.StockBalanceSpecification;
import com.mrthaw.inventory_backend.inventory.stock_balance.repo.StockBalanceRepo;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;
import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class StockBalanceServiceImpl implements StockBalanceService {

    private final StockBalanceRepo stockBalanceRepo;

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public PageResult<StockBalanceResponseDto> searchStockBalances(StockBalanceSearchRequestDto searchDto) {
        return PageResult.toPageResult(stockBalanceRepo.findAll(StockBalanceSpecification.createSearchSpecification(searchDto),
                PageResult.createPageable(searchDto, Sort.by("id").descending())), StockBalanceResponseDto::toDto);
    }


    private void addStockBalanceAvailableQty(StockTransactionEvent stockEvent) {

        log.info("Updating stock balance start...");

        List<Long> itemIdList = stockEvent.eventItems().stream()
                        .map(StockEventItem::itemId)
                        .toList();

        List<StockBalance> stockBalanceList = stockBalanceRepo.findAllByBusinessLocationAndItemIdIn(stockEvent.businessLocationId(), itemIdList);

        if(stockBalanceList.isEmpty())
            throw new DataNotFoundException("StockBalance list not found");

        Map<Long, BigDecimal> itemQtyMap = stockEvent.eventItems()
                .stream()
                .collect(Collectors.toMap(StockEventItem::itemId, StockEventItem::qty));

        for(StockBalance stockBalance : stockBalanceList) {
            BigDecimal qty = itemQtyMap.get(stockBalance.getItem().getId());

            if(qty == null) {
                throw new DataNotFoundException("Specific item not found");
            }

            stockBalance.addAvailableQty(qty);
        }


        applicationEventPublisher.publishEvent(stockEvent);

        log.info("Updating stock balance start... end ");
    }

    private void createStockBalanceItemList(StockTransactionEvent stockEvent) {

        List<StockBalance> stockBalanceList = new ArrayList<>();
        for(StockEventItem eventItem : stockEvent.eventItems()) {
            StockBalance stockBalance = StockBalance
                    .builder()
                    .item(new Item(eventItem.itemId()))
                    .businessLocation(new BusinessLocation(stockEvent.businessLocationId()))
                    .batch(eventItem.batchId() != null ? new Batch(eventItem.batchId()): null)
                    .availableQty(eventItem.qty())
                    .pendingQty(BigDecimal.ZERO)
                    .build();

            stockBalanceList.add(stockBalance);
        }

        stockBalanceRepo.saveAll(stockBalanceList);

        applicationEventPublisher.publishEvent(stockEvent);
    }

    /*Two entry points
    GRN submit complete only
    GRN approved when approval required
    * */
    @StockLogging
    @Override
    public void handleStockIn(StockTransactionEvent stockEvent) {
        List<Long> itemIds =  stockEvent.eventItems().stream()
                .map(StockEventItem::itemId)
                .toList();

        List<StockBalance> stockBalanceList = stockBalanceRepo.findAllByBusinessLocationAndItemIdIn(stockEvent.businessLocationId(), itemIds);

        if(stockItemFound(stockEvent.eventItems(), stockBalanceList)) {
            createStockBalanceItemList(stockEvent);
        }
        else {
            addStockBalanceAvailableQty(stockEvent);
        }
    }

    private boolean stockItemFound(List<StockEventItem> eventItems, List<StockBalance> stockBalanceList) {
        return stockBalanceList.isEmpty() || stockBalanceList.size() != eventItems.size(); // one (itemId, businessLocationId) maps to one event item
    }
}
