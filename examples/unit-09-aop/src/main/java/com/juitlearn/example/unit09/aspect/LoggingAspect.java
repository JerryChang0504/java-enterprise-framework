package com.juitlearn.example.unit09.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * 切面：攔截 service 套件下所有方法，印出「呼叫前／呼叫後／花費時間」，
 * 不用動到 ReportService 本身的程式碼就能加上日誌功能，這就是 AOP 的重點。
 */
@Aspect
@Component
public class LoggingAspect {

    @Around("execution(* com.juitlearn.example.unit09.service..*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        long start = System.currentTimeMillis();
        System.out.println("[AOP] 呼叫前：" + methodName);

        Object result = joinPoint.proceed();

        long cost = System.currentTimeMillis() - start;
        System.out.println("[AOP] 呼叫後：" + methodName + "，花費 " + cost + "ms");
        return result;
    }
}
