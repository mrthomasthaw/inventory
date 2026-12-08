package com.mrthaw.inventory_backend.purchase.goods_received.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class GoodsReceivedSubmittedEvent {

    private Long goodsReceivedId;

    private String referenceFormNo;

    private String goodsReceivedNo;

    private LocalDate goodsReceivedDate;

    private List<GoodsReceivedEventItem> itemList;

    private Integer grnFormStatus;

    private Long businessLocationId;

    private int transactionType;

    private Map<Long, Integer> approversAndLevels;

    private boolean formSubmitted;

    private LocalDateTime createdTime;
}
