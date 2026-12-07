package ma.enset.expedition;

import java.util.Objects;

public final class AdaptateurAncienTarif implements PolitiqueTarifaire {
    private final AncienCalculateur calculateur;

    public AdaptateurAncienTarif(AncienCalculateur calculateur) {
        this.calculateur = Objects.requireNonNull(calculateur, "Calculateur obligatoire");
    }

    @Override
    public double calculer(double poidsKg, double distanceKm) {
        if (!Double.isFinite(poidsKg) || poidsKg <= 0
                || !Double.isFinite(distanceKm) || distanceKm <= 0) {
            throw new IllegalArgumentException("Poids et distance doivent être finis et positifs");
        }
        long grammes = Math.round(poidsKg * 1000);
        if (grammes > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Poids hors capacité de l'ancien calculateur");
        }
        return calculateur.prixCentimes((int) grammes, distanceKm) / 100.0;
    }
}
