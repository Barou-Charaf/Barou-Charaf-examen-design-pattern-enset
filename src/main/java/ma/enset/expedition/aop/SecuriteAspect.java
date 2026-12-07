package ma.enset.expedition.aop;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

@Aspect
public class SecuriteAspect {
    @Before("execution(void ma.enset.expedition.Expedition.expedier())"
            + " || execution(void ma.enset.expedition.Expedition.confirmerLivraison())")
    public void verifierAcces() {
        if (!ContexteUtilisateur.possedeRoleAgent()) {
            throw new SecurityException("Le rôle AGENT est requis");
        }
    }
}
