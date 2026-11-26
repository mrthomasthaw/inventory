package com.mrthaw.inventory_backend.inventory.stock_balance.entity;

import com.mrthaw.inventory_backend.common.entity.BaseEntity;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;
import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;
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

    @ManyToOne(fetch = FetchType.LAZY)
    private Batch batch;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private BusinessLocation businessLocation;

    @DecimalMin("0")
    @Setter(AccessLevel.NONE)
    private BigDecimal availableQty;

    @DecimalMin("0")
    @Setter(AccessLevel.NONE)
    private BigDecimal pendingQty;

    //Need to intercept the method with AOP
    public void addAvailableQty(BigDecimal qty) {
        if(qty == null) qty = BigDecimal.ZERO;

        this.availableQty = this.availableQty.add(qty);
    }

    //Need to intercept the method with AOP
    public void addPendingQty(BigDecimal qty) {
        if(qty == null) qty = BigDecimal.ZERO;

        this.pendingQty = this.pendingQty.add(qty);
    }
}
