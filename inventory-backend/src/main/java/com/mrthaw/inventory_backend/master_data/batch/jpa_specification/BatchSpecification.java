package com.mrthaw.inventory_backend.master_data.batch.jpa_specification;

import com.mrthaw.inventory_backend.common.util.CommonUtils;
import com.mrthaw.inventory_backend.master_data.batch.dto.BatchSearchRequestDto;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Example;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class BatchSpecification {


    public static Specification<Batch> createSearchSpecification(BatchSearchRequestDto searchRequestDto) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if(CommonUtils.isValidString(searchRequestDto.getBatchNo()))
                predicates.add(cb.like(root.get("batchNo"), "%" + searchRequestDto.getBatchNo() + "%"));

            if(searchRequestDto.getItemId() != null)
                predicates.add(cb.equal(root.get("item").get("id"), searchRequestDto.getItemId()));

            if(searchRequestDto.getFromExpiryDate() != null)
                predicates.add(cb.greaterThanOrEqualTo(root.get("expiryDate"), searchRequestDto.getFromExpiryDate()));

            if(searchRequestDto.getToExpiryDate() != null)
                predicates.add(cb.lessThanOrEqualTo(root.get("expiryDate"), searchRequestDto.getToExpiryDate()));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
