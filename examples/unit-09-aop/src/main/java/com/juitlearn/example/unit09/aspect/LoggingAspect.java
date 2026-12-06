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

    /**
     * 環繞通知：在目標方法執行前後印出日誌，並計算執行花費的時間。
     * Pointcut 鎖定 {@code com.juitlearn.example.unit09.service} 套件下的所有方法。
     *
     * @param joinPoint AspectJ 提供的連接點，可取得方法簽章並呼叫 {@code proceed()} 執行原方法
     * @return 原方法的回傳值（環繞通知必須自己呼叫並回傳 proceed() 的結果）
     * @throws Throwable 原方法執行時拋出的任何例外，會原封不動往外拋
     */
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
