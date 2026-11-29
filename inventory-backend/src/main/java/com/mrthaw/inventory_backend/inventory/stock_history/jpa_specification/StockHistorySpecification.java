package com.mrthaw.inventory_backend.inventory.stock_history.jpa_specification;

import com.mrthaw.inventory_backend.common.util.CommonUtils;
import com.mrthaw.inventory_backend.inventory.stock_history.dto.StockHistorySearchRequestDto;
import com.mrthaw.inventory_backend.inventory.stock_history.entity.StockHistory;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class StockHistorySpecification {

    public static Specification<StockHistory> createSpecification(StockHistorySearchRequestDto searchDto) {
        return (root, query, cb) -> {
          List<Predicate> predicates = new ArrayList<>();

          if(CommonUtils.isValidString(searchDto.getFormNo()))
              predicates.add(cb.like(root.get("formNo"), "%" + searchDto.getFormNo() + "%"));

          if(CommonUtils.isValidString(searchDto.getItemCode()))
              predicates.add(cb.like(root.get("item").get("itemCode"), "%" + searchDto.getItemCode() + "%"));

          if(searchDto.getBusinessLocationId() != null)
              predicates.add(cb.equal(root.get("businessLocation").get("id"), searchDto.getBusinessLocationId()));

          if(searchDto.getTransactionType() != null)
              predicates.add(cb.equal(root.get("transactionType"), searchDto.getTransactionType()));

          return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
