package com.example.managementmusicapp.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {
    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    // 1. Định nghĩa "Pointcut" (Điểm cắt)
    // "execution(* com.hainguyen.app.musicproject.service..*.*(..))"
    // Nghĩa là: "Thực thi bất kỳ method nào (*)
    //           trong tất cả class (..*)
    //           của package 'com.hainguyen.app.musicproject.service' (và các package con)
    //           với bất kỳ tham số nào (..)"
    @Pointcut("execution(* com.example.managementmusicapp.service..*.*(..))")
    private void serviceLayerExecution() {
    }

    // 2. "Advice" @Before: Chạy TRƯỚC khi method trong Pointcut được gọi
    @Before("serviceLayerExecution()")
    public void logBefore(JoinPoint joinPoint) {
        log.info("ENTERING: {}.{}() với tham số: {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                joinPoint.getArgs());
    }

    // 3. "Advice" @AfterReturning: Chạy SAU KHI method trả về kết quả
    @AfterReturning(pointcut = "serviceLayerExecution()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.info("EXITING: {}.{}() với kết quả: {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                result);
    }

    // 4. (Nâng cao) "Advice" @Around: Đo lường thời gian thực thi
    @Around("serviceLayerExecution()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // Cho phép method gốc (ví dụ: artistService.save()) chạy
        Object result = joinPoint.proceed();

        long endTime = System.currentTimeMillis();

        log.info("PERFORMANCE: {}.{}() thực thi trong {} ms",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                (endTime - startTime));

        return result; // Trả kết quả của method gốc
    }

}
