package com.mrthaw.inventory_backend.master_data.unit_measure.repo;

import com.mrthaw.inventory_backend.master_data.unit_measure.entity.UnitMeasure;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UnitMeasureRepo extends JpaRepository<UnitMeasure, Long> {

    void deleteAllByItemId(Long itemId);

    boolean existsByItemIdAndUnitId(Long itemId, Long unitId);

    boolean existsByItemIdAndUnitIdAndIdNot(Long itemId, Long unitId, Long id);

    Page<UnitMeasure> findAllByItemId(Long itemId, Pageable pageable);
}
