package ma.enset.expedition;

import java.util.List;
import java.util.Objects;

/** Modèle initial : le cycle de vie sera ajouté à l'étape State. */
public final class Expedition {
    private final Colis colis;
    private List<Troncon> itineraire = List.of();

    public Expedition(Colis colis) {
        this.colis = Objects.requireNonNull(colis, "Colis obligatoire");
    }

    public Colis getColis() { return colis; }
    public List<Troncon> getItineraire() { return itineraire; }

    /** Accepte un parcours vide en préparation, mais refuse un parcours discontinu. */
    public void definirItineraire(List<Troncon> troncons) {
        List<Troncon> copie = List.copyOf(Objects.requireNonNull(troncons));
        if (!estContinu(copie)) {
            throw new IllegalArgumentException("L'itinéraire doit être continu");
        }
        itineraire = copie;
    }

    public boolean itineraireValide() {
        return !itineraire.isEmpty() && estContinu(itineraire);
    }

    public double estimerCout() {
        if (!itineraireValide()) {
            throw new IllegalStateException("Un itinéraire valide est nécessaire pour l'estimation");
        }
        return itineraire.stream().mapToDouble(t -> t.calculerCout(colis.poidsKg())).sum();
    }

    private static boolean estContinu(List<Troncon> troncons) {
        for (int i = 1; i < troncons.size(); i++) {
            if (!troncons.get(i - 1).getArrivee().code().equals(troncons.get(i).getDepart().code())) {
                return false;
            }
        }
        return true;
    }
}
