package tn.esprit.autoloc.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collection;

@Slf4j
@Aspect
@Component
public class ServiceLoggingAspect {

    /**
     * Pointcut ciblant toutes les méthodes des classes de la couche service.
     */
    @Pointcut("execution(* tn.esprit.autoloc.service.*.*(..))")
    public void serviceLayerPointcut() {
    }

    /**
     * @Before : s'exécute avant l'appel de la méthode cible.
     */
    @Before("serviceLayerPointcut()")
    public void logBeforeServiceMethod(JoinPoint joinPoint) {
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        log.info("==> [@Before] Appel de la méthode : {}.{}() | Arguments : {}",
                className, methodName, Arrays.toString(joinPoint.getArgs()));
    }

    /**
     * @After : s'exécute après la méthode cible (quel que soit le résultat : succès ou exception).
     */
    @After("serviceLayerPointcut()")
    public void logAfterServiceMethod(JoinPoint joinPoint) {
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        log.info("<== [@After] Fin d'exécution de la méthode : {}.{}()", className, methodName);
    }

    /**
     * @AfterReturning : s'exécute uniquement lorsque la méthode cible retourne normalement sans exception.
     */
    @AfterReturning(pointcut = "serviceLayerPointcut()", returning = "result")
    public void logAfterReturningServiceMethod(JoinPoint joinPoint, Object result) {
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        String resultSummary;
        if (result == null) {
            resultSummary = "void/null";
        } else if (result instanceof Collection<?> collection) {
            resultSummary = collection.getClass().getSimpleName() + " (taille=" + collection.size() + ")";
        } else {
            resultSummary = result.getClass().getSimpleName();
        }
        log.info("==> [@AfterReturning] Succès de {}.{}() | Type retourné : {}",
                className, methodName, resultSummary);
    }

    /**
     * @AfterThrowing : s'exécute uniquement lorsqu'une exception est levée par la méthode cible.
     */
    @AfterThrowing(pointcut = "serviceLayerPointcut()", throwing = "ex")
    public void logAfterThrowingServiceMethod(JoinPoint joinPoint, Throwable ex) {
        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        log.error("!!! [@AfterThrowing] Exception dans {}.{}() | Type : {} | Message : {}",
                className, methodName, ex.getClass().getSimpleName(), ex.getMessage());
    }

    /**
     * @Around : entoure l'exécution de la méthode cible et mesure son temps d'exécution.
     */
    @Around("serviceLayerPointcut()")
    public Object logExecutionTime(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        String className = proceedingJoinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = proceedingJoinPoint.getSignature().getName();
        long startTime = System.currentTimeMillis();

        log.info(">>> [@Around - Start] Démarrage de {}.{}()", className, methodName);
        try {
            Object result = proceedingJoinPoint.proceed();
            long duration = System.currentTimeMillis() - startTime;
            log.info("<<< [@Around - End] {}.{}() exécutée en {} ms", className, methodName, duration);
            return result;
        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("<<< [@Around - Error] {}.{}() interrompue après {} ms ({})",
                    className, methodName, duration, ex.getMessage());
            throw ex;
        }
    }
}
