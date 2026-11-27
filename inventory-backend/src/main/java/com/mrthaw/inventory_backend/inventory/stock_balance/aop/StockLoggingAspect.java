package com.mrthaw.inventory_backend.inventory.stock_balance.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class StockLoggingAspect {

    public StockLoggingAspect() {
        System.out.println("hello....");
    }

    @Pointcut("@annotation(com.mrthaw.inventory_backend.inventory.stock_balance.aop.TestAnn)")
    public void run() {
        System.out.println("stock_balance execution");
    }

    @Before("@annotation(com.mrthaw.inventory_backend.inventory.stock_balance.aop.TestAnn)")
    public void beforeMethod(JoinPoint joinPoint) {
        System.out.println("you .....");


    }
}
