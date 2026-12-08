package com.mrthaw.inventory_backend.purchase.goods_received.dto;


import com.mrthaw.inventory_backend.form.form_approval.approval.api.FormApprovalBasedRequestDto;
import com.mrthaw.inventory_backend.common.validator.UniqueItemList;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


@Getter
public class GoodsReceivedCreateRequestDto extends FormApprovalBasedRequestDto {

    @NotNull(message = "Goods Received Date is required")
    private LocalDate goodsReceivedDate;

    private String purchaseOrderNo;

    @NotNull(message = "Business location is required")
    private Long businessLocationId;

    private String remark;


    @Valid
    @NotEmpty(message = "Goods Received List is required")
    @UniqueItemList
    private List<GoodsReceivedItemRequestDto> itemList = new ArrayList<>();
}
