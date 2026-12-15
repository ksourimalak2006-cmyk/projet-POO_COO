package Controller;

import Models.Utilisateur;
import Services.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.function.Consumer;

public class ConnexionController {

    @FXML private TextField emailField;
    @FXML private PasswordField motDePasseField;
    @FXML private Label messageLabel;

    private AuthService authService;
    private Consumer<Utilisateur> onConnexionReussie;   // navigation gérée par l'écran principal
    private Runnable onCreerCompte;

    public void setAuthService(AuthService authService) { this.authService = authService; }
    public void setOnConnexionReussie(Consumer<Utilisateur> action) { this.onConnexionReussie = action; }
    public void setOnCreerCompte(Runnable action) { this.onCreerCompte = action; }

    @FXML
    private void handleSeConnecter() {
        try {
            Utilisateur u = authService.authentifier(emailField.getText(), motDePasseField.getText());
            messageLabel.setText("");
            motDePasseField.clear();
            if (onConnexionReussie != null) {
                onConnexionReussie.accept(u);   // u.getRole() -> "Producteur" / "Acheteur" / "Administrateur"
            }
        } catch (AuthService.AuthException e) {
            messageLabel.setText(e.getMessage());
            motDePasseField.clear();
        }
    }

    @FXML
    private void handleCreerCompte() {
        if (onCreerCompte != null) onCreerCompte.run();
    }
}
