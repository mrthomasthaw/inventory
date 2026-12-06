package com.mrthaw.inventory_backend.master_data.unit_measure.exception.handler;

import com.mrthaw.inventory_backend.common.web.response.ApiResponse;
import com.mrthaw.inventory_backend.master_data.unit_measure.exception.UnitMeasureAlreadyExistForItemException;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Order(value = 1)
@RestControllerAdvice
public class UnitMeasureExceptionHandler {

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(value = UnitMeasureAlreadyExistForItemException.class)
    public ApiResponse<String> handleException(UnitMeasureAlreadyExistForItemException e) {
        return ApiResponse.duplicateDataError();
    }
}

