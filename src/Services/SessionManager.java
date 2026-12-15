package Services;

import Models.Administrateur;
import Models.Annonce;
import Models.Transaction;
import Models.Utilisateur;
import Models.enums.StatutAnnonce;
import Models.exceptions.PoidsInvalideException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;


public class SessionManager {


    public static final String VUE_CONNEXION   = "/view/connexion.fxml";
    public static final String VUE_INSCRIPTION = "/view/inscription.fxml";
    public static final String VUE_ACHETEUR    = "/view/acheteur.fxml";
    public static final String VUE_PRODUCTEUR  = "/view/producteur.fxml";
    public static final String VUE_ADMIN       = "/view/admin.fxml";

    private static SessionManager instance;

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    private final GestionnaireCentral gestionnaire = new GestionnaireCentral();
    private final AuthService authService;
    private final List<Transaction> transactions = new ArrayList<>();
    private Utilisateur utilisateurCourant;

    private SessionManager() {
        try {
            DonneesTest.charger(gestionnaire);
        } catch (PoidsInvalideException e) {
            throw new IllegalStateException("Jeu de test invalide : " + e.getMessage(), e);
        }

        // Compte admin de test + validation des comptes de test (temporaire)
        Administrateur admin = new Administrateur(99, "Admin", "admin@ecocity.tn",
                "admin123", "20000000", "Tunis");
        gestionnaire.ajouterUtilisateur(admin);
        for (Utilisateur u : new ArrayList<>(gestionnaire.getUtilisateurs())) {
            if (u != admin) {
                admin.validerCompte(u);
            }
        }

        // AuthService créé APRÈS le chargement : les ids ne se chevauchent pas
        this.authService = new AuthService(gestionnaire.getUtilisateurs());
    }

    public GestionnaireCentral getGestionnaire() { return gestionnaire; }
    public AuthService getAuthService() { return authService; }
    public List<Transaction> getTransactions() { return transactions; }
    public Utilisateur getUtilisateurCourant() { return utilisateurCourant; }
    public void setUtilisateurCourant(Utilisateur u) { this.utilisateurCourant = u; }
    public void deconnecter() { this.utilisateurCourant = null; }

    /** Libère la capacité de l'acheteur et remet en ligne les réservations expirées. */
    public void rafraichirExpirations() {
        for (Annonce a : gestionnaire.getAnnonces()) {
            if (a.getStatut() == StatutAnnonce.RESERVEE && a.estExpiree()) {
                a.getAcheteur().libererCapacite(a.getDechet().getPoids());
                a.verifierExpiration();
            }
        }
    }

    public String vuePourRole(String role) {
        switch (role) {
            case "Administrateur": return VUE_ADMIN;
            case "Producteur":     return VUE_PRODUCTEUR;
            case "Acheteur":       return VUE_ACHETEUR;
            default: throw new IllegalArgumentException("Rôle inconnu : " + role);
        }
    }

    /**
     * Remplace la scène de la fenêtre qui contient `source` par la vue FXML demandée.
     * En cas de problème, une fenêtre d'erreur s'affiche (au lieu d'un clic "qui ne fait rien").
     */
    public void afficher(Node source, String vue) {
        try {
            URL url = SessionManager.class.getResource(vue);
            if (url == null) {
                throw new IOException("Fichier FXML introuvable : " + vue);
            }
            Parent root = FXMLLoader.load(url);
            Stage stage = (Stage) source.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("EcoCity");
        } catch (Exception e) {
            e.printStackTrace();
            // On remonte à la cause d'origine (ex. : erreur dans initialize() d'un contrôleur)
            Throwable cause = e;
            while (cause.getCause() != null) {
                cause = cause.getCause();
            }
            Alert alerte = new Alert(Alert.AlertType.ERROR);
            alerte.setTitle("Erreur");
            alerte.setHeaderText("Impossible d'ouvrir la vue " + vue);
            alerte.setContentText(cause.toString());
            alerte.showAndWait();
        }
    }
}