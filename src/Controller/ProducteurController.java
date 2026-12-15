package Controller;

import Models.Annonce;
import Models.Dechets.Dechet;
import Models.Producteur;
import Models.Transaction;
import Models.enums.QualiteTri;
import Models.enums.StatutAnnonce;
import Models.exceptions.PoidsInvalideException;
import Services.GestionnaireCentral;
import Services.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProducteurController {

    @FXML private Label totalVenduLabel, kgValorisesLabel, co2EviteLabel, badgeLabel;
    @FXML private ComboBox<String> typeDechetCombo, qualiteCombo;
    @FXML private TextField poidsField;
    @FXML private DatePicker dateDispoPicker;
    @FXML private Label prixLabel, consigneLabel, messageLabel;
    @FXML private Button btnPublier, btnRetirer, btnNavNotifications, btnDeconnexion;
    @FXML private TableView<Annonce> annoncesTable;
    @FXML private TableColumn<Annonce, String> colType, colPoids, colStatut;

    private final SessionManager session = SessionManager.getInstance();
    private final GestionnaireCentral gestionnaire = session.getGestionnaire();
    private Producteur producteur;

    @FXML
    private void initialize() {
        producteur = (Producteur) session.getUtilisateurCourant();

        colType.setCellValueFactory(c ->
                new SimpleStringProperty(Outils.typeDe(c.getValue().getDechet())));
        colPoids.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getDechet().getPoids() + " "
                        + c.getValue().getDechet().getUnite()));
        colStatut.setCellValueFactory(c ->
                new SimpleStringProperty(Outils.statutDe(c.getValue().getStatut())));

        dateDispoPicker.setValue(LocalDate.now());

        // Mise à jour live du prix indicatif et des consignes
        typeDechetCombo.valueProperty().addListener((o, a, b) -> majApercu());
        qualiteCombo.valueProperty().addListener((o, a, b) -> majApercu());
        poidsField.textProperty().addListener((o, a, b) -> majApercu());

        btnPublier.setOnAction(e -> publier());
        btnRetirer.setOnAction(e -> retirer());
        btnNavNotifications.setOnAction(e -> Outils.afficherNotifications(producteur));
        btnDeconnexion.setOnAction(e -> {
            session.deconnecter();
            session.afficher(btnDeconnexion, SessionManager.VUE_CONNEXION);
        });

        rafraichir();
    }

    // ---------- Aperçu prix / consignes ----------
    private void majApercu() {
        Enum<?> type = Outils.parseType(typeDechetCombo.getValue());
        consigneLabel.setText(type == null ? "" : "Consignes : " + Outils.consignes(type));

        QualiteTri qualite = Outils.parseQualite(qualiteCombo.getValue());
        if (type == null || qualite == null) {
            prixLabel.setText("Prix indicatif : — DT");
            return;
        }
        try {
            Dechet d = Outils.creerDechet(0, Outils.parseDouble(poidsField.getText()),
                    qualite, LocalDate.now(), type);
            prixLabel.setText(String.format("Prix indicatif : %.3f DT", d.calculerPrix()));
        } catch (NumberFormatException | PoidsInvalideException ex) {
            prixLabel.setText("Prix indicatif : — DT");
        }
    }

    // ---------- Actions ----------
    private void publier() {
        try {
            Enum<?> type = Outils.parseType(typeDechetCombo.getValue());
            QualiteTri qualite = Outils.parseQualite(qualiteCombo.getValue());
            LocalDate date = dateDispoPicker.getValue();

            if (type == null) { message("Veuillez choisir un type de déchet.", true); return; }
            if (qualite == null) { message("Veuillez choisir la qualité du tri.", true); return; }
            if (date == null || date.isBefore(LocalDate.now())) {
                message("Veuillez choisir une date de disponibilité valide.", true); return;
            }
            double poids = Outils.parseDouble(poidsField.getText());

            int idDechet = 1;
            for (Annonce a : gestionnaire.getAnnonces()) {
                idDechet = Math.max(idDechet, a.getDechet().getId() + 1);
            }

            Dechet dechet = Outils.creerDechet(idDechet, poids, qualite, date, type);
            gestionnaire.ajouterAnnonce(new Annonce(producteur, dechet));

            poidsField.clear();
            message("Lot publié avec succès.", false);
            rafraichir();

        } catch (NumberFormatException ex) {
            message("Le poids doit être un nombre.", true);
        } catch (PoidsInvalideException ex) {
            message(ex.getMessage(), true);
        }
    }

    private void retirer() {
        Annonce a = annoncesTable.getSelectionModel().getSelectedItem();
        if (a == null) { message("Sélectionnez d'abord une annonce.", true); return; }
        try {
            a.annuler();
            message("Lot retiré.", false);
            rafraichir();
        } catch (IllegalStateException ex) {
            message(ex.getMessage(), true);
        }
    }

    // ---------- Affichage ----------
    private void rafraichir() {
        session.rafraichirExpirations();

        List<Annonce> miennes = new ArrayList<>();
        for (Annonce a : gestionnaire.getAnnonces()) {
            if (a.getProducteur() == producteur) miennes.add(a);
        }
        annoncesTable.setItems(FXCollections.observableArrayList(miennes));

        double total = 0, kg = 0, co2 = 0;
        for (Transaction t : session.getTransactions()) {
            if (t.getAnnonce().getProducteur() == producteur) {
                total += t.getMontantProducteur();
                kg += t.getPoidsReel();
                co2 += t.getPoidsReel() * t.getAnnonce().getDechet().getFacteurCO2();
            }
        }
        totalVenduLabel.setText(String.format("%.3f DT", total));
        kgValorisesLabel.setText(String.format("%.1f kg", kg));
        co2EviteLabel.setText(String.format("%.1f kg", co2));
        badgeLabel.setText(producteur.getBadge());
    }

    private void message(String texte, boolean erreur) {
        messageLabel.getStyleClass().setAll(erreur ? "erreur" : "info");
        messageLabel.setText(texte);
    }
}