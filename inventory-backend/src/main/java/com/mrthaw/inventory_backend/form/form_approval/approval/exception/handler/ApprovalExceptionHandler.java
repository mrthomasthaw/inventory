package com.mrthaw.inventory_backend.form.form_approval.approval.exception.handler;

import com.mrthaw.inventory_backend.common.web.constant.ApiResponseCode;
import com.mrthaw.inventory_backend.common.web.response.ApiResponse;
import com.mrthaw.inventory_backend.form.form_approval.approval.exception.ApprovalException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Order(value = 1)
@RestControllerAdvice
public class ApprovalExceptionHandler {

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(ApprovalException.class)
    public ApiResponse<String> handleException(ApprovalException er) {
        return ApiResponse.error(ApiResponseCode.APPROVAL_ERROR.getCode(), ApiResponseCode.APPROVAL_ERROR.getDesc(), er.getMessage());
    }

}
