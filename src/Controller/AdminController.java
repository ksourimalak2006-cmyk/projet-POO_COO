package Controller;

import Models.Acheteur;
import Models.Administrateur;
import Models.Producteur;
import Models.Transaction;
import Models.Utilisateur;
import Services.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminController {

    @FXML private Label tonnageLabel, caLabel, commissionsLabel, co2Label;
    @FXML private Button btnNavNotifications, btnDeconnexion, btnValider, btnSuspendre;
    @FXML private TableView<Utilisateur> comptesTable;
    @FXML private TableColumn<Utilisateur, String> colNom, colRole, colCategorie, colStatut;
    @FXML private BarChart<String, Number> tonnageChart;

    private final SessionManager session = SessionManager.getInstance();
    private Administrateur admin;

    @FXML
    private void initialize() {
        admin = (Administrateur) session.getUtilisateurCourant();

        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));
        colRole.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole()));
        colCategorie.setCellValueFactory(c -> {
            Utilisateur u = c.getValue();
            String cat = "";
            if (u instanceof Producteur) cat = ((Producteur) u).getTypeProducteur().getLibelle();
            else if (u instanceof Acheteur) cat = ((Acheteur) u).getTypeAcheteur().getLibelle();
            return new SimpleStringProperty(cat);
        });
        colStatut.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().isActif() ? "Actif" : "En attente / suspendu"));

        btnValider.setOnAction(e -> changerStatut(true));
        btnSuspendre.setOnAction(e -> changerStatut(false));
        btnNavNotifications.setOnAction(e -> Outils.afficherNotifications(admin));
        btnDeconnexion.setOnAction(e -> {
            session.deconnecter();
            session.afficher(btnDeconnexion, SessionManager.VUE_CONNEXION);
        });

        rafraichir();
    }

    private void changerStatut(boolean valider) {
        Utilisateur u = comptesTable.getSelectionModel().getSelectedItem();
        if (u == null) { Outils.info("Sélectionnez d'abord un compte."); return; }
        if (valider) admin.validerCompte(u); else admin.suspendreCompte(u);
        comptesTable.refresh();
    }

    private void rafraichir() {
        // Comptes (hors administrateurs)
        List<Utilisateur> comptes = new ArrayList<>();
        for (Utilisateur u : session.getGestionnaire().getUtilisateurs()) {
            if (!(u instanceof Administrateur)) comptes.add(u);
        }
        comptesTable.setItems(FXCollections.observableArrayList(comptes));

        // Statistiques à partir des transactions
        double kg = 0, ca = 0, commissions = 0, co2 = 0;
        Map<String, Double> parType = new LinkedHashMap<>();
        for (Transaction t : session.getTransactions()) {
            kg += t.getPoidsReel();
            ca += t.getMontant();
            commissions += t.getCommission();
            co2 += t.getPoidsReel() * t.getAnnonce().getDechet().getFacteurCO2();
            parType.merge(Outils.typeDe(t.getAnnonce().getDechet()), t.getPoidsReel(), Double::sum);
        }
        tonnageLabel.setText(String.format("%.3f t", kg / 1000));
        caLabel.setText(String.format("%.3f DT", ca));
        commissionsLabel.setText(String.format("%.3f DT", commissions));
        co2Label.setText(String.format("%.1f kg", co2));

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (Map.Entry<String, Double> e : parType.entrySet()) {
            serie.getData().add(new XYChart.Data<>(e.getKey(), e.getValue()));
        }
        tonnageChart.getData().setAll(serie);
    }
}