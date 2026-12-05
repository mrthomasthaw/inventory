package com.mrthaw.inventory_backend.form.form_approval.approval.jpa_specification;

import com.mrthaw.inventory_backend.common.util.CommonUtils;
import com.mrthaw.inventory_backend.form.form_approval.approval.dto.ApprovalSearchRequestDto;
import com.mrthaw.inventory_backend.form.form_approval.approval.entity.Approval;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class ApprovalSpecification {

    public static Specification<Approval> createSpecification(ApprovalSearchRequestDto searchDto) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if(CommonUtils.isValidString(searchDto.getFormNo()))
                predicates.add(cb.like(root.get("referenceFormNo"), "%" + searchDto.getFormNo() + "%"));

            predicates.add(cb.equal(root.join("approvalReviews").get("approvalUser").get("id"), searchDto.getApproverId()));

            predicates.add(cb.equal(root.get("formType"), searchDto.getFormType()));

            predicates.add(cb.equal(root.get("formSubmitted"), searchDto.isFormSubmitted()));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
