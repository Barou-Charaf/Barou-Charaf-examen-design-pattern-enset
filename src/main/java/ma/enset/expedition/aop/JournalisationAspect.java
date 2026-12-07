package ma.enset.expedition.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;

@Aspect
@DeclarePrecedence("ma.enset.expedition.aop.JournalisationAspect, ma.enset.expedition.aop.SecuriteAspect")
public class JournalisationAspect {
    // Inclut les méthodes privées et les appels internes ; exclut infrastructure et démonstration.
    @Around("execution(* ma.enset.expedition..*(..))"
            + " && !within(ma.enset.expedition.aop..*)"
            + " && !within(ma.enset.expedition.Main*)"
            + " && !within(ma.enset.expedition.gui..*)"
            + " && !within(ma.enset.expedition..*Test*)")
    public Object journaliserAppel(ProceedingJoinPoint appel) throws Throwable {
        String methode = appel.getSignature().toShortString();
        try {
            Object resultat = appel.proceed();
            JournalAop.ecrire("[AOP] " + methode + " : SUCCÈS");
            return resultat;
        } catch (Throwable exception) {
            JournalAop.ecrire("[AOP] " + methode + " : EXCEPTION "
                    + exception.getClass().getSimpleName());
            throw exception;
        }
    }
}
