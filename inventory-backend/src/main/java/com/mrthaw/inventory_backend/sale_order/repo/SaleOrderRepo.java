package com.mrthaw.inventory_backend.sale_order.repo;

import com.mrthaw.inventory_backend.sale_order.dto.SaleOrderResponseDto;
import com.mrthaw.inventory_backend.sale_order.entity.SaleOrder;
import jakarta.persistence.LockModeType;
import org.hibernate.LockMode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.Optional;

public interface SaleOrderRepo extends JpaRepository<SaleOrder, Long>, JpaSpecificationExecutor<SaleOrder> {

    Optional<SaleOrder> findBySaleOrderNo(String formNo, LockMode lockMode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(value = "SELECT s FROM SaleOrder s WHERE s.id = :saleOrderId")
    Optional<SaleOrder> findByIdForUpdate(@Param("saleOrderId") Long saleOrderId);
}
