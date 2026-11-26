package com.mrthaw.inventory_backend.master_data.business_location.repo;

import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface BusinessLocationRepo extends JpaRepository<BusinessLocation, Long>, JpaSpecificationExecutor<BusinessLocation> {
}
