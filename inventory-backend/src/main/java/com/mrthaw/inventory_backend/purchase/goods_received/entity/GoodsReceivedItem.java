package com.mrthaw.inventory_backend.purchase.goods_received.entity;

import com.mrthaw.inventory_backend.common.base.AuditingEntity;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.math.BigDecimal;


@Audited
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class GoodsReceivedItem extends AuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne
    private Item item;

    @ManyToOne
    private GoodsReceived goodsReceived;

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne
    private Batch batch;

    @DecimalMin(value = "0.01")
    private BigDecimal qty;

    private String remark;


    void setGoodsReceived(GoodsReceived goodsReceived) {
        this.goodsReceived = goodsReceived;
    }
}
