package tn.esprit.autoloc.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Aspect
@Component
public class ServiceTiming {

    private static final Logger LOGGER = Logger.getLogger(ServiceTiming.class.getName());

    @Around("execution(public * tn.esprit.autoloc.service..*(..))")
    public Object mesurerTemps(ProceedingJoinPoint joinPoint) throws Throwable {
        long debut = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            double duree = (System.nanoTime() - debut) / 1_000_000.0;
            LOGGER.info(() -> joinPoint.getSignature().getDeclaringTypeName()
                    + "." + joinPoint.getSignature().getName() + " : " + duree + " ms");
        }
    }
}
