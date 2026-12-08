package com.mrthaw.inventory_backend.sale.goods_issued.dto;

import com.mrthaw.inventory_backend.common.validator.UniqueItemList;
import com.mrthaw.inventory_backend.form.form_approval.approval.api.FormApprovalBasedRequestDto;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
public class GoodsIssuedUpdateRequestDto extends FormApprovalBasedRequestDto {

    @NotNull(message = "Id is required")
    private Long id;

    private String referenceFormNo;

    private String remark;

    private LocalDate goodsIssuedDate;

    private Long businessLocationId;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;

    @UniqueItemList(message = "Duplicate item list")
    private List<GoodsIssuedItemRequestDto> itemList;

    private Long saleOrderId;
}
