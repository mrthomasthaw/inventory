package com.mrthaw.inventory_backend.purchase.goods_received.entity;

import com.mrthaw.inventory_backend.common.base.AuditingEntity;
import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


@Audited
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class GoodsReceived extends AuditingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String goodsReceivedNo;

    private LocalDate goodsReceivedDate;

    private String referenceFormNo;

    private Integer formStatus;

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne
    private BusinessLocation businessLocation;

    @Version
    private Long version;

    @Builder.Default
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "goodsReceived")
    private List<GoodsReceivedItem> goodsReceivedItems = new ArrayList<>(); // Note this initialization will be skipped if you don't put @Builder.Default resulting in null

    private String remark;

    public void addItem(GoodsReceivedItem item) {
        item.setGoodsReceived(this);

        goodsReceivedItems.add(item);
    }


    public void addAllItems(List<GoodsReceivedItem> itemList) {
        itemList.forEach(this::addItem);
    }

    public void updateAllItems(List<GoodsReceivedItem> itemList) {
        goodsReceivedItems.clear();

        addAllItems(itemList);
    }

    public List<GoodsReceivedItem> getItems() {
        return Collections.unmodifiableList(goodsReceivedItems);
    }
}
