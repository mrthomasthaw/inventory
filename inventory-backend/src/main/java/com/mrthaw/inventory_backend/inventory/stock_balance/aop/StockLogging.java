package com.mrthaw.inventory_backend.inventory.stock_balance.aop;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface StockLogging {
}
