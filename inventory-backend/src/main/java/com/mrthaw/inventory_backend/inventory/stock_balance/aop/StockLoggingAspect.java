package com.mrthaw.inventory_backend.inventory.stock_balance.aop;

import com.mrthaw.inventory_backend.common.util.TraceHelperUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

@Slf4j
@Aspect
@Component
public class StockLoggingAspect {

    public StockLoggingAspect() {
        System.out.println("hello....");
    }

    @Pointcut("execution(@com.mrthaw.inventory_backend.inventory.stock_balance.aop.StockLogging * *(..))")
    public void run() {

    }

    @Before("run()")
    public void beforeMethod(JoinPoint joinPoint) {
        log.info("Updating stock qty... log {}, {}", joinPoint.getSignature().getName(),
                TraceHelperUtils.getTracesInString(Arrays.asList(Thread.currentThread().getStackTrace())));
    }
}
