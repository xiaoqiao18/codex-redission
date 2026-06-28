package com.example.redissonlockdemo.demo.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(1)
public class Aop1Configuration {

    @Pointcut("execution(* com.example.redissonlockdemo.demo.aop..*(..))")
    public void beanPointCut() {}

    @Before("beanPointCut()")
    public void before() {
        System.out.println("Before 1");
    }

    @Around("beanPointCut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        System.out.println("Around Before 1");
        Object result = joinPoint.proceed();
        System.out.println("Around After 1");
        return result;
    }

    @After("beanPointCut()")
    public void after() {
        System.out.println("After 1");
    }

    @AfterReturning("beanPointCut()")
    public void afterReturning() {
        System.out.println("AfterReturning 1");
    }

    @AfterThrowing("beanPointCut()")
    public void afterThrowing() {
        System.out.println("AfterThrowing 1");
    }
}
