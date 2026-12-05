package com.mrthaw.inventory_backend.form.form_approval.approval.entity;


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
@Entity
public class ApprovalReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne
    private UserAccount approvalUser;

    private Integer approverLevel;

    private Integer approverStatus;

    private LocalDateTime reviewedTime;

    private String remark;

    @ManyToOne
    private Approval approval;

    void setApproval(Approval approval) {
        this.approval = approval;
    }
}
