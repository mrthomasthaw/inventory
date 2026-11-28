package com.mrthaw.inventory_backend.approval;

import com.mrthaw.inventory_backend.common.entity.AuditingEntity;
import com.mrthaw.inventory_backend.master_data.user_account.entity.UserAccount;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Table(name = "approval")
@Entity
public class Approval extends AuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private UserAccount approvalUser;

    private Integer approverLevel;

    private String referenceFormNo;

    private Integer approverStatus;

    private LocalDateTime reviewedTime;

}
