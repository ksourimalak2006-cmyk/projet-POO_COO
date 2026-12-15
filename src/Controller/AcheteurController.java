package Controller;

import Models.Acheteur;
import Models.Annonce;
import Models.Collecte;
import Models.Transaction;
import Models.enums.StatutAnnonce;
import Models.exceptions.CapaciteDepasseeException;
import Services.GestionnaireCentral;
import Services.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AcheteurController {

    @FXML private ProgressBar capaciteBar;
    @FXML private Label capaciteLabel, messageLabel;
    @FXML private Button btnNavNotifications, btnDeconnexion, btnReserver, btnPlanifier, btnConfirmer;

    @FXML private ComboBox<String> typeFiltreCombo, triCombo, creneauCombo, vehiculeCombo;
    @FXML private TextField poidsMinField, quartierField, poidsReelField;
    @FXML private DatePicker dateCollectePicker;

    @FXML private TableView<Annonce> catalogueTable;
    @FXML private TableColumn<Annonce, String> colType, colPoids, colQualite, colQuartier, colPrix;

    private final SessionManager session = SessionManager.getInstance();
    private final GestionnaireCentral gestionnaire = session.getGestionnaire();
    private Acheteur acheteur;
    private Collecte collecteCourante;

    @FXML
    private void initialize() {
        acheteur = (Acheteur) session.getUtilisateurCourant();

        colType.setCellValueFactory(c ->
                new SimpleStringProperty(Outils.typeDe(c.getValue().getDechet())));
        colPoids.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDechet().getPoids() + " "
                        + c.getValue().getDechet().getUnite()));
        colQualite.setCellValueFactory(c ->
                new SimpleStringProperty(Outils.qualiteDe(c.getValue().getDechet())));
        colQuartier.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getProducteur().getAdresse()));
        colPrix.setCellValueFactory(c ->
                new SimpleStringProperty(String.format("%.3f DT",
                        c.getValue().getDechet().calculerPrix())));

        // Les filtres rafraîchissent le catalogue automatiquement
        typeFiltreCombo.valueProperty().addListener((o, a, b) -> rafraichir());
        triCombo.valueProperty().addListener((o, a, b) -> rafraichir());
        poidsMinField.textProperty().addListener((o, a, b) -> rafraichir());
        quartierField.textProperty().addListener((o, a, b) -> rafraichir());

        btnReserver.setOnAction(e -> reserver());
        btnPlanifier.setOnAction(e -> planifier());
        btnConfirmer.setOnAction(e -> confirmer());
        btnNavNotifications.setOnAction(e -> Outils.afficherNotifications(acheteur));
        btnDeconnexion.setOnAction(e -> {
            session.deconnecter();
            session.afficher(btnDeconnexion, SessionManager.VUE_CONNEXION);
        });

        dateCollectePicker.setValue(LocalDate.now());
        rafraichir();
    }

    // ---------- Catalogue ----------
    private void rafraichir() {
        session.rafraichirExpirations();

        double poidsMin = 0;
        try {
            if (!poidsMinField.getText().trim().isEmpty()) {
                poidsMin = Outils.parseDouble(poidsMinField.getText());
            }
        } catch (NumberFormatException ignore) { }

        String quartier = quartierField.getText().trim().toLowerCase();
        String type = typeFiltreCombo.getValue();

        List<Annonce> resultat = new ArrayList<>();
        for (Annonce a : gestionnaire.getAnnonces()) {
            if (a.getStatut() != StatutAnnonce.PUBLIEE) continue;
            if (!acheteur.accepte(a.getDechet())) continue;
            if (a.getDechet().getPoids() < poidsMin) continue;
            if (type != null && !type.equals("Tous")
                    && !type.equals(Outils.typeDe(a.getDechet()))) continue;
            if (!quartier.isEmpty()
                    && !a.getProducteur().getAdresse().toLowerCase().contains(quartier)) continue;
            resultat.add(a);
        }

        String tri = triCombo.getValue();
        if ("Prix croissant".equals(tri)) {
            resultat.sort((x, y) -> Double.compare(x.getDechet().calculerPrix(), y.getDechet().calculerPrix()));
        } else if ("Prix décroissant".equals(tri)) {
            resultat.sort((x, y) -> Double.compare(y.getDechet().calculerPrix(), x.getDechet().calculerPrix()));
        }

        catalogueTable.setItems(FXCollections.observableArrayList(resultat));
        majCapacite();
    }

    private void majCapacite() {
        capaciteBar.setProgress(acheteur.getQuantiteRecue() / acheteur.getCapaciteMensuelle());
        capaciteLabel.setText(String.format("%.1f kg restants", acheteur.capaciteRestante()));
    }

    // ---------- Actions ----------
    private void reserver() {
        Annonce a = catalogueTable.getSelectionModel().getSelectedItem();
        if (a == null) { message("Sélectionnez d'abord un lot.", true); return; }
        try {
            gestionnaire.reserverAnnonce(a.getId(), acheteur);
            message("Lot n°" + a.getId() + " réservé.", false);
            rafraichir();
        } catch (CapaciteDepasseeException | IllegalArgumentException | IllegalStateException ex) {
            message(ex.getMessage(), true);
        }
    }

    /** Regroupe toutes mes annonces réservées (pas encore planifiées) dans une collecte. */
    private void planifier() {
        LocalDate date = dateCollectePicker.getValue();
        if (date == null || date.isBefore(LocalDate.now())) {
            message("Choisissez une date de collecte valide.", true); return;
        }
        if (creneauCombo.getValue() == null) { message("Choisissez un créneau.", true); return; }
        if (vehiculeCombo.getValue() == null) { message("Choisissez un véhicule.", true); return; }

        List<Annonce> aPlanifier = new ArrayList<>();
        for (Annonce a : gestionnaire.getAnnonces()) {
            if (a.getStatut() == StatutAnnonce.RESERVEE && a.getAcheteur() == acheteur
                    && !dejaPlanifiee(a)) {
                aPlanifier.add(a);
            }
        }
        if (aPlanifier.isEmpty()) {
            message("Aucune réservation à planifier.", true); return;
        }

        Collecte c = new Collecte(gestionnaire.getCollectes().size() + 1,
                acheteur, date, creneauCombo.getValue());
        for (Annonce a : aPlanifier) c.ajouterAnnonce(a);
        gestionnaire.ajouterCollecte(c);
        collecteCourante = c;

        message(String.format("Collecte n°%d planifiée le %s (%s) : %d lot(s), %.1f kg.",
                c.getId(), date, c.getCreneau(), aPlanifier.size(), c.getPoidsTotal()), false);
    }

    private boolean dejaPlanifiee(Annonce a) {
        for (Collecte c : gestionnaire.getCollectes()) {
            if (c.getAnnonces().contains(a)) return true;
        }
        return false;
    }

    /** Confirme le prochain lot (encore réservé) de la collecte courante avec le poids réel saisi. */
    private void confirmer() {
        if (collecteCourante == null) {
            message("Planifiez d'abord une collecte.", true); return;
        }
        double poidsReel;
        try {
            poidsReel = Outils.parseDouble(poidsReelField.getText());
        } catch (NumberFormatException ex) {
            message("Le poids réel doit être un nombre.", true); return;
        }

        Annonce cible = null;
        for (Annonce a : collecteCourante.getAnnonces()) {
            if (a.getStatut() == StatutAnnonce.RESERVEE) { cible = a; break; }
        }
        if (cible == null) {
            message("Tous les lots de cette collecte sont déjà confirmés.", true); return;
        }

        try {
            Transaction t = collecteCourante.confirmer(cible, poidsReel);
            session.getTransactions().add(t);
            cible.getProducteur().recevoirNotification("Votre lot n°" + cible.getId()
                    + " a été collecté : " + t.getMontantProducteur() + " DT.");
            poidsReelField.clear();
            message(t.toString(), false);
            rafraichir();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            message(ex.getMessage(), true);
        }
    }

    private void message(String texte, boolean erreur) {
        messageLabel.getStyleClass().setAll(erreur ? "erreur" : "info");
        messageLabel.setText(texte);
    }
}
