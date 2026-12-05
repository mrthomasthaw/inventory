package com.mrthaw.inventory_backend.common.util;

import com.mrthaw.inventory_backend.form.form_approval.approval.exception.ApprovalException;
import org.jspecify.annotations.NonNull;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class CommonUtils {

    public static boolean isValidString(String val) {
        return val != null && ! val.isBlank();
    }

    public static @NonNull List<String> convertToErrorList(MethodArgumentNotValidException er) {
        return er.getBindingResult().getFieldErrors()
                .stream().map(DefaultMessageSourceResolvable::getDefaultMessage)
                .toList();
    }

    public static boolean isPositiveInt(Integer code) {
        return code != null && code > 0;
    }

    public static boolean isValidList(List itemList) {
        return  itemList != null && ! itemList.isEmpty();
    }

    public static BigDecimal parseDiscount(BigDecimal baseAmount, String discountRate) {
        if(! isValidString(discountRate))
            return BigDecimal.ZERO;

        BigDecimal discountAmount;
        if(discountRate.endsWith("%")) {
            discountAmount = new BigDecimal(discountRate.substring(0, discountRate.length() - 1));

            discountAmount = baseAmount.multiply(discountAmount.divide(BigDecimal.valueOf(100),
                    4, RoundingMode.HALF_UP));
        }
        else {
            discountAmount = new BigDecimal(discountRate);
        }

        if(discountAmount.compareTo(baseAmount) > 0)
            return baseAmount;

        return discountAmount;
    }

    public static String getMessage(ApprovalException er) {
        return er.getMessage();
    }
}
