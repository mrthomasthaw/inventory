package com.mrthaw.inventory_backend.form_approval.approval.entity;

import com.mrthaw.inventory_backend.common.entity.AuditingEntity;
import com.mrthaw.inventory_backend.master_data.user_account.entity.UserAccount;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.time.LocalDateTime;


@Audited
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(name = "approval")
@Entity
public class Approval extends AuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne
    private UserAccount approvalUser;

    private Integer approverLevel;

    private String referenceFormNo;

    private Integer approverStatus;

    private LocalDateTime reviewedTime;

    private String remark;

}
