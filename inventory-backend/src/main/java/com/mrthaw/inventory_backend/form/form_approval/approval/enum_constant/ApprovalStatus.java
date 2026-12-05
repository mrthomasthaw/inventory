package com.mrthaw.inventory_backend.form.form_approval.approval.enum_constant;

import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

@Getter
public enum ApprovalStatus {

    APPROVED(1, "Approved"), REJECTED(2, "Rejected");

    int code;
    String desc;

    ApprovalStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static Optional<ApprovalStatus> getByCode(Integer code) {
        if(code == null) return Optional.empty();

        return Arrays.stream(ApprovalStatus.values())
                .filter(a -> code.equals(a.code))
                .findFirst();
    }
}
