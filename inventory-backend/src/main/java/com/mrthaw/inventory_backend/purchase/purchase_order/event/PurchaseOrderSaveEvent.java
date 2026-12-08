package com.mrthaw.inventory_backend.purchase.purchase_order.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Map;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class PurchaseOrderSaveEvent {

    private Long formId;
    private String formNo;
    private Map<Long, Integer> approversAndLevels;
    private Map<String, Object> entityAttributes;
    private Integer formType;
}
