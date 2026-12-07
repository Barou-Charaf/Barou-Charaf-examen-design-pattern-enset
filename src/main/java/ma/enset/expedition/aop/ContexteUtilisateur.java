package ma.enset.expedition.aop;

/** Contexte de démonstration, pas un système d'authentification. */
public final class ContexteUtilisateur {
    public enum Role { AGENT, VISITEUR }
    private static final ThreadLocal<Role> ROLE = new ThreadLocal<>();

    private ContexteUtilisateur() { }
    public static void definirRole(Role role) { ROLE.set(role); }
    public static boolean possedeRoleAgent() { return ROLE.get() == Role.AGENT; }
    public static void effacer() { ROLE.remove(); }
}
