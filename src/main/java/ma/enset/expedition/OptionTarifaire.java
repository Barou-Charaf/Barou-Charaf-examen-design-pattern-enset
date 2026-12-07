package ma.enset.expedition;

import java.util.Objects;

public abstract class OptionTarifaire implements PolitiqueTarifaire {
    private final PolitiqueTarifaire politique;

    protected OptionTarifaire(PolitiqueTarifaire politique) {
        this.politique = Objects.requireNonNull(politique, "Politique enveloppée obligatoire");
    }

    protected abstract double supplement();

    @Override
    public final double calculer(double poidsKg, double distanceKm) {
        return politique.calculer(poidsKg, distanceKm) + supplement();
    }
}
