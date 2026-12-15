package Controller;

import Models.Utilisateur;
import Services.AuthService;
import Services.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class ConnexionController {

    @FXML private TextField emailField;
    @FXML private PasswordField motDePasseField;
    @FXML private Label erreurLabel;
    @FXML private Button btnConnexion;
    @FXML private Hyperlink lienInscription;

    private final SessionManager session = SessionManager.getInstance();

    @FXML
    private void initialize() {
        btnConnexion.setOnAction(e -> seConnecter());
        motDePasseField.setOnAction(e -> seConnecter());   // touche Entrée
        lienInscription.setOnAction(e ->
                session.afficher(lienInscription, SessionManager.VUE_INSCRIPTION));
    }

    private void seConnecter() {
        try {
            Utilisateur u = session.getAuthService()
                    .authentifier(emailField.getText(), motDePasseField.getText());
            session.setUtilisateurCourant(u);
            session.afficher(btnConnexion, session.vuePourRole(u.getRole()));
        } catch (AuthService.AuthException ex) {
            erreurLabel.setText(ex.getMessage());
            erreurLabel.setVisible(true);
            erreurLabel.setManaged(true);
        }
    }
}
