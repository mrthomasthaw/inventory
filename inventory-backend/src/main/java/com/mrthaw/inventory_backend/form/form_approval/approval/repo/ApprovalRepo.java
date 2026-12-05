package com.mrthaw.inventory_backend.form.form_approval.approval.repo;

import com.mrthaw.inventory_backend.form.form_approval.approval.entity.Approval;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.List;
import java.util.Optional;

public interface ApprovalRepo extends JpaRepository<Approval, Long>, JpaSpecificationExecutor<Approval> {

//    Optional<Approval> findByReferenceFormNo(String formNo);

//    void deleteAllByReferenceFormNo(String formNo);
//
//    List<Approval> findAllByReferenceFormNo(String formNo);

//    @Query(value = "SELECT a FROM Approval a WHERE a.referenceFormId = :formId AND a.formType = :formType ")
//    List<Approval> findAllSelectedApproval(@Param("formId") Long referenceFormId, @Param("formType") Integer formType);

//    void deleteAllByReferenceFormIdAndFormType(Long formId, int formType);

    Optional<Approval> findByReferenceFormIdAndFormType(Long formId, int formType);

    @Query(value = "SELECT a FROM Approval a WHERE a.referenceFormId = :formId AND a.formType = :formType ")
    Optional<Approval> findBySelectedApproval(@Param("formId") Long referenceFormId, @Param("formType") Integer formType);

    @EntityGraph(attributePaths = "approvalReviews")
    @Query(value = "SELECT a FROM Approval a JOIN a.approvalReviews ar WHERE ar.approvalUser.id = :approverId AND a.formType = :formType")
    List<Approval> findAlByApproverId(@Param("approverId") Long approverId, @Param("formType") Integer formType);

    @EntityGraph(attributePaths = "approvalReviews")
    @Override
    Page<Approval> findAll(Specification<Approval> spec, Pageable pageable);
}
