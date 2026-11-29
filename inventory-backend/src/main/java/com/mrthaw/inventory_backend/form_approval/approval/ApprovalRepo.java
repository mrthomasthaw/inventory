package com.mrthaw.inventory_backend.form_approval.approval;

import com.mrthaw.inventory_backend.form_approval.approval.entity.Approval;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.Optional;

public interface ApprovalRepo extends JpaRepository<Approval, Long> {

    Optional<Approval> findByReferenceFormNo(String formNo);

    void deleteAllByReferenceFormNo(String formNo);
}
