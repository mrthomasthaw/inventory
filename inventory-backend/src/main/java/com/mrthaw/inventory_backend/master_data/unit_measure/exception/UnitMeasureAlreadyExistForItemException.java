package com.mrthaw.inventory_backend.master_data.unit_measure.exception;

public class UnitMeasureAlreadyExistForItemException extends RuntimeException {

    public UnitMeasureAlreadyExistForItemException(String msg) {
        super(msg);
    }
}
