package ma.enset.expedition;

import java.util.List;
import java.util.Locale;

public final class Main {
    public static void main(String[] args) {
        var casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        var rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
        var kenitra = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);
        var expedition = new Expedition(new Colis("COLIS-001", 2));
        var tableau = new TableauDeBord();
        var client = new InformationClient();
        expedition.abonner(tableau);
        expedition.abonner(client);
        System.out.println("=== Démonstration State et Observer (sans AOP à cette étape) ===");
        System.out.println("[State] État initial : " + expedition.getEtat());
        montrerRefus("Envoi sans itinéraire", expedition::expedier, expedition);
        montrerRefus("Livraison avant envoi", expedition::confirmerLivraison, expedition);
        expedition.definirItineraire(List.of(
                new Troncon(casa, rabat, 90, new TarifStandard()),
                new Troncon(rabat, kenitra, 45, new TarifExpress())));
        System.out.printf(Locale.FRANCE, "[Strategy] Estimation en préparation : %.2f DH%n", expedition.estimerCout());
        System.out.println("[State] Envoi : les deux abonnés vont être notifiés");
        expedition.expedier();
        montrerRefus("Modification en transit", () -> expedition.definirItineraire(List.of()), expedition);
        montrerRefus("Second envoi", expedition::expedier, expedition);
        expedition.desabonner(client);
        System.out.println("[Observer] Information client désabonnée");
        System.out.println("[State] Livraison : seul le tableau de bord sera notifié");
        expedition.confirmerLivraison();
        montrerRefus("Seconde livraison", expedition::confirmerLivraison, expedition);
        System.out.println("[State] État final : " + expedition.getEtat());
    }

    private static void montrerRefus(String action, Runnable operation, Expedition expedition) {
        try {
            operation.run();
            throw new AssertionError("L'opération aurait dû être refusée : " + action);
        } catch (IllegalStateException exception) {
            System.out.println("[Refus] " + action + " | état conservé : " + expedition.getEtat());
        }
    }
}
