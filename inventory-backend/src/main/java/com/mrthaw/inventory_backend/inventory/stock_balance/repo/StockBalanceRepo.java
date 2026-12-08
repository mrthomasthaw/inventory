package com.mrthaw.inventory_backend.inventory.stock_balance.repo;

import com.mrthaw.inventory_backend.inventory.stock_balance.entity.StockBalance;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;
import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface StockBalanceRepo extends JpaRepository<StockBalance, Long>, JpaSpecificationExecutor<StockBalance> {


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = "SELECT s FROM StockBalance s WHERE s.businessLocation.id = :locationId AND s.item.id IN (:itemIds)")
    List<StockBalance> findAllByBusinessLocationAndItemIdIn(@Param("locationId") Long businessLocationId, @Param("itemIds") List<Long> itemIds);


    @Query(value = "SELECT COUNT(s.id) > 0 From StockBalance s WHERE s.item.id = :itemId AND s.batch.id = :batchId AND s.businessLocation.id = :locationId")
    boolean existsInBatches(@Param("itemId") long itemId, @Param("batchId") long batchId, @Param("locationId") long businessLocationId);


    @Query(value = "SELECT COUNT(s.id) > 0 From StockBalance s WHERE s.item.id = :itemId AND s.businessLocation.id = :locationId")
    boolean existsInLocation(@Param("itemId") long itemId,  @Param("locationId") long businessLocationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = "SELECT s From StockBalance s WHERE s.item.id = :itemId AND s.batch.id = :batchId AND s.businessLocation.id = :locationId")
    StockBalance findInBatches(@Param("itemId") long itemId, @Param("batchId") long batchId, @Param("locationId") long businessLocationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = "SELECT s From StockBalance s WHERE s.item.id = :itemId AND s.businessLocation.id = :locationId")
    StockBalance findInLocation(@Param("itemId") long itemId,  @Param("locationId") long businessLocationId);

    
}
