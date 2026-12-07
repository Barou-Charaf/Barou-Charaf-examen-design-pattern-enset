package ma.enset.expedition;

public interface EtatExpedition {
    String nom();

    default void verifierModificationItineraire() {
        throw new IllegalStateException("Itinéraire non modifiable dans l'état " + nom());
    }

    default void expedier(Expedition expedition) {
        throw new IllegalStateException("Expédition interdite dans l'état " + nom());
    }

    default void confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException("Livraison interdite dans l'état " + nom());
    }
}
