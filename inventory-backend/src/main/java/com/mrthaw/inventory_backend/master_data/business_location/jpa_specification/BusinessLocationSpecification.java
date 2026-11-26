package com.mrthaw.inventory_backend.master_data.business_location.jpa_specification;


import com.mrthaw.inventory_backend.common.util.CommonUtils;
import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;
import com.mrthaw.inventory_backend.master_data.business_location.dto.BusinessLocationSearchRequestDto;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class BusinessLocationSpecification {


    public static Specification<BusinessLocation> createSearchSpecification(BusinessLocationSearchRequestDto searchDto) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if(CommonUtils.isValidString(searchDto.getName()))
                predicates.add(cb.like(root.get("name").as(String.class), "%" + searchDto.getName() + "%"));

            if(CommonUtils.isValidString(searchDto.getCode()))
                predicates.add(cb.like(root.get("code"), "%" + searchDto.getCode() + "%"));

            if(searchDto.getStatus() != null)
                predicates.add(cb.equal(root.get("status"), searchDto.getStatus()));

            if(searchDto.getLocationType() != null)
                predicates.add(cb.equal(root.get("locationType"), searchDto.getLocationType()));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
