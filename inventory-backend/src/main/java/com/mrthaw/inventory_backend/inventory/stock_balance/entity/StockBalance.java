package com.mrthaw.inventory_backend.inventory.stock_balance.entity;

import com.mrthaw.inventory_backend.common.base.AuditingEntity;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;
import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.math.BigDecimal;
import java.security.InvalidParameterException;


@Audited
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Entity
@Table(
        name = "stock_balance",
        uniqueConstraints = {
            @UniqueConstraint(
                    columnNames = {"item_id", "business_location_id", "batch_id"})
        })
public class StockBalance extends AuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(optional = false)
    private Item item;

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne
    private Batch batch;

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(optional = false)
    private BusinessLocation businessLocation;

    @DecimalMin("0")
    @Setter(AccessLevel.NONE)
    private BigDecimal availableQty;

    @DecimalMin("0")
    @Setter(AccessLevel.NONE)
    private BigDecimal pendingQty;


    public void addAvailableQty(BigDecimal qty) {
        if(qty == null) qty = BigDecimal.ZERO;

        this.availableQty = this.availableQty.add(qty);
    }

    public void addPendingQty(BigDecimal qty) {
        if(qty == null) qty = BigDecimal.ZERO;

        this.pendingQty = this.pendingQty.add(qty);
    }

    public void moveAvailableQtyToPending(BigDecimal qty) {
        if(qty == null) throw new InvalidParameterException("qty is invalid");

        this.availableQty = this.availableQty.subtract(qty);

        this.pendingQty = this.pendingQty.add(qty);
    }

    public void movePendingQtyToAvailable(BigDecimal qty) {
        if(qty == null) throw new InvalidParameterException("qty is invalid");

        this.pendingQty = this.pendingQty.subtract(qty);

        this.availableQty = this.availableQty.add(qty);
    }

    public void subtractPendingQty(BigDecimal qty) {
        if(qty == null)
            throw new IllegalArgumentException("Qty is invalid");

        this.pendingQty = this.pendingQty.subtract(qty);
    }

    public void subtractAvailableQty(BigDecimal qty) {
        if(qty == null)
            throw new IllegalArgumentException("Qty is invalid");

        this.availableQty = this.availableQty.subtract(qty);
    }
}
