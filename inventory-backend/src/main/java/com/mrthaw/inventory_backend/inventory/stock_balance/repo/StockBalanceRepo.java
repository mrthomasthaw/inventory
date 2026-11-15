package com.mrthaw.inventory_backend.inventory.stock_balance.repo;

import com.mrthaw.inventory_backend.inventory.stock_balance.entity.StockBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StockBalanceRepo extends JpaRepository<StockBalance, Long>, JpaSpecificationExecutor<StockBalance> {
}
