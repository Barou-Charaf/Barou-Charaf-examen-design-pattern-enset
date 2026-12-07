package ma.enset.expedition;

public record Colis(String reference, double poidsKg) {
    public Colis {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("La référence est obligatoire");
        }
        if (!Double.isFinite(poidsKg) || poidsKg <= 0) {
            throw new IllegalArgumentException("Le poids doit être fini et strictement positif");
        }
    }
}
