package ma.enset.expedition;

public final class Preparation implements EtatExpedition {
    @Override public String nom() { return "Préparation "; }

    @Override public void verifierModificationItineraire() { }

    @Override public void expedier(Expedition expedition) {
        if (!expedition.itineraireValide()) {
            throw new IllegalStateException("Un itinéraire valide est nécessaire pour expédier");
        }
        expedition.changerEtat(this, new EnTransit());
    }
}
