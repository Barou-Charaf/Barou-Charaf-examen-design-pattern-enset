package ma.enset.expedition;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class TarificationOptionsTest {
    /** Simulation de test uniquement, sans prétendre reproduire une formule historique. */
    private static class CalculateurSimule extends AncienCalculateur {
        int grammes;
        double distance;
        int appels;
        @Override public long prixCentimes(int poidsGrammes, double distanceKm) {
            grammes = poidsGrammes;
            distance = distanceKm;
            appels++;
            return 1234;
        }
    }

    @Test void convertitUnitesSansTronquerLePrix() {
        var ancien = new CalculateurSimule();
        var adaptateur = new AdaptateurAncienTarif(ancien);
        assertEquals(12.34, adaptateur.calculer(2.1234, 45.75), 1e-9);
        assertEquals(2123, ancien.grammes);
        assertEquals(45.75, ancien.distance);
        assertEquals(1, ancien.appels);
    }

    @Test void arronditAuPlusProcheYComprisAuDemiGramme() {
        var ancien = new CalculateurSimule();
        var adaptateur = new AdaptateurAncienTarif(ancien);
        adaptateur.calculer(1.0004, 1);
        assertEquals(1000, ancien.grammes);
        adaptateur.calculer(1.0005, 1);
        assertEquals(1001, ancien.grammes);
        adaptateur.calculer(1.0006, 1);
        assertEquals(1001, ancien.grammes);
        adaptateur.calculer(0.0004, 1);
        assertEquals(0, ancien.grammes);
    }

    @Test void refuseDebordementEtValeursInvalidesAvantAppel() {
        var ancien = new CalculateurSimule();
        var adaptateur = new AdaptateurAncienTarif(ancien);
        for (double poids : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY,
                Double.MAX_VALUE, (Integer.MAX_VALUE + 1.0) / 1000}) {
            assertThrows(IllegalArgumentException.class, () -> adaptateur.calculer(poids, 1));
        }
        for (double distance : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> adaptateur.calculer(1, distance));
        }
        assertEquals(0, ancien.appels);
        adaptateur.calculer(Integer.MAX_VALUE / 1000.0, 1);
        assertEquals(Integer.MAX_VALUE, ancien.grammes);
    }

    @Test void propageUneExceptionHistorique() {
        var erreur = new IllegalStateException("Calculateur indisponible");
        var adaptateur = new AdaptateurAncienTarif(new AncienCalculateur() {
            @Override public long prixCentimes(int poids, double distance) { throw erreur; }
        });
        assertSame(erreur, assertThrows(IllegalStateException.class, () -> adaptateur.calculer(2, 90)));
    }

    @Test void ajouteChaqueSupplementEtCumuleDansLesDeuxOrdres() {
        var standard = new TarifStandard();
        assertEquals(18.2, new SuiviRenforce(standard).calculer(2, 90), 1e-9);
        assertEquals(22.2, new ManutentionSpeciale(standard).calculer(2, 90), 1e-9);
        assertEquals(25.2, new SuiviRenforce(new ManutentionSpeciale(standard)).calculer(2, 90), 1e-9);
        assertEquals(25.2, new ManutentionSpeciale(new SuiviRenforce(standard)).calculer(2, 90), 1e-9);
        assertEquals(34.8, new SuiviRenforce(new ManutentionSpeciale(new TarifExpress())).calculer(2, 90), 1e-9);
    }

    @Test void decoreAussiUnePolitiqueAdaptee() {
        var politique = new ManutentionSpeciale(new SuiviRenforce(new AdaptateurAncienTarif(new CalculateurSimule())));
        assertEquals(22.34, politique.calculer(2, 90), 1e-9);
    }

    @Test void ajouteLesOptionsDynamiquementSurUnSeulTroncon() {
        var a = new Site("A", "A", TypeSite.DEPOT);
        var b = new Site("B", "B", TypeSite.CENTRE_TRI);
        var c = new Site("C", "C", TypeSite.POINT_RELAIS);
        var premier = new Troncon(a, b, 90, new TarifStandard());
        var second = new Troncon(b, c, 45, new TarifExpress());
        var expedition = new Expedition(new Colis("C1", 2));
        expedition.definirItineraire(List.of(premier, second));
        assertEquals(34.6, expedition.estimerCout(), 1e-9);
        premier.changerPolitique(new SuiviRenforce(premier.getPolitique()));
        assertEquals(37.6, expedition.estimerCout(), 1e-9);
        premier.changerPolitique(new ManutentionSpeciale(premier.getPolitique()));
        assertEquals(44.6, expedition.estimerCout(), 1e-9);
        assertEquals(19.4, second.calculerCout(2), 1e-9);
    }

    @Test void autoriseLeCumulRepeteSansRegleDeduplication() {
        assertEquals(21.2, new SuiviRenforce(new SuiviRenforce(new TarifStandard())).calculer(2, 90), 1e-9);
    }

    @Test void refuseLesDependancesNulles() {
        assertThrows(NullPointerException.class, () -> new AdaptateurAncienTarif(null));
        assertThrows(NullPointerException.class, () -> new SuiviRenforce(null));
        assertThrows(NullPointerException.class, () -> new ManutentionSpeciale(null));
    }
}
