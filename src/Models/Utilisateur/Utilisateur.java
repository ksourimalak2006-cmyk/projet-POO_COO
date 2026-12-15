import java.util.ArrayList;
import java.util.List;

public abstract class Utilisateur {

    private int id;
    private String nom;
    private String email;
    private String motDePasse;
    private String telephone;
    private String adresse;
    private boolean actif;

    private List<Notification> notifications;

    public Utilisateur(int id, String nom, String email,
                       String motDePasse, String telephone,
                       String adresse) {

        this.id = id;
        this.nom = nom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.telephone = telephone;
        this.adresse = adresse;
        this.actif = false;

        this.notifications = new ArrayList<>();
    }

    public boolean seConnecter(String email, String mdp) {

        return this.email.equals(email)
                && this.motDePasse.equals(mdp)
                && this.actif;
    }

    public void recevoirNotification(String message) {

        notifications.add(new Notification(message));
    }

    public abstract String getRole();

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getEmail() {
        return email;
    }

    public String getTelephone() {
        return telephone;
    }

    public String getAdresse() {
        return adresse;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public List<Notification> getNotifications() {
        return notifications;
    }
