package com.mrthaw.inventory_backend.common.enum_constant;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mrthaw.inventory_backend.common.util.CommonUtils;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
@Getter
public enum FormStatus {

    PENDING_APPROVAL(83, "Pending Approval"),
    READY_TO_PROCESS(1, "Ready To Process"), // when the form is approved if approval requires
    PROCESSING(2, "Processing"), // when the form is being processed with related documents such as goods receipt for purchase order, goods issued for sale order
    COMPLETE(3, "Complete"),
    CANCEL(4, "Cancel"),
    DRAFT(21, "Draft"),
    REJECT(8, "Reject"),;


    int code;

    String desc;

    FormStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static Optional<FormStatus> getByCode(Integer code) {

        if(code == null) return Optional.empty();

        return Arrays.stream(FormStatus.values())
                .filter(formStatus -> formStatus.code == code)
                .findFirst();
    }

    public static String getDescByCode(int code) {
        return Arrays.stream(FormStatus.values())
                .filter(formStatus -> formStatus.code == code)
                .map(formStatus -> formStatus.desc)
                .findFirst()
                .orElse(null);
    }
}
