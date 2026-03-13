package com.jobportal.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

// =====================================================
// FILE: src/main/java/com/jobportal/aspect/LoggingAspect.java
//
// CONCEPT: AOP - Aspect Oriented Programming (Madan Reddy - Core Foundations)
// PURPOSE: Logs method calls, execution time, and exceptions
//          WITHOUT adding any logging code to service/controller classes
//
// KEY AOP TERMS:
//   Aspect    → This class itself — contains cross-cutting logic
//   Advice    → The methods annotated with @Before, @After, @Around
//   Pointcut  → The expression defining WHICH methods to intercept
//   JoinPoint → The actual method being intercepted
//
// WHY AOP?
//   Without AOP: You add logger.info() in EVERY service method (100+ lines of noise)
//   With AOP:    One class handles ALL logging automatically — clean services!
//
// WHAT THIS LOGS:
//   → Every service method call with arguments
//   → Execution time of every method (performance tracking)
//   → Any exceptions thrown with full details
//   → Controller method entries and exits
// =====================================================

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    // ─── POINTCUT DEFINITIONS ─────────────────────────────────────────────────
    // These define WHICH methods to intercept

    // All methods in any class inside com.jobportal.service package
    @Pointcut("execution(* com.jobportal.service.*.*(..))")
    public void serviceLayer() {}

    // All methods in any class inside com.jobportal.controller package
    @Pointcut("execution(* com.jobportal.controller.*.*(..))")
    public void controllerLayer() {}

    // ─── AROUND ADVICE: Track execution time ─────────────────────────────────
    // Runs BEFORE and AFTER every service method
    // This is the most powerful advice type

    @Around("serviceLayer()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {

        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        log.debug("▶ Entering {}.{}() with args: {}",
            className, methodName,
            Arrays.toString(joinPoint.getArgs())
        );

        long startTime = System.currentTimeMillis();

        try {
            // Actually execute the method
            Object result = joinPoint.proceed();

            long executionTime = System.currentTimeMillis() - startTime;

            log.debug("✅ Exiting {}.{}() — executed in {}ms",
                className, methodName, executionTime
            );

            // Warn if method is slow (>500ms) — helps catch performance issues early
            if (executionTime > 500) {
                log.warn("⚠ SLOW METHOD: {}.{}() took {}ms — consider optimization",
                    className, methodName, executionTime
                );
            }

            return result;

        } catch (Exception ex) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("❌ Exception in {}.{}() after {}ms — {}: {}",
                className, methodName, executionTime,
                ex.getClass().getSimpleName(), ex.getMessage()
            );
            throw ex; // Re-throw — AOP should not swallow exceptions
        }
    }

    // ─── BEFORE ADVICE: Log controller method entry ───────────────────────────
    // Logs every incoming API request

    @Before("controllerLayer()")
    public void logControllerEntry(JoinPoint joinPoint) {
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        log.info("📥 API Request → {}.{}()", className, methodName);
    }

    // ─── AFTER THROWING: Log all exceptions ──────────────────────────────────
    // Runs ONLY when a method throws an exception
    // Works across ALL layers

    @AfterThrowing(
        pointcut = "serviceLayer() || controllerLayer()",
        throwing = "exception"
    )
    public void logException(JoinPoint joinPoint, Exception exception) {
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        log.error("🔥 Exception in {}.{}() — Type: {} | Message: {}",
            className, methodName,
            exception.getClass().getSimpleName(),
            exception.getMessage()
        );
    }
}
