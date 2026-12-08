package com.mrthaw.inventory_backend.inventory.stock_balance.service;

import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.common.web.response.PageResult;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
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

        List<Long> itemIdList = stockEvent.getEventItems().stream()
                        .map(StockEventItem::itemId)
                        .toList();

        List<StockBalance> stockBalanceList = stockBalanceRepo.findAllByBusinessLocationAndItemIdIn(stockEvent.getBusinessLocationId(), itemIdList);

        if(stockBalanceList.isEmpty())
            throw new DataNotFoundException("StockBalance list not found");

//        Map<Long, BigDecimal> itemQtyMap = stockEvent.getEventItems()
//                .stream()
//                .collect(Collectors.toMap(StockEventItem::itemId, StockEventItem::qty));
//
//        for(StockBalance stockBalance : stockBalanceList) {
//
//            BigDecimal qty = itemQtyMap.get(stockBalance.getItem().getId());
//
//            if(qty == null) {
//                throw new DataNotFoundException("Specific item not found");
//            }
//
//            stockBalance.addAvailableQty(qty);
//        }
        /*
        Note business location id is stable
         * [
         *   {itemId: 14, batchId: 5, businessLocationId: 1, qty: 50},
         *   {itemId: 12, batchId: null, businessLocationId: 1, qty: 10},
         *   {itemId: 14, batchId: 6, businessLocationId: 1, qty: 15},
         * ]
         *
         * key = itemId + batchId
         * key1 = 14 5 1 (10_5_1)
         * key2 = 12 null 1 (12_)
         * key3 = 14 6 1 (14_6_1)
         *
         * Map<String, BigDecimal> itemAndQty = new HashMap();
         * itemAndQty.get(key2) qty: 10
         * */

        Map<String, BigDecimal> itemQtyMap = new HashMap<>();
        for(StockEventItem eventItem : stockEvent.getEventItems()) {
            String batch = eventItem.batchId() != null ? eventItem.batchId().toString() : "";
            String key = eventItem.itemId() + "_" + batch + "_" + stockEvent.getBusinessLocationId();

            itemQtyMap.put(key, eventItem.qty());
        }

        for(StockBalance stock : stockBalanceList) {
            String batch = stock.getBatch() != null ? stock.getBatch().getId().toString() : "";
            String key = stock.getItem().getId() + "_" + batch + "_" + stockEvent.getBusinessLocationId();

            BigDecimal qty = itemQtyMap.get(key);

            if(qty == null) qty = BigDecimal.ZERO;

            stock.addAvailableQty(qty);
        }

        log.info("Updating stock balance start... end ");
    }

    private void createStockBalanceItemList(StockTransactionEvent stockEvent) {

        List<StockBalance> stockBalanceList = new ArrayList<>();
        for(StockEventItem eventItem : stockEvent.getEventItems()) {
            StockBalance stockBalance = StockBalance
                    .builder()
                    .item(new Item(eventItem.itemId()))
                    .businessLocation(new BusinessLocation(stockEvent.getBusinessLocationId()))
                    .batch(eventItem.batchId() != null ? new Batch(eventItem.batchId()): null)
                    .availableQty(eventItem.qty())
                    .pendingQty(BigDecimal.ZERO)
                    .build();

            stockBalanceList.add(stockBalance);
        }

        stockBalanceRepo.saveAll(stockBalanceList);
    }

    /*Two entry points
    GRN submit complete only
    GRN approved when approval required
    * */
    @StockLogging
    @Override
    public void handleStockIn(StockTransactionEvent stockEvent) {

//        List<Long> itemIdList = stockEvent.getEventItems()
//                .stream()
//                .map(i -> i.itemId())
//                .toList();
//
//        List<StockBalance> stockBalanceList = stockBalanceRepo.findAllByBusinessLocationAndItemIdIn(stockEvent.getBusinessLocationId(), itemIdList);
//
//        Map<String, StockBalance>  stockBalanceMap = stockBalanceList
//                .stream()
//                .collect(Collectors.toMap(stock -> {
//                    String batch = stock.getBatch() != null ? stock.getBatch().getId().toString() : "";
//
//                    return stock.getItem().getId() + "_" + batch + "_" + stockEvent.getBusinessLocationId();
//                }, Function.identity()));
//
//        for(StockBalance stockBalance : stockBalanceList) {
//            String batch = stockBalance.getBatch() != null ? stockBalance.getBatch().getId().toString() : "";
//
//            String key = stockBalance.getItem().getId() + "_" + batch + "_" + stockEvent.getBusinessLocationId();
//
//            stockBalanceMap.put(key, stockBalance);
//        }
//
//        List<StockBalance> stocks = new ArrayList<>();
//        for(StockEventItem eventItem : stockEvent.getEventItems()) {
//            String batch = eventItem.batchId() != null ? eventItem.batchId().toString() : "";
//
//            String key = eventItem.itemId() + "_" + batch + "_" + stockEvent.getBusinessLocationId();
//
//            StockBalance stock = stockBalanceMap.get(key);
//            if(stock == null) {
//                stock = StockBalance.builder()
//                        .item(new Item(eventItem.itemId()))
//                        .businessLocation(new BusinessLocation(stockEvent.getBusinessLocationId()))
//                        .batch(eventItem.batchId() != null ? new Batch(eventItem.batchId()): null)
//                        .availableQty(eventItem.qty())
//                        .pendingQty(BigDecimal.ZERO)
//                        .build();
//            }
//            else {
//                stock.addAvailableQty(eventItem.qty());
//            }
//
//            stocks.add(stock);
//        }
//
//        stockBalanceRepo.saveAll(stocks);

        for(StockEventItem eventItem : stockEvent.getEventItems()) {
            StockBalance stock;
            if(eventItem.batchId() != null)
                stock = stockBalanceRepo.findInBatches(eventItem.itemId(), eventItem.batchId(), stockEvent.getBusinessLocationId());
            else
                stock = stockBalanceRepo.findInLocation(eventItem.itemId(), stockEvent.getBusinessLocationId());


            if(stock == null) {
                stock = StockBalance.builder()
                        .item(new Item(eventItem.itemId()))
                        .businessLocation(new BusinessLocation(stockEvent.getBusinessLocationId()))
                        .batch(eventItem.batchId() != null ? new Batch(eventItem.batchId()): null)
                        .availableQty(eventItem.qty())
                        .pendingQty(BigDecimal.ZERO)
                        .build();

                stockBalanceRepo.save(stock);
            }
            else {
                stock.addAvailableQty(eventItem.qty());
            }
        }

    }


    @Override
    public void handleStockPending(StockTransactionEvent stockEvent) {
        for(StockEventItem eventItem : stockEvent.getEventItems()) {
            StockBalance stock;

            if(eventItem.batchId() != null)
                stock = stockBalanceRepo.findInBatches(eventItem.itemId(), eventItem.batchId(), stockEvent.getBusinessLocationId());
            else
                stock = stockBalanceRepo.findInLocation(eventItem.itemId(), stockEvent.getBusinessLocationId());

            if(stock == null)
                throw new DataNotFoundException("Stock balance list not found");

            stock.moveAvailableQtyToPending(eventItem.qty());
        }
    }

    @Override
    public void handleStockPendingRollback(StockTransactionEvent stockEvent) {

        for(StockEventItem eventItem : stockEvent.getEventItems()) {
            StockBalance stock;

            if(eventItem.batchId() != null)
                stock = stockBalanceRepo.findInBatches(eventItem.itemId(), eventItem.batchId(), stockEvent.getBusinessLocationId());
            else
                stock = stockBalanceRepo.findInLocation(eventItem.itemId(), stockEvent.getBusinessLocationId());

            if(stock == null)
                throw new DataNotFoundException("Stock balance list not found");

            stock.movePendingQtyToAvailable(eventItem.qty());
        }
    }

    @Override
    public void handleStockOut(StockTransactionEvent event) {
        for(StockEventItem eventItem : event.getEventItems()) {

            StockBalance stock;

            if(eventItem.batchId() != null)
                stock = stockBalanceRepo.findInBatches(eventItem.itemId(), eventItem.batchId(), event.getBusinessLocationId());
            else
                stock = stockBalanceRepo.findInLocation(eventItem.itemId(), event.getBusinessLocationId());

            if(stock == null)
                throw new DataNotFoundException("Stock balance list not found");

            stock.subtractPendingQty(eventItem.qty());
        }
    }

    @Override
    public void handleStockOutDirect(StockTransactionEvent event) {
        for(StockEventItem eventItem : event.getEventItems()) {
            StockBalance stock;

            if(eventItem.batchId() != null)
                stock = stockBalanceRepo.findInBatches(eventItem.itemId(), eventItem.batchId(), event.getBusinessLocationId());
            else
                stock = stockBalanceRepo.findInLocation(eventItem.itemId(), event.getBusinessLocationId());

            if(stock == null)
                throw new DataNotFoundException("Stock balance list not found");

            stock.subtractAvailableQty(eventItem.qty());
        }
    }


    private boolean stockItemFound(List<StockEventItem> eventItems, long businessLocationId) {
        for(StockEventItem eventItem : eventItems) {
            boolean exist = false;
            if(eventItem.batchId() != null)
                exist = stockBalanceRepo.existsInBatches(eventItem.itemId(), eventItem.batchId(), businessLocationId);
            else
                exist = stockBalanceRepo.existsInLocation(eventItem.itemId(), businessLocationId);

            if(!exist)
                return false;
        }

        return true;

    }

//    private boolean stockItemFound(List<StockEventItem> eventItems, List<StockBalance> stockBalanceList) {
//        return stockBalanceList.isEmpty() || stockBalanceList.size() != eventItems.size(); // one (itemId, businessLocationId) maps to one event item
//    }
}
