package ma.enset.expedition;

import java.util.List;
import ma.enset.expedition.aop.ContexteUtilisateur;
import ma.enset.expedition.aop.ContexteUtilisateur.Role;
import java.util.Locale;
import java.util.Scanner;
import java.util.NoSuchElementException;

public final class Main {
    public static void main(String[] args) {
        try {
            if (args.length > 0 && args[0].equals("aop")) {
                demonstrationAop();
            } else if (args.length > 0 && args[0].equals("patterns")) {
                ContexteUtilisateur.definirRole(Role.AGENT);
                demonstrationPatterns();
            } else {
                demonstrationInteractive();
            }
        } finally {
            ContexteUtilisateur.effacer();
        }
    }

    private static void demonstrationInteractive() {
        // Vérifie le tissage avant de proposer des opérations sensibles.
        ContexteUtilisateur.effacer();
        try {
            new Expedition(new Colis("VERIFICATION-AOP", 1)).expedier();
            throw new IllegalStateException("Aspect de sécurité inactif");
        } catch (SecurityException attendu) {
            System.out.println("AOP active. Saisie interactive (rôles simulés). Décimales : point ou virgule.");
        } catch (IllegalStateException absent) {
            System.out.println("Lancer avec ./run-demo.sh pour activer l'agent AspectJ.");
            return;
        }
        Scanner clavier = new Scanner(System.in);
        try {
            Expedition expedition = null;
            while (expedition == null) {
                try {
                    String reference = saisir(clavier, "Référence du colis : ");
                    double poids = nombre(clavier, "Poids (kg) : ");
                    String depart = saisir(clavier, "Site de départ (code et nom) : ");
                    String arrivee = saisir(clavier, "Site d'arrivée (code et nom) : ");
                    double distance = nombre(clavier, "Distance (km) : ");
                    String tarif = saisir(clavier, "Tarif STANDARD ou EXPRESS : ").toUpperCase(Locale.ROOT);
                    PolitiqueTarifaire politique = switch (tarif) {
                        case "STANDARD" -> new TarifStandard();
                        case "EXPRESS" -> new TarifExpress();
                        default -> throw new IllegalArgumentException("Tarif inconnu");
                    };
                    var candidate = new Expedition(new Colis(reference, poids));
                    candidate.definirItineraire(List.of(new Troncon(
                            new Site(depart, depart, TypeSite.DEPOT),
                            new Site(arrivee, arrivee, TypeSite.POINT_RELAIS), distance, politique)));
                    expedition = candidate;
                    System.out.printf(Locale.FRANCE, "Colis %s : %s -> %s, %.2f kg, %.2f km, %s%n",
                            reference, depart, arrivee, poids, distance, tarif);
                    System.out.printf(Locale.FRANCE, "Estimation : %.2f DH%n", expedition.estimerCout());
                } catch (IllegalArgumentException erreur) {
                    System.out.println("Saisie invalide : " + erreur.getMessage() + ". Recommencez les champs.");
                }
            }
            Role role = Role.VISITEUR;
            ContexteUtilisateur.definirRole(role);
            while (true) {
                System.out.println("Rôle : " + role + " | État : " + expedition.getEtat());
                System.out.println("1 = changer rôle | 2 = expédier | 3 = confirmer livraison | 0 = quitter");
                String choix = saisir(clavier, "Choix : ");
                if (choix.equals("0")) return;
                try {
                    switch (choix) {
                        case "1" -> {
                            Role nouveauRole = Role.valueOf(saisir(clavier, "Rôle AGENT ou VISITEUR : ")
                                    .toUpperCase(Locale.ROOT));
                            role = nouveauRole;
                            ContexteUtilisateur.definirRole(role);
                        }
                        case "2" -> {
                            expedition.expedier();
                            System.out.println("Envoi accepté.");
                        }
                        case "3" -> {
                            expedition.confirmerLivraison();
                            System.out.println("Livraison confirmée.");
                        }
                        default -> System.out.println("Choix inconnu.");
                    }
                } catch (SecurityException | IllegalStateException | IllegalArgumentException erreur) {
                    System.out.println("Refus : " + erreur.getMessage());
                }
            }
        } catch (NoSuchElementException fin) {
            System.out.println("Fin de saisie.");
        }
    }

    private static String saisir(Scanner clavier, String message) {
        System.out.print(message);
        return clavier.nextLine().trim();
    }

    private static double nombre(Scanner clavier, String message) {
        return Double.parseDouble(saisir(clavier, message).replace(',', '.'));
    }

    private static void demonstrationAop() {
        var expedition = new Expedition(new Colis("AOP-001", 2));
        expedition.definirItineraire(List.of(new Troncon(
                new Site("CAS", "Casablanca", TypeSite.DEPOT),
                new Site("RAB", "Rabat", TypeSite.CENTRE_TRI), 90, new TarifStandard())));
        ContexteUtilisateur.definirRole(Role.VISITEUR);
        System.out.println("[Démo] VISITEUR tente d'expédier");
        refuserAcces(expedition::expedier, expedition);
        ContexteUtilisateur.definirRole(Role.AGENT);
        expedition.expedier();
        System.out.println("[Démo] AGENT a expédié : " + expedition.getEtat());
        ContexteUtilisateur.definirRole(Role.VISITEUR);
        System.out.println("[Démo] VISITEUR tente de confirmer la livraison");
        refuserAcces(expedition::confirmerLivraison, expedition);
        ContexteUtilisateur.definirRole(Role.AGENT);
        expedition.confirmerLivraison();
        System.out.println("[Démo] AGENT a confirmé : " + expedition.getEtat());
        montrerRefus("Seconde livraison par AGENT", expedition::confirmerLivraison, expedition);
    }

    private static void refuserAcces(Runnable action, Expedition expedition) {
        try {
            action.run();
            throw new AssertionError("Accès non protégé : lancer avec l'agent AspectJ");
        } catch (SecurityException exception) {
            System.out.println("[Démo] Accès refusé, état conservé : " + expedition.getEtat());
        }
    }

    private static void demonstrationPatterns() {
        var casa = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        var rabat = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
        var kenitra = new Site("KEN", "Kénitra", TypeSite.POINT_RELAIS);
        var expedition = new Expedition(new Colis("COLIS-001", 2));
        var tableau = new TableauDeBord();
        var client = new InformationClient();
        expedition.abonner(tableau);
        expedition.abonner(client);
        System.out.println("=== Démonstration State et Observer avec AOP ===");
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
