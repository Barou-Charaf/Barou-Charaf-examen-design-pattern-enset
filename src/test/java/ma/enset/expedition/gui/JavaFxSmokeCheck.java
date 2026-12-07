package ma.enset.expedition.gui;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import ma.enset.expedition.aop.ContexteUtilisateur.Role;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

/** Contrôle graphique explicite : nécessite un affichage, hors suite JUnit standard. */
public final class JavaFxSmokeCheck {
    private static Scene scene;
    public static void main(String[] args) {
        Platform.startup(() -> {
            var application = new ExpeditionApplication();
            var stage = new Stage();
            try {
                application.start(stage);
                scene = stage.getScene();
                Platform.runLater(() -> {
                    int resultat = 0;
                    try {
                        verifierScenario();
                        System.out.println("JAVAFX SMOKE SUCCESS : saisie, itinéraire, options, rôles, transitions, journal et notifications");
                    } catch (Throwable erreur) {
                        erreur.printStackTrace(); resultat = 1;
                    } finally {
                        application.stop(); stage.close(); Platform.exit(); System.exit(resultat);
                    }
                });
            } catch (Throwable erreur) { erreur.printStackTrace(); Platform.exit(); System.exit(1); }
        });
    }

    private static void verifierScenario() throws Exception {
        texte("poids", "-2"); clic("creer");
        contient("resultat", "Refus");
        texte("poids", "2"); clic("creer"); clic("ajouter");
        contient("cout", "15,20 DH");
        TableView<?> table = (TableView<?>) scene.lookup("#troncons");
        table.getSelectionModel().select(0);
        ((CheckBox) scene.lookup("#suivi")).setSelected(true);
        ((CheckBox) scene.lookup("#manutention")).setSelected(true);
        clic("options"); contient("cout", "25,20 DH");
        texte("departCode", "AUTRE"); texte("arriveeCode", "KEN"); texte("arriveeNom", "Kénitra");
        clic("ajouter"); contient("resultat", "continu");
        if (table.getItems().size() != 1) throw new AssertionError("Le parcours invalide a été ajouté");
        texte("departCode", "RAB");
        clic("effacer"); clic("expedier");
        contient("resultat", "AGENT"); contient("etat", "Préparation");
        journalContient("Expedition.expedier() : EXCEPTION SecurityException");
        capture("target/javafx-refus.png");
        @SuppressWarnings("unchecked") ComboBox<Role> roles = (ComboBox<Role>) scene.lookup("#role");
        roles.setValue(Role.AGENT); clic("expedier"); contient("etat", "En transit");
        journalContient("[Observer] C-001 → En transit");
        if (!scene.lookup("#ajouter").isDisabled()) throw new AssertionError("Édition encore active en transit");
        roles.setValue(Role.VISITEUR); clic("livrer"); contient("etat", "En transit");
        journalContient("Expedition.confirmerLivraison() : EXCEPTION SecurityException");
        ((CheckBox) scene.lookup("#notifications")).fire();
        roles.setValue(Role.AGENT); clic("effacer"); clic("livrer"); contient("etat", "Livrée");
        journalContient("Expedition.confirmerLivraison() : SUCCÈS");
        if (((TextArea) scene.lookup("#journal")).getText().contains("[Observer]"))
            throw new AssertionError("Notification reçue après désabonnement");
        capture("target/javafx-livraison.png");
        clic("livrer"); contient("resultat", "Refus"); contient("etat", "Livrée");
        // Un nouveau colis doit repartir avec une liste vide et un état Préparation.
        clic("creer"); contient("etat", "Préparation");
        if (!table.getItems().isEmpty()) throw new AssertionError("Ancien parcours conservé");
    }

    private static void texte(String id, String texte) { ((TextField) scene.lookup("#" + id)).setText(texte); }
    private static void clic(String id) { ((Button) scene.lookup("#" + id)).fire(); }
    private static void contient(String id, String attendu) {
        String actuel = ((Label) scene.lookup("#" + id)).getText();
        if (!actuel.contains(attendu)) throw new AssertionError(id + " : " + actuel + " au lieu de " + attendu);
    }
    private static void journalContient(String attendu) {
        if (!((TextArea) scene.lookup("#journal")).getText().contains(attendu)) throw new AssertionError("Journal absent : " + attendu);
    }
    private static void capture(String fichier) throws Exception {
        scene.getRoot().applyCss(); scene.getRoot().layout();
        WritableImage image = scene.snapshot(null);
        BufferedImage sortie = new BufferedImage((int) image.getWidth(), (int) image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < sortie.getHeight(); y++)
            for (int x = 0; x < sortie.getWidth(); x++) sortie.setRGB(x, y, image.getPixelReader().getArgb(x, y));
        ImageIO.write(sortie, "png", new File(fichier));
    }
}
