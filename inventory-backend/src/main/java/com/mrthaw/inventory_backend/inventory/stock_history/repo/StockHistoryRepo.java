package com.mrthaw.inventory_backend.inventory.stock_history.repo;

import com.mrthaw.inventory_backend.inventory.stock_history.entity.StockHistory;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StockHistoryRepo extends JpaRepository<StockHistory, Long>, JpaSpecificationExecutor<StockHistory> {

    @Override
    @EntityGraph(attributePaths = {"item", "businessLocation", "batch"})
    Page<StockHistory> findAll(Specification<StockHistory> spec, Pageable pageable);
}
