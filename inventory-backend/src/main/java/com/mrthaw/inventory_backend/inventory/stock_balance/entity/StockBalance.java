package com.mrthaw.inventory_backend.inventory.stock_balance.entity;

import com.mrthaw.inventory_backend.common.entity.BaseEntity;
import com.mrthaw.inventory_backend.inventory.business_location.entity.BusinessLocation;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Entity
@Table(
        name = "stock_balance",
        uniqueConstraints = {
            @UniqueConstraint(
                    columnNames = {"item_id", "business_location_id"})
        })
public class StockBalance extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Item item;

    @ManyToOne(optional = false)
    private BusinessLocation businessLocation;

    @DecimalMin("0")
    private BigDecimal availableQty;

    @DecimalMin("0")
    private BigDecimal pendingQty;
}
