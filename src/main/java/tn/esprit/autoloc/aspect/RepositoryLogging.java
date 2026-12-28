package tn.esprit.autoloc.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Aspect
@Component
public class RepositoryLogging {

    private static final Logger LOGGER = Logger.getLogger(RepositoryLogging.class.getName());
    private static final String REPOSITORY_METHODS =
            "execution(public * *(..)) && this(org.springframework.data.repository.Repository)";

    @Before(REPOSITORY_METHODS)
    public void logDebut(JoinPoint joinPoint) {
        LOGGER.info(() -> "Début : " + joinPoint.getSignature().getDeclaringTypeName()
                + "." + joinPoint.getSignature().getName());
    }

    @After(REPOSITORY_METHODS)
    public void logFin(JoinPoint joinPoint) {
        LOGGER.info(() -> "Fin : " + joinPoint.getSignature().getDeclaringTypeName()
                + "." + joinPoint.getSignature().getName());
    }
}
