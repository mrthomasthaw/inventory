package com.mrthaw.inventory_backend.common.enum_constant;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
@Getter
public enum LocationType {

    WAREHOUSE(1, "Warehouse"), RETAIL_SHOP(2, "Retail Shop");

    int code;
    String desc;

    LocationType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static Optional<LocationType> getByCode(Integer code) {
        if(code == null) return Optional.empty();

        return Arrays.stream(LocationType.values())
                .filter(l -> l.code == code)
                .findFirst();
    }

    public static String getDescByCode(Integer code) {
        if(code == null) return "";

        return getByCode(code)
                .map(LocationType::getDesc)
                .orElse("");
    }
}
