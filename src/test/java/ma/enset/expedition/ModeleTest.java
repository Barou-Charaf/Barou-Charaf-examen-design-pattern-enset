package ma.enset.expedition;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ModeleTest {
    private final Site casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
    private final Site rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
    private final Site kenitra = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);

    private Troncon standard() { return new Troncon(casa, rabat, 90, new TarifStandard()); }
    private Expedition expedition() { return new Expedition(new Colis("C1", 2)); }

    @Test void calculeLesDeuxTarifs() {
        assertEquals(15.2, new TarifStandard().calculer(2, 90), 1e-9);
        assertEquals(24.8, new TarifExpress().calculer(2, 90), 1e-9);
    }

    @Test void additionneLesTronconsEtRemplaceUneStrategie() {
        Expedition e = expedition();
        Troncon premier = standard();
        e.definirItineraire(List.of(premier, new Troncon(rabat, kenitra, 45, new TarifExpress())));
        assertTrue(e.itineraireValide());
        assertEquals(34.6, e.estimerCout(), 1e-9);
        premier.changerPolitique(new TarifExpress());
        assertEquals(44.2, e.estimerCout(), 1e-9);
    }

    @Test void refuseLesPoidsEtDistancesInvalides() {
        for (double valeur : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> new Colis("C", valeur));
            assertThrows(IllegalArgumentException.class, () -> new Troncon(casa, rabat, valeur, new TarifStandard()));
            assertThrows(IllegalArgumentException.class, () -> standard().calculerCout(valeur));
        }
    }

    @Test void refuseLesDonneesObligatoiresAbsentes() {
        assertThrows(IllegalArgumentException.class, () -> new Colis(" ", 2));
        assertThrows(IllegalArgumentException.class, () -> new Site("", "Rabat", TypeSite.DEPOT));
        assertThrows(NullPointerException.class, () -> new Site("R", "Rabat", null));
        assertThrows(NullPointerException.class, () -> new Expedition(null));
        assertThrows(NullPointerException.class, () -> new Troncon(null, rabat, 90, new TarifStandard()));
        assertThrows(NullPointerException.class, () -> new Troncon(casa, null, 90, new TarifStandard()));
        assertThrows(NullPointerException.class, () -> new Troncon(casa, rabat, 90, null));
    }

    @Test void refuseEstimationSansItineraire() {
        Expedition e = expedition();
        assertFalse(e.itineraireValide());
        assertThrows(IllegalStateException.class, e::estimerCout);
        e.definirItineraire(List.of(standard()));
        assertEquals(15.2, e.estimerCout(), 1e-9);
        e.definirItineraire(List.of());
        assertThrows(IllegalStateException.class, e::estimerCout);
    }

    @Test void refuseUneRuptureSansRemplacerLeParcoursPrecedent() {
        Expedition e = expedition();
        Troncon premier = standard();
        e.definirItineraire(List.of(premier));
        assertThrows(IllegalArgumentException.class, () -> e.definirItineraire(List.of(premier, premier)));
        assertEquals(List.of(premier), e.getItineraire());
    }

    @Test void compareLesSitesParCode() {
        Site autreRabat = new Site("RAB", "Rabat centre", TypeSite.CENTRE_TRI);
        Expedition e = expedition();
        e.definirItineraire(List.of(standard(), new Troncon(autreRabat, kenitra, 45, new TarifExpress())));
        assertTrue(e.itineraireValide());
    }

    @Test void protegeLaListeEtRefuseLesElementsNuls() {
        Expedition e = expedition();
        var liste = new ArrayList<>(List.of(standard()));
        e.definirItineraire(liste);
        liste.clear();
        assertEquals(1, e.getItineraire().size());
        assertThrows(UnsupportedOperationException.class, () -> e.getItineraire().clear());
        assertThrows(NullPointerException.class, () -> e.definirItineraire(null));
        assertThrows(NullPointerException.class, () -> e.definirItineraire(Arrays.asList(standard(), null)));
        assertEquals(15.2, e.estimerCout(), 1e-9);
    }

    @Test void refuseUnePolitiqueNulleSansPerdreLaPrecedente() {
        Troncon t = standard();
        assertThrows(NullPointerException.class, () -> t.changerPolitique(null));
        assertEquals(15.2, t.calculerCout(2), 1e-9);
    }
}
