package com.mrthaw.inventory_backend.inventory.stock_balance.jpa_specification;

import com.mrthaw.inventory_backend.common.util.CommonUtils;
import com.mrthaw.inventory_backend.inventory.stock_balance.dto.StockBalanceSearchRequestDto;
import com.mrthaw.inventory_backend.inventory.stock_balance.entity.StockBalance;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class StockBalanceSpecification {

    public static Specification<StockBalance> createSearchSpecification(StockBalanceSearchRequestDto searchDto) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if(CommonUtils.isValidString(searchDto.getItemCode()))
                predicates.add(cb.like(root.get("item").get("itemCode"), "%" + searchDto.getItemCode() + "%"));

            if(CommonUtils.isValidString(searchDto.getItemName()))
                predicates.add(cb.like(root.get("item").get("itemName"), "%" + searchDto.getItemName() + "%"));

            if(searchDto.getBusinessLocationId() != null)
                predicates.add(cb.equal(root.get("businessLocation").get("id"), searchDto.getBusinessLocationId()));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
