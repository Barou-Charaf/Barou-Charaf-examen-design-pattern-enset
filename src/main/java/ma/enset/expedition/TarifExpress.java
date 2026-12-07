package ma.enset.expedition;

public final class TarifExpress implements PolitiqueTarifaire {
    @Override
    public double calculer(double poidsKg, double distanceKm) {
        return 10 + 0.12 * distanceKm + 2 * poidsKg;
    }
}
