package com.mrthaw.inventory_backend.form.form_approval.approval_permission.entity;

import com.mrthaw.inventory_backend.common.base.AuditingEntity;
import com.mrthaw.inventory_backend.master_data.user_account.entity.UserAccount;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Entity
public class ApproverPermission extends AuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private UserAccount approver;

    private Integer level;

    private Integer formType;
}
