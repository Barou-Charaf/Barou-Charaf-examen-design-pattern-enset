package ma.enset.expedition;

public final class EnTransit implements EtatExpedition {
    @Override public String nom() { return "En transit"; }

    @Override public void confirmerLivraison(Expedition expedition) {
        expedition.changerEtat(this, new Livree());
    }
}
