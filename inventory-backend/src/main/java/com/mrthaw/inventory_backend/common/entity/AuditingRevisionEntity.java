package com.mrthaw.inventory_backend.common.entity;

import com.mrthaw.inventory_backend.common.entity_listener.AuditingRevisionEntityListener;
import jakarta.persistence.*;
import lombok.Setter;
import org.hibernate.envers.RevisionEntity;
import org.hibernate.envers.RevisionNumber;
import org.hibernate.envers.RevisionTimestamp;


@Setter
@Entity
@RevisionEntity(AuditingRevisionEntityListener.class)
public class AuditingRevisionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @RevisionNumber
    private Long id;

    @RevisionTimestamp
    private long timestamp;

    @Column(nullable = false)
    private String updatedBy;

    @Column(nullable = false, columnDefinition = "Text")
    private String trace;
}
