package com.mrthaw.inventory_backend.inventory.stock_history.entity;

import com.mrthaw.inventory_backend.common.entity.AuditingEntity;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;
import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockHistory extends AuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String formNo;

    @Column(nullable = false)
    private Integer transactionType;

    @ManyToOne(optional = false)
    private Item item;

    @ManyToOne
    private Batch batch;

    @ManyToOne(optional = false)
    private BusinessLocation businessLocation;

    @Column(nullable = false)
    private BigDecimal qty;
}
