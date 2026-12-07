package ma.enset.expedition.gui;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import ma.enset.expedition.*;
import ma.enset.expedition.aop.ContexteUtilisateur;
import ma.enset.expedition.aop.ContexteUtilisateur.Role;
import ma.enset.expedition.aop.JournalAop;

import java.util.ArrayList;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

/** Vue JavaFX : les validations, tarifs et transitions restent dans le modèle. */
public final class ExpeditionApplication extends Application {
    private Expedition expedition;
    private final TextField reference = champ("reference", "C-001");
    private final TextField poids = champ("poids", "2");
    private final TextField departCode = champ("departCode", "CAS");
    private final TextField departNom = champ("departNom", "Casablanca");
    private final TextField arriveeCode = champ("arriveeCode", "RAB");
    private final TextField arriveeNom = champ("arriveeNom", "Rabat");
    private final TextField distance = champ("distance", "90");
    private final ComboBox<TypeSite> departType = types(TypeSite.DEPOT);
    private final ComboBox<TypeSite> arriveeType = types(TypeSite.CENTRE_TRI);
    private final ComboBox<String> tarif = new ComboBox<>(FXCollections.observableArrayList("STANDARD", "EXPRESS"));
    private final ComboBox<Role> role = new ComboBox<>(FXCollections.observableArrayList(Role.values()));
    private final CheckBox suivi = new CheckBox("Suivi renforcé · +3 DH");
    private final CheckBox manutention = new CheckBox("Manutention spéciale · +7 DH");
    private final CheckBox notifications = new CheckBox("Recevoir les notifications Observer");
    private final Label etat = new Label("Aucune expédition");
    private final Label cout = new Label("— DH");
    private final Label colis = new Label("Créez un colis pour commencer");
    private final Label resultat = new Label("Les rôles sont simulés pour la démonstration.");
    private final TextArea journal = new TextArea();
    private final CheckBox details = new CheckBox("Tous les appels AOP");
    private final TableView<Ligne> table = new TableView<>();
    private final VBox editeur = new VBox(12);
    private Button envoyer;
    private Button livrer;
    private final Consumer<String> sortieJournal = this::afficherJournal;
    private final Abonne observateur = e -> afficherJournal("[Observer] " + e.getColis().reference() + " → " + e.getEtat());

    private record Ligne(Troncon troncon, String tarif, boolean suivi, boolean manutention) { }

    @Override public void start(Stage fenetre) {
        role.setId("role"); role.setValue(Role.VISITEUR);
        role.setOnAction(e -> { ContexteUtilisateur.definirRole(role.getValue());
            resultat.setText("Rôle simulé sélectionné : " + role.getValue()); });
        ContexteUtilisateur.effacer();
        // Refus par défaut si l'utilisateur a lancé la JVM sans tissage.
        if (!securiteActive()) {
            new Alert(Alert.AlertType.ERROR, "Agent AspectJ absent. Lancez ./run-javafx.sh").showAndWait();
            Platform.exit(); return;
        }
        ContexteUtilisateur.definirRole(Role.VISITEUR);
        JournalAop.abonner(sortieJournal);
        tarif.setId("tarif"); tarif.setValue("STANDARD"); tarif.setMaxWidth(Double.MAX_VALUE);
        suivi.setId("suivi"); manutention.setId("manutention");
        notifications.setId("notifications"); notifications.setSelected(true);
        notifications.setOnAction(e -> {
            if (expedition != null) {
                if (notifications.isSelected()) expedition.abonner(observateur);
                else expedition.desabonner(observateur);
            }
            afficherJournal("[Interface] Notifications " + (notifications.isSelected() ? "activées" : "désactivées"));
        });
        etat.setId("etat"); cout.setId("cout"); resultat.setId("resultat");
        journal.setId("journal"); journal.setEditable(false); journal.setWrapText(false);
        journal.setPrefRowCount(5);
        table.setId("troncons"); table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Ajoutez le premier tronçon de l'itinéraire."));
        colonne("Départ", l -> l.troncon().getDepart().code());
        colonne("Arrivée", l -> l.troncon().getArrivee().code());
        colonne("Distance", l -> nombre(l.troncon().getDistanceKm()) + " km");
        colonne("Tarif", Ligne::tarif);
        colonne("Options", l -> (l.suivi() ? "Suivi " : "") + (l.manutention() ? "Manutention" : ""));

        Label titre = new Label("Gestion des expéditions"); titre.getStyleClass().add("titre");
        Label sousTitre = new Label("Design Patterns & AOP  /  ENSET · GLSID"); sousTitre.getStyleClass().add("secondaire");
        Region espace = new Region(); HBox.setHgrow(espace, Priority.ALWAYS);
        HBox entete = new HBox(16, new VBox(5, titre, sousTitre), espace, new VBox(5, new Label("Rôle simulé"), role));
        GridPane creation = new GridPane(); creation.setHgap(12); creation.setVgap(6);
        creation.addRow(0, new Label("Référence du colis"), new Label("Poids (kg)"));
        creation.addRow(1, reference, poids, bouton("Créer / nouvelle expédition", "creer", this::creer));
        VBox identite = carte(new Label("01  COLIS"), creation, colis);

        GridPane sites = new GridPane(); sites.setHgap(8); sites.setVgap(8);
        sites.addRow(0, new Label("Départ · code"), new Label("Arrivée · code"));
        sites.addRow(1, departCode, arriveeCode);
        sites.addRow(2, new Label("Nom du départ"), new Label("Nom de l'arrivée"));
        sites.addRow(3, departNom, arriveeNom);
        sites.addRow(4, departType, arriveeType);
        sites.addRow(5, new Label("Distance (km)"), new Label("Politique tarifaire"));
        sites.addRow(6, distance, tarif);
        editeur.getChildren().addAll(sites, suivi, manutention,
                bouton("Ajouter le tronçon", "ajouter", this::ajouter),
                bouton("Appliquer tarif/options à la sélection", "options", this::modifierOptions),
                bouton("Retirer le tronçon sélectionné", "retirer", this::retirer));
        editeur.setDisable(true);
        ScrollPane formulaire = new ScrollPane(editeur);
        formulaire.setFitToWidth(true); formulaire.setPrefViewportHeight(260);
        VBox gauche = carte(new Label("02  TRONÇON & OPTIONS"), formulaire);
        VBox.setVgrow(formulaire, Priority.ALWAYS);
        gauche.setPrefWidth(390);
        envoyer = bouton("Expédier", "expedier", () -> expedition.expedier());
        livrer = bouton("Confirmer la livraison", "livrer", () -> expedition.confirmerLivraison());
        envoyer.getStyleClass().add("principal");
        VBox droite = carte(new Label("03  ITINÉRAIRE ORDONNÉ"), table,
                new HBox(24, new VBox(5, new Label("État actuel"), etat), new VBox(5, new Label("Coût total"), cout)),
                new HBox(10, envoyer, livrer), notifications);
        etat.getStyleClass().add("indicateur"); cout.getStyleClass().add("indicateur");
        VBox.setVgrow(table, Priority.ALWAYS); HBox.setHgrow(droite, Priority.ALWAYS);
        HBox centre = new HBox(16, gauche, droite);
        resultat.setWrapText(true);
        VBox logs = carte(new HBox(16, new Label("JOURNAL AOP & NOTIFICATIONS"), details,
                bouton("Effacer le journal", "effacer", journal::clear)), journal);
        VBox racine = new VBox(10, entete, identite, centre, resultat, logs);
        racine.setPadding(new Insets(16)); racine.getStyleClass().add("racine");
        VBox.setVgrow(centre, Priority.ALWAYS);
        ScrollPane scroll = new ScrollPane(racine); scroll.setFitToWidth(true); scroll.setFitToHeight(true);
        Scene scene = new Scene(scroll, 1150, 780);
        scene.getStylesheets().add(getClass().getResource("interface.css").toExternalForm());
        fenetre.setTitle("Expéditions · Design Patterns & AOP"); fenetre.setScene(scene);
        fenetre.setMinWidth(1000); fenetre.setMinHeight(720);
        actualiser(); fenetre.show();
    }

    private boolean securiteActive() {
        try { new Expedition(new Colis("VERIFICATION", 1)).expedier(); return false; }
        catch (SecurityException attendu) { return true; }
        catch (IllegalStateException absent) { return false; }
    }

    private void creer() {
        Expedition nouvelle = new Expedition(new Colis(reference.getText().trim(), lire(poids)));
        if (expedition != null) expedition.desabonner(observateur);
        expedition = nouvelle;
        if (notifications.isSelected()) expedition.abonner(observateur);
        table.getItems().clear();
        colis.setText("Colis " + nouvelle.getColis().reference() + " · " + nombre(nouvelle.getColis().poidsKg()) + " kg");
        afficherJournal("[Interface] Nouvelle expédition créée (en mémoire).");
    }

    private PolitiqueTarifaire politique() {
        PolitiqueTarifaire p = "EXPRESS".equals(tarif.getValue()) ? new TarifExpress() : new TarifStandard();
        if (suivi.isSelected()) p = new SuiviRenforce(p);
        if (manutention.isSelected()) p = new ManutentionSpeciale(p);
        return p;
    }

    private void ajouter() {
        var troncon = new Troncon(new Site(departCode.getText().trim(), departNom.getText().trim(), departType.getValue()),
                new Site(arriveeCode.getText().trim(), arriveeNom.getText().trim(), arriveeType.getValue()), lire(distance), politique());
        var parcours = new ArrayList<>(expedition.getItineraire()); parcours.add(troncon);
        expedition.definirItineraire(parcours);
        table.getItems().add(new Ligne(troncon, tarif.getValue(), suivi.isSelected(), manutention.isSelected()));
        departCode.setText(arriveeCode.getText()); departNom.setText(arriveeNom.getText()); departType.setValue(arriveeType.getValue());
        arriveeCode.clear(); arriveeNom.clear();
    }

    private int selection() {
        int index = table.getSelectionModel().getSelectedIndex();
        if (index < 0) throw new IllegalArgumentException("Sélectionnez un tronçon dans le tableau.");
        return index;
    }

    private void modifierOptions() {
        int index = selection(); Ligne ligne = table.getItems().get(index);
        ligne.troncon().changerPolitique(politique());
        table.getItems().set(index, new Ligne(ligne.troncon(), tarif.getValue(), suivi.isSelected(), manutention.isSelected()));
    }

    private void retirer() {
        int index = selection();
        var parcours = new ArrayList<>(expedition.getItineraire()); parcours.remove(index);
        expedition.definirItineraire(parcours);
        table.getItems().remove(index);
    }

    private void executer(Runnable operation) {
        try {
            ContexteUtilisateur.definirRole(role.getValue());
            operation.run();
            resultat.setText("Opération effectuée."); resultat.setStyle("-fx-text-fill: #14765b;");
        } catch (RuntimeException erreur) {
            resultat.setText("Refus : " + erreur.getMessage()); resultat.setStyle("-fx-text-fill: #ba3434;");
            afficherJournal("[Interface] Refus : " + erreur.getMessage());
        } finally { actualiser(); }
    }

    private void actualiser() {
        boolean existe = expedition != null;
        envoyer.setDisable(!existe); livrer.setDisable(!existe);
        editeur.setDisable(!existe || !"Préparation".equals(expedition.getEtat()));
        if (existe) {
            etat.setText(expedition.getEtat());
            cout.setText(expedition.itineraireValide() ? nombre(expedition.estimerCout()) + " DH" : "Itinéraire à compléter");
        }
    }

    private void afficherJournal(String message) {
        if (!Platform.isFxApplicationThread()) { Platform.runLater(() -> afficherJournal(message)); return; }
        if (message.startsWith("[AOP]") && !details.isSelected()
                && !message.startsWith("[AOP] Expedition.expedier()")
                && !message.startsWith("[AOP] Expedition.confirmerLivraison()")) return;
        journal.appendText(message + System.lineSeparator());
        if (journal.getLength() > 24000) journal.deleteText(0, journal.getLength() - 20000);
    }

    @Override public void stop() {
        JournalAop.desabonner(sortieJournal);
        if (expedition != null) expedition.desabonner(observateur);
        ContexteUtilisateur.effacer();
    }

    private Button bouton(String texte, String id, Runnable action) {
        Button b = new Button(texte); b.setId(id); b.setOnAction(e -> executer(action)); return b;
    }
    private void colonne(String titre, Function<Ligne, String> valeur) {
        TableColumn<Ligne, String> c = new TableColumn<>(titre);
        c.setCellValueFactory(v -> new ReadOnlyStringWrapper(valeur.apply(v.getValue()))); table.getColumns().add(c);
    }
    private static TextField champ(String id, String valeur) { TextField t = new TextField(valeur); t.setId(id); t.setPrefColumnCount(11); return t; }
    private static ComboBox<TypeSite> types(TypeSite valeur) { ComboBox<TypeSite> c = new ComboBox<>(FXCollections.observableArrayList(TypeSite.values())); c.setValue(valeur); c.setMaxWidth(Double.MAX_VALUE); return c; }
    private static VBox carte(javafx.scene.Node... contenu) { VBox v = new VBox(8, contenu); v.getStyleClass().add("carte"); return v; }
    private static double lire(TextField champ) { return Double.parseDouble(champ.getText().trim().replace(',', '.')); }
    private static String nombre(double valeur) { return String.format(Locale.FRANCE, "%.2f", valeur); }
}
