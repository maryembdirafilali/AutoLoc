package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class ServiceLoggingAspect {

    @Pointcut("execution(public * tn.esprit.autoloc.service.impl.*ServiceImpl.*(..))")
    public void serviceMethod() {
    }

    @Pointcut("""
            execution(public * tn.esprit.autoloc.service.impl.*ServiceImpl.create(..))
            || execution(public * tn.esprit.autoloc.service.impl.*ServiceImpl.update(..))
            || execution(public * tn.esprit.autoloc.service.impl.*ServiceImpl.delete*(..))
            || execution(public * tn.esprit.autoloc.service.impl.*ServiceImpl.affecter*(..))
            || execution(public * tn.esprit.autoloc.service.impl.*ServiceImpl.creer*(..))
            """)
    public void serviceWriteMethod() {
    }

    @Before("serviceMethod() && !serviceWriteMethod()")
    public void logReadStart(org.aspectj.lang.JoinPoint joinPoint) {
        log.info("[AOP][BEFORE] Debut de {}", signature(joinPoint));
    }

    @Around("serviceWriteMethod()")
    public Object logWriteExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        long startNanos = System.nanoTime();
        log.info("[AOP][AROUND] Debut de {}", signature(joinPoint));
        try {
            return joinPoint.proceed();
        } finally {
            long dureeMs = (System.nanoTime() - startNanos) / 1_000_000;
            log.info("[AOP][AROUND] Fin de {} en {} ms", signature(joinPoint), dureeMs);
        }
    }

    @AfterReturning(pointcut = "serviceMethod()", returning = "result")
    public void logSuccess(org.aspectj.lang.JoinPoint joinPoint, Object result) {
        log.info("[AOP][AFTER RETURNING] {} termine avec succes (resultat: {})",
                signature(joinPoint), resultType(result));
    }

    @AfterThrowing(pointcut = "serviceMethod()", throwing = "exception")
    public void logFailure(org.aspectj.lang.JoinPoint joinPoint, Throwable exception) {
        log.error("[AOP][AFTER THROWING] Echec de {} : {}",
                signature(joinPoint), exception.getMessage(), exception);
    }

    @After("serviceMethod()")
    public void logCompletion(org.aspectj.lang.JoinPoint joinPoint) {
        log.info("[AOP][AFTER] Execution terminee pour {}", signature(joinPoint));
    }

    private String signature(org.aspectj.lang.JoinPoint joinPoint) {
        return joinPoint.getSignature().toShortString();
    }

    private String resultType(Object result) {
        return result == null ? "void/null" : result.getClass().getSimpleName();
    }
}
