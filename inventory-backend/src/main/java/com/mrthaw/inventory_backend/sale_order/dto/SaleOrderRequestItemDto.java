package com.mrthaw.inventory_backend.sale_order.dto;

import com.mrthaw.inventory_backend.common.dto.CommonItemListRequestDto;
import com.mrthaw.inventory_backend.master_data.batch.entity.Batch;
import com.mrthaw.inventory_backend.master_data.item.entity.Item;
import com.mrthaw.inventory_backend.master_data.unit.entity.Unit;
import com.mrthaw.inventory_backend.sale_order.entity.SaleOrderItem;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;


@SuperBuilder
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class SaleOrderRequestItemDto extends CommonItemListRequestDto {

    private Long id;

    @DecimalMin(value = "0.01")
    private BigDecimal price;

    @DecimalMin(value = "0.01")
    private BigDecimal totalAmount;

    private BigDecimal remainingQty;

    private Long unitId;

    private Long batchId;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;

    private String remark;

}
