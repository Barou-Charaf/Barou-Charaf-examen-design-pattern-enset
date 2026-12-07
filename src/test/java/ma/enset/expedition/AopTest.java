package ma.enset.expedition;

import ma.enset.expedition.aop.ContexteUtilisateur;
import ma.enset.expedition.aop.ContexteUtilisateur.Role;
import org.junit.jupiter.api.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

class AopTest {
    private PrintStream sortieInitiale;
    private ByteArrayOutputStream sortie;

    @BeforeEach void preparer() {
        ContexteUtilisateur.effacer();
        sortieInitiale = System.out;
        sortie = new ByteArrayOutputStream();
        System.setOut(new PrintStream(sortie, true, StandardCharsets.UTF_8));
    }
    @AfterEach void restaurer() {
        System.setOut(sortieInitiale);
        ContexteUtilisateur.effacer();
    }
    private String journal() { return sortie.toString(StandardCharsets.UTF_8); }
    private Expedition expedition() {
        var e = new Expedition(new Colis("C", 2));
        e.definirItineraire(List.of(new Troncon(new Site("A", "A", TypeSite.DEPOT),
                new Site("B", "B", TypeSite.POINT_RELAIS), 90, new TarifStandard())));
        return e;
    }

    @Test void refuseSansRoleEtJournaliseLeRefusSansNotifier() {
        var e = expedition();
        var notifications = new ArrayList<String>();
        e.abonner(x -> notifications.add(x.getEtat()));
        assertThrows(SecurityException.class, e::expedier);
        assertEquals("Préparation", e.getEtat());
        assertTrue(notifications.isEmpty());
        assertTrue(journal().contains("Expedition.expedier() : EXCEPTION SecurityException"));
        assertFalse(journal().contains("Expedition.expedier() : SUCCÈS"));
    }

    @Test void autoriseAgentEtJournaliseLesDeuxOperations() {
        var e = expedition();
        ContexteUtilisateur.definirRole(Role.AGENT);
        e.expedier();
        e.confirmerLivraison();
        assertEquals("Livrée", e.getEtat());
        assertTrue(journal().contains("Expedition.expedier() : SUCCÈS"));
        assertTrue(journal().contains("Expedition.confirmerLivraison() : SUCCÈS"));
    }

    @Test void refuseVisiteurPourLesDeuxOperationsSansMutation() {
        var e = expedition();
        ContexteUtilisateur.definirRole(Role.VISITEUR);
        assertThrows(SecurityException.class, e::expedier);
        assertEquals("Préparation", e.getEtat());
        ContexteUtilisateur.definirRole(Role.AGENT);
        e.expedier();
        var notifications = new ArrayList<String>();
        e.abonner(x -> notifications.add(x.getEtat()));
        ContexteUtilisateur.definirRole(Role.VISITEUR);
        assertThrows(SecurityException.class, e::confirmerLivraison);
        assertEquals("En transit", e.getEtat());
        assertTrue(notifications.isEmpty());
        assertTrue(journal().contains("Expedition.confirmerLivraison() : EXCEPTION SecurityException"));
    }

    @Test void journaliseAussiLesExceptionsMetier() {
        var e = expedition();
        ContexteUtilisateur.definirRole(Role.AGENT);
        assertThrows(IllegalStateException.class, e::confirmerLivraison);
        assertEquals("Préparation", e.getEtat());
        assertTrue(journal().contains("Expedition.confirmerLivraison() : EXCEPTION IllegalStateException"));
    }

    @Test void couvreAppelsInternesPrivesEtStrategiesSansChangerLeResultat() {
        var e = expedition();
        assertEquals(15.2, e.estimerCout(), 1e-9);
        assertTrue(journal().contains("Expedition.estContinu(..) : SUCCÈS"));
        assertTrue(journal().contains("TarifStandard.calculer(..) : SUCCÈS"));
        assertTrue(journal().contains("Troncon.calculerCout(..) : SUCCÈS"));
        assertTrue(journal().contains("Expedition.estimerCout() : SUCCÈS"));
        assertTrue(journal().contains("Colis.poidsKg() : SUCCÈS"));
    }

    @Test void effacerLeContexteRetireLeDroitAgent() {
        var e = expedition();
        ContexteUtilisateur.definirRole(Role.AGENT);
        ContexteUtilisateur.effacer();
        assertThrows(SecurityException.class, e::expedier);
    }
}
