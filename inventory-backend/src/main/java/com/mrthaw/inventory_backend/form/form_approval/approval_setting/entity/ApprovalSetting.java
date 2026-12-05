package com.mrthaw.inventory_backend.form.form_approval.approval_setting.entity;

import com.mrthaw.inventory_backend.common.base.AuditingEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Table(name = "approval_setting")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Entity
public class ApprovalSetting extends AuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer formType;

    private boolean approvalRequired;

    private Integer numOfRequiredApprovers;
}
