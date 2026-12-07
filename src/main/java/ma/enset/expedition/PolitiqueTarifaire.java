package ma.enset.expedition;

/** Strategy : les paramètres proviennent d'un colis et d'un tronçon validés. */
@FunctionalInterface
public interface PolitiqueTarifaire {
    double calculer(double poidsKg, double distanceKm);
}
