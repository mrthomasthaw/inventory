package com.mrthaw.inventory_backend.inventory.stock_balance.service;

import com.mrthaw.inventory_backend.common.exception.DataNotFoundException;
import com.mrthaw.inventory_backend.common.util.PageResult;
import com.mrthaw.inventory_backend.goods_received.event.GoodsReceivedEventItem;
import com.mrthaw.inventory_backend.inventory.stock_balance.aop.TestAnn;
import com.mrthaw.inventory_backend.inventory.stock_balance.dto.StockBalanceResponseDto;
import com.mrthaw.inventory_backend.inventory.stock_balance.dto.StockBalanceSearchRequestDto;
import com.mrthaw.inventory_backend.inventory.stock_balance.entity.StockBalance;
import com.mrthaw.inventory_backend.inventory.stock_balance.jpa_specification.StockBalanceSpecification;
import com.mrthaw.inventory_backend.inventory.stock_balance.repo.StockBalanceRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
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

    /*Two entry points
    GRN submit complete only
    GRN approved when approval required
    * */
    //@TestAnn
    @Override
    public void updateStockBalanceAvailableQty(Long businessLocationId, List<GoodsReceivedEventItem> eventItems) {

        log.info("Updating stock balance start...");
        List<Long> itemIdList = eventItems.stream()
                        .map(GoodsReceivedEventItem::itemId)
                        .toList();

        List<StockBalance> stockBalanceList = stockBalanceRepo.findAllByBusinessLocationAndItemIdIn(businessLocationId, itemIdList);

        if(stockBalanceList.isEmpty())
            throw new DataNotFoundException("StockBalance list not found");

        Map<Long, BigDecimal> itemQtyMap = eventItems
                .stream()
                .collect(Collectors.toMap(GoodsReceivedEventItem::itemId, GoodsReceivedEventItem::qty));

        for(StockBalance stockBalance : stockBalanceList) {
            BigDecimal qty = itemQtyMap.get(stockBalance.getItem().getId());

            if(qty == null) {
                throw new DataNotFoundException("Specific item not found");
            }

            stockBalance.addAvailableQty(qty);
        }


        log.info("Updating stock balance start... end ");
    }
}
