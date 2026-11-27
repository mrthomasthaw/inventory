package com.mrthaw.inventory_backend.goods_received.repo;

import com.mrthaw.inventory_backend.goods_received.entity.GoodsReceived;
import jakarta.persistence.LockModeType;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;


public interface GoodsReceivedRepo extends JpaRepository<GoodsReceived, Long>, JpaSpecificationExecutor<GoodsReceived> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = "SELECT grn FROM GoodsReceived grn WHERE grn.id = :id")
    Optional<GoodsReceived> findByIdForUpdate(@Param("id") Long id);
}
