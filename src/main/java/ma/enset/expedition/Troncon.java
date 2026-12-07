package ma.enset.expedition;

import java.util.Objects;

public final class Troncon {
    private final Site depart;
    private final Site arrivee;
    private final double distanceKm;
    private PolitiqueTarifaire politique;

    public Troncon(Site depart, Site arrivee, double distanceKm, PolitiqueTarifaire politique) {
        this.depart = Objects.requireNonNull(depart, "Départ obligatoire");
        this.arrivee = Objects.requireNonNull(arrivee, "Arrivée obligatoire");
        if (!Double.isFinite(distanceKm) || distanceKm <= 0) {
            throw new IllegalArgumentException("La distance doit être finie et strictement positive");
        }
        this.distanceKm = distanceKm;
        changerPolitique(politique);
    }

    public Site getDepart() { return depart; }
    public Site getArrivee() { return arrivee; }
    public PolitiqueTarifaire getPolitique() { return politique; }
    public double getDistanceKm() { return distanceKm; }

    public void changerPolitique(PolitiqueTarifaire politique) {
        this.politique = Objects.requireNonNull(politique, "Politique obligatoire");
    }

    public double calculerCout(double poidsKg) {
        if (!Double.isFinite(poidsKg) || poidsKg <= 0) {
            throw new IllegalArgumentException("Le poids doit être fini et strictement positif");
        }
        return politique.calculer(poidsKg, distanceKm);
    }
}
