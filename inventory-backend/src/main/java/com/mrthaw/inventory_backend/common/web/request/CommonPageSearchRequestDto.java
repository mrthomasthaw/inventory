package com.mrthaw.inventory_backend.common.web.request;

import lombok.Getter;

@Getter
public class CommonPageSearchRequestDto {

    private int page = 0;

    private int pageSize = 10;
}
