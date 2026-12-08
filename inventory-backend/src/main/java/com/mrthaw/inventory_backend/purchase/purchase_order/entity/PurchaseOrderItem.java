package com.mrthaw.inventory_backend.purchase.purchase_order.entity;

import com.mrthaw.inventory_backend.common.base.AuditingEntity;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;
import com.mrthaw.inventory_backend.master_data.unit.entity.Unit;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.math.BigDecimal;

@Audited
@Table(check = {
        @CheckConstraint(constraint = "price >= 1"),
        @CheckConstraint(constraint = "qty >= 0.01"),
        @CheckConstraint(constraint = "received_qty >= 0")
})
@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrderItem extends AuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne
    private Item item;

    @ManyToOne
    private PurchaseOrder purchaseOrder;

    @Column(nullable = false, scale = 4)
    @DecimalMin(value = "1")
    private BigDecimal price;

    @Column(nullable = false, scale = 4)
    @DecimalMin(value = "0.01")
    private BigDecimal qty;

    @Column(nullable = false, scale = 4)
    @DecimalMin(value = "0.01")
    private BigDecimal totalAmount;

    @Column(nullable = false, scale = 4)
    private BigDecimal receivedQty;

    @Column(nullable = false, scale = 4)
    private BigDecimal discountAmount;

    private String discountRate;

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(optional = false)
    private Unit unit;

    private String remark;

    //Only the same package class can access
    void addReceivedQty(BigDecimal qty) {
        if(receivedQty == null) receivedQty = BigDecimal.ZERO;

        receivedQty = receivedQty.add(qty);
    }

    void setPurchaseOrder(PurchaseOrder purchaseOrder) {
        this.purchaseOrder = purchaseOrder;
    }
}
