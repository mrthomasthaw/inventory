package com.mrthaw.inventory_backend.sale.sale_order.entity;

import com.mrthaw.inventory_backend.common.base.BaseEntity;
import com.mrthaw.inventory_backend.common.util.constant.FormStatus;
import com.mrthaw.inventory_backend.master_data.business_location.entity.BusinessLocation;
import com.mrthaw.inventory_backend.master_data.business_partner.entity.BusinessPartner;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Audited
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
public class SaleOrder extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String saleOrderNo;

    private LocalDate saleOrderDate;

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne
    private BusinessPartner customer;

    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne
    private BusinessLocation businessLocation;

    private Integer formStatus;

    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @Builder.Default // This makes the field initialize to default field
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "saleOrder")
    List<SaleOrderItem> saleOrderItems = new ArrayList<>();

    @Column(nullable = false)
    private BigDecimal totalQty;

    @Column(nullable = false)
    private BigDecimal totalAmount;

    @Builder.Default
    @Column(scale = 4)
    private BigDecimal discountAmount =  BigDecimal.ZERO;

    private String remark;

    private String discountRate;


    public void addAllItems(List<SaleOrderItem> items) {
        items.forEach(this::addItem);

        recalculateTotal();
    }

    public void addItem(SaleOrderItem item) {
        item.setSaleOrder(this);
        this.saleOrderItems.add(item);
    }

    public List<SaleOrderItem> getAllItems() {
        return Collections.unmodifiableList(saleOrderItems);
    }


    public void updateAllItems(List<SaleOrderItem> items) {
        this.saleOrderItems.clear();

        addAllItems(items);
    }

    public void recalculateTotal() {
        this.totalQty = this.saleOrderItems.stream()
                .map(SaleOrderItem::getQty)
                .reduce(BigDecimal.ZERO, BigDecimal::add);


        this.discountAmount = this.saleOrderItems.stream()
                .map(SaleOrderItem::getDiscountAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);


        this.totalAmount = this.saleOrderItems
                .stream()
                .map(SaleOrderItem::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .subtract(this.discountAmount);
    }

    public boolean isValidFormStatusToProcess() {
        if(this.formStatus == null) return false;

        //Ready to process, processing
        if(this.formStatus.equals(FormStatus.READY_TO_PROCESS.getCode()))
            return true;

        if(this.formStatus.equals(FormStatus.PROCESSING.getCode()))
            return true;

        return false;
    }

    public void updateAllItemsIssuedQty(Map<Long, BigDecimal> itemQtyMap) {
        for(SaleOrderItem item : saleOrderItems) {
            BigDecimal qtyToAdd = itemQtyMap.get(item.getItem().getId());

            if(qtyToAdd == null) continue;

            item.addIssuedQty(qtyToAdd);
        }
    }

    public boolean hasRemainingQty() {

        for(SaleOrderItem item : saleOrderItems) {
           BigDecimal qty = item.getQty() == null ? BigDecimal.ZERO : item.getQty();
           BigDecimal issuedQty = item.getIssuedQty() == null ? BigDecimal.ZERO : item.getIssuedQty();

           if(qty.subtract(issuedQty).compareTo(BigDecimal.ZERO) > 0) { // if there is no remaining qty
               return true;
           }
        }
        //remainingQty = qty - issued

        return false;
    }
}
