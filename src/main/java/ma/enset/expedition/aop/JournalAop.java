package ma.enset.expedition.aop;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Diffusion du même journal vers la console et, lorsqu'elle est ouverte, la vue. */
public final class JournalAop {
    private static final CopyOnWriteArrayList<Consumer<String>> SORTIES = new CopyOnWriteArrayList<>();
    private JournalAop() { }
    public static void abonner(Consumer<String> sortie) { SORTIES.addIfAbsent(Objects.requireNonNull(sortie)); }
    public static void desabonner(Consumer<String> sortie) { SORTIES.remove(sortie); }
    public static void ecrire(String message) {
        System.out.println(message);
        for (Consumer<String> sortie : SORTIES) {
            try {
                sortie.accept(message);
            } catch (RuntimeException erreur) {
                System.err.println("Sortie du journal indisponible : " + erreur.getMessage());
            }
        }
    }
}
