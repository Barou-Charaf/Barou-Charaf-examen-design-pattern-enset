package ma.enset.expedition;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class CycleVieTest {
    @org.junit.jupiter.api.BeforeEach void connecterAgent() {
        ma.enset.expedition.aop.ContexteUtilisateur.definirRole(
                ma.enset.expedition.aop.ContexteUtilisateur.Role.AGENT);
    }
    @org.junit.jupiter.api.AfterEach void deconnecter() {
        ma.enset.expedition.aop.ContexteUtilisateur.effacer();
    }

    private Expedition expedition() {
        var e = new Expedition(new Colis("C1", 2));
        e.definirItineraire(List.of(new Troncon(new Site("A", "A", TypeSite.DEPOT),
                new Site("B", "B", TypeSite.POINT_RELAIS), 90, new TarifStandard())));
        return e;
    }

    @Test void suitLeCycleEtNotifieApresChaqueTransition() {
        var e = expedition();
        var etats = new ArrayList<String>();
        e.abonner(x -> etats.add(x.getEtat()));
        assertEquals("Préparation", e.getEtat());
        e.expedier();
        assertEquals("En transit", e.getEtat());
        e.confirmerLivraison();
        assertEquals("Livrée", e.getEtat());
        assertEquals(List.of("En transit", "Livrée"), etats);
        assertEquals(15.2, e.estimerCout(), 1e-9);
    }

    @Test void refuseEnvoiVideEtLivraisonEnPreparationSansNotification() {
        var e = new Expedition(new Colis("C1", 2));
        var etats = new ArrayList<String>();
        e.abonner(x -> etats.add(x.getEtat()));
        assertThrows(IllegalStateException.class, e::expedier);
        assertThrows(IllegalStateException.class, e::confirmerLivraison);
        assertEquals("Préparation", e.getEtat());
        assertTrue(etats.isEmpty());
    }

    @Test void refuseOperationsInterditesSansMutationNiNotificationSupplementaire() {
        var e = expedition();
        var parcours = e.getItineraire();
        var etats = new ArrayList<String>();
        e.abonner(x -> etats.add(x.getEtat()));
        e.expedier();
        assertThrows(IllegalStateException.class, e::expedier);
        assertThrows(IllegalStateException.class, () -> e.definirItineraire(List.of()));
        assertEquals("En transit", e.getEtat());
        assertEquals(parcours, e.getItineraire());
        assertEquals(List.of("En transit"), etats);
        e.confirmerLivraison();
        assertThrows(IllegalStateException.class, e::expedier);
        assertThrows(IllegalStateException.class, e::confirmerLivraison);
        assertThrows(IllegalStateException.class, () -> e.definirItineraire(List.of()));
        assertEquals("Livrée", e.getEtat());
        assertEquals(parcours, e.getItineraire());
        assertEquals(List.of("En transit", "Livrée"), etats);
    }

    @Test void gereAbonnementUniqueEtDesabonnement() {
        var e = expedition();
        var etats = new ArrayList<String>();
        Abonne a = x -> etats.add(x.getEtat());
        e.abonner(a);
        e.abonner(a);
        e.expedier();
        e.desabonner(a);
        e.desabonner(a);
        e.confirmerLivraison();
        assertEquals(List.of("En transit"), etats);
    }

    @Test void isoleLaPanneDunAbonneEtContinueLaNotification() {
        var e = expedition();
        var etats = new ArrayList<String>();
        e.abonner(x -> { throw new IllegalStateException("Panne simulée"); });
        e.abonner(x -> etats.add(x.getEtat()));
        assertDoesNotThrow(e::expedier);
        assertEquals("En transit", e.getEtat());
        assertEquals(List.of("En transit"), etats);
    }

    @Test void prendUnInstantaneDesAbonnesPourLaNotificationCourante() {
        var e = expedition();
        var etats = new ArrayList<String>();
        Abonne second = x -> etats.add(x.getEtat());
        e.abonner(x -> x.desabonner(second));
        e.abonner(second);
        e.expedier();
        e.confirmerLivraison();
        assertEquals(List.of("En transit"), etats);
    }

    @Test void refuseUneTransitionReentranteDepuisUnAbonne() {
        var e = expedition();
        e.abonner(x -> assertThrows(IllegalStateException.class, x::confirmerLivraison));
        e.expedier();
        assertEquals("En transit", e.getEtat());
    }

    @Test void refuseLesAbonnesNulsEtLesEtatsEtrangers() {
        var e = expedition();
        assertThrows(NullPointerException.class, () -> e.abonner(null));
        assertThrows(NullPointerException.class, () -> e.desabonner(null));
        assertThrows(IllegalStateException.class, () -> new Preparation().expedier(e));
        assertThrows(IllegalStateException.class, () -> new EnTransit().confirmerLivraison(e));
        assertEquals("Préparation", e.getEtat());
    }
}
