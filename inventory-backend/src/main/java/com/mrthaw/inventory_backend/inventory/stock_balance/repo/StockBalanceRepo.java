package com.mrthaw.inventory_backend.inventory.stock_balance.repo;

import com.mrthaw.inventory_backend.inventory.stock_balance.entity.StockBalance;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;
import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StockBalanceRepo extends JpaRepository<StockBalance, Long>, JpaSpecificationExecutor<StockBalance> {


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = "SELECT s FROM StockBalance s WHERE s.businessLocation.id = :locationId AND s.item.id IN (:itemIds)")
    List<StockBalance> findAllByBusinessLocationAndItemIdIn(@Param("locationId") Long businessLocationId, @Param("itemIds") List<Long> itemIds);


}
