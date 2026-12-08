package com.mrthaw.inventory_backend.inventory.stock_balance.enum_constant;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.websocket.CloseReason;
import lombok.Getter;
import org.springframework.stereotype.Component;

import javax.crypto.spec.OAEPParameterSpec;
import java.util.Arrays;
import java.util.Optional;

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
@Getter
public enum StockTransactionType {

    TRANSACTION_IN(1, "Transaction In"),
    TRANSACTION_OUT(2, "Transaction Out"), // subtract from pending
    TRANSACTION_PENDING(3, "Transaction Pending"),
    TRANSACTION_PENDING_ROLLBACK(4, "Transaction Pending Rollback"),
    TRANSACTION_OUT_DIRECT(5, "Transaction Out Direct"); // subtract directly from available

    int code;
    String desc;

    StockTransactionType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static Optional<StockTransactionType> getByCode(Integer code) {
        if (code == null) return Optional.empty();

        return Arrays.stream(StockTransactionType.values())
                .filter(s -> code.equals(s.getCode()))
                .findFirst();
    }
}
