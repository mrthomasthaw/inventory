package com.mrthaw.inventory_backend.form.form_approval.approval.entity;

import com.mrthaw.inventory_backend.common.base.AuditingEntity;
import com.mrthaw.inventory_backend.form.form_approval.approval.enum_constant.ApprovalStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.envers.Audited;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;


@Audited
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(name = "approval", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"reference_form_Id", "form_type"})
})
@Entity
public class Approval extends AuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String referenceFormNo;

    private Long referenceFormId; // in case of saving forms with draft state

    private Integer formType; // in case of saving forms with draft state

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> referenceEntity;

    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    @Builder.Default
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "approval")
    List<ApprovalReview> approvalReviews = new ArrayList<>();

    private String currentApprovalStatus;

    private boolean formSubmitted;

    void addApprovalReview(ApprovalReview approvalReview) {
        approvalReview.setApproval(this);

        approvalReviews.add(approvalReview);
    }

    public List<ApprovalReview> getApprovalReviews() {
        return Collections.unmodifiableList(approvalReviews);
    }

    public void addAllApprovalReviews(List<ApprovalReview> reviewList) {
        reviewList.forEach(this::addApprovalReview);
    }

    public void removeAllApprovalReviews() {
        approvalReviews.clear();
    }

    public void updateCurrentApprovalStatus() {
        int currentApprovalStatus = -1;
        int currentLevel = -1;

        List<ApprovalReview> reviews = approvalReviews.stream()
                .sorted((a, b) -> a.getApproverLevel().compareTo(b.getApproverLevel())) // level asc
                .toList();


        for(ApprovalReview approvalReview : reviews) {
            if(approvalReview.getApproverStatus() == null)
                break;

            currentApprovalStatus = approvalReview.getApproverStatus();
            currentLevel = approvalReview.getApproverLevel();
        }

        String approvalStatus = ApprovalStatus.getByCode(currentApprovalStatus)
                .map(ApprovalStatus::getDesc)
                .orElse("");

        this.currentApprovalStatus = currentLevel + " Level " + approvalStatus;
    }

    public boolean hasNextApproval(Long currentApproverId, Integer currentApproverLevel) {

        for(ApprovalReview review : approvalReviews) {
            if(review.getApprovalUser().getId().equals(currentApproverId))
                continue;

            if(currentApproverLevel < review.getApproverLevel()) {
                // has next level approval
                return true;
            }
        }

        return false;
    }
}
