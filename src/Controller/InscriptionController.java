package Controller;

import Models.enums.TypeAcheteur;
import Models.enums.TypeProducteur;
import Services.AuthService;
import Services.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class InscriptionController {

    // Le formulaire n'a pas de champ "capacité" : valeur par défaut pour les acheteurs.
    private static final double CAPACITE_PAR_DEFAUT = 500;

    @FXML private TextField nomField;
    @FXML private TextField emailField;
    @FXML private TextField telephoneField;
    @FXML private TextField adresseField;
    @FXML private ComboBox<String> roleCombo;
    @FXML private ComboBox<Object> categorieCombo;
    @FXML private PasswordField motDePasseField;
    @FXML private PasswordField confirmationField;
    @FXML private Label messageLabel;
    @FXML private Button btnInscription;
    @FXML private Hyperlink lienConnexion;

    private final SessionManager session = SessionManager.getInstance();

    @FXML
    private void initialize() {
        roleCombo.valueProperty().addListener((obs, ancien, role) -> {
            categorieCombo.getItems().clear();
            if ("Producteur".equals(role)) {
                categorieCombo.getItems().addAll((Object[]) TypeProducteur.values());
            } else if ("Acheteur".equals(role)) {
                categorieCombo.getItems().addAll((Object[]) TypeAcheteur.values());
            }
        });
        btnInscription.setOnAction(e -> sInscrire());
        lienConnexion.setOnAction(e ->
                session.afficher(lienConnexion, SessionManager.VUE_CONNEXION));
    }

    private void sInscrire() {
        try {
            String role = roleCombo.getValue();
            if (role == null) throw new AuthService.AuthException("Veuillez choisir un rôle.");
            if (!motDePasseField.getText().equals(confirmationField.getText())) {
                throw new AuthService.AuthException("Les mots de passe ne correspondent pas.");
            }

            AuthService auth = session.getAuthService();
            Object categorie = categorieCombo.getValue();

            if (role.equals("Producteur")) {
                auth.inscrireProducteur(nomField.getText(), emailField.getText(),
                        motDePasseField.getText(), telephoneField.getText(),
                        adresseField.getText(), (TypeProducteur) categorie);
            } else {
                auth.inscrireAcheteur(nomField.getText(), emailField.getText(),
                        motDePasseField.getText(), telephoneField.getText(),
                        adresseField.getText(), (TypeAcheteur) categorie,
                        CAPACITE_PAR_DEFAUT);
            }

            Outils.info("Compte créé. Il sera activé après validation par un administrateur.");
            session.afficher(btnInscription, SessionManager.VUE_CONNEXION);

        } catch (AuthService.AuthException ex) {
            messageLabel.getStyleClass().setAll("erreur");
            messageLabel.setText(ex.getMessage());
        }
    }
}