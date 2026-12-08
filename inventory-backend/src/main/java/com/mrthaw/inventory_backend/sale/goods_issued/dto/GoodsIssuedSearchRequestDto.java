package com.mrthaw.inventory_backend.sale.goods_issued.dto;


import com.mrthaw.inventory_backend.common.web.request.CommonPageSearchRequestDto;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class GoodsIssuedSearchRequestDto extends CommonPageSearchRequestDto {

    private String referenceFormNo;

    private LocalDate fromDate;

    private LocalDate toDate;

    private String goodsIssuedNo;

    private Integer formStatus;

}
