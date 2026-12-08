package com.mrthaw.inventory_backend.sale.sale_order.entity;

import com.mrthaw.inventory_backend.common.base.AuditingEntity;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;
import com.mrthaw.inventory_backend.master_data.unit.entity.Unit;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.math.BigDecimal;

@Audited
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table
public class SaleOrderItem extends AuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne
    private Item item;

    @ManyToOne(optional = false)
    private SaleOrder saleOrder;

    @DecimalMin(value = "0.01")
    private BigDecimal qty;

    @DecimalMin(value = "1")
    private BigDecimal price;

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne
    private Unit unit;

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne
    private Batch batch;

    @DecimalMin(value = "0.01")
    @Column(nullable = false, scale = 4)
    private BigDecimal totalAmount;

    @Column(nullable = false, scale = 4)
    private BigDecimal issuedQty;

    @Column(nullable = false, scale = 4)
    private BigDecimal discountAmount;

    private String remark;

    private String discountRate;

    public void addIssuedQty(BigDecimal qty) {
        if(issuedQty == null) issuedQty = BigDecimal.ZERO;

        issuedQty = issuedQty.add(qty);
    }

}