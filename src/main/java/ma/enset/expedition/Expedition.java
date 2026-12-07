package ma.enset.expedition;

import java.util.List;
import java.util.Objects;
import java.util.LinkedHashSet;
import java.util.Set;

/** Contexte State et sujet Observer ; usage séquentiel. */
public final class Expedition {
    private final Colis colis;
    private EtatExpedition etat = new Preparation();
    private final Set<Abonne> abonnes = new LinkedHashSet<>();
    private boolean notificationEnCours;
    private List<Troncon> itineraire = List.of();

    public Expedition(Colis colis) {
        this.colis = Objects.requireNonNull(colis, "Colis obligatoire");
    }

    public Colis getColis() { return colis; }
    public List<Troncon> getItineraire() { return itineraire; }

    /** Accepte un parcours vide en préparation, mais refuse un parcours discontinu. */
    public void definirItineraire(List<Troncon> troncons) {
        etat.verifierModificationItineraire();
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

    public String getEtat() { return etat.nom(); }

    public void expedier() {
        verifierHorsNotification();
        etat.expedier(this);
    }

    public void confirmerLivraison() {
        verifierHorsNotification();
        etat.confirmerLivraison(this);
    }

    public void abonner(Abonne abonne) {
        abonnes.add(Objects.requireNonNull(abonne, "Abonné obligatoire"));
    }

    public void desabonner(Abonne abonne) {
        abonnes.remove(Objects.requireNonNull(abonne, "Abonné obligatoire"));
    }

    // Réservé aux états : une instance étrangère ne peut pas forcer une transition.
    void changerEtat(EtatExpedition origine, EtatExpedition suivant) {
        verifierHorsNotification();
        if (etat != origine) {
            throw new IllegalStateException("L'état appelant n'est pas l'état courant");
        }
        etat = Objects.requireNonNull(suivant);
        notifier();
    }

    private void verifierHorsNotification() {
        if (notificationEnCours) {
            throw new IllegalStateException("Transition interdite pendant une notification");
        }
    }

    private void notifier() {
        notificationEnCours = true;
        try {
            for (Abonne abonne : List.copyOf(abonnes)) {
                try {
                    abonne.actualiser(this);
                } catch (RuntimeException exception) {
                    // Un abonné défaillant ne remet pas en cause la transition réussie.
                    System.getLogger(Expedition.class.getName()).log(
                            System.Logger.Level.WARNING, "Échec d'un abonné", exception);
                }
            }
        } finally {
            notificationEnCours = false;
        }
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
