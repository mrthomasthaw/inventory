package com.mrthaw.inventory_backend.sale.goods_issued.repo;

import com.mrthaw.inventory_backend.sale.goods_issued.entity.GoodsIssued;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;


public interface GoodsIssuedRepo extends JpaRepository<GoodsIssued, Long>, JpaSpecificationExecutor<GoodsIssued> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT gi FROM GoodsIssued gi WHERE gi.id = :id")
    Optional<GoodsIssued> findByIdForUpdate(@Param("id") Long id);
}
