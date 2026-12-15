package Models;

import Models.*;

import Models.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Utilisateur {
    private final int id;
    private String nom;
    private final String email;
    private String motDePasse;          // sans getter
    private String telephone;
    private String adresse;
    private boolean actif;            // faux tant que l'admin n'a pas validé
    private final List<Notification> notifications = new ArrayList<>();

    protected Utilisateur(int id, String nom, String email, String motDePasse,
                          String telephone, String adresse) {
        this.id = id;
        this.nom = nom;
        this.email = email.trim().toLowerCase();
        this.motDePasse = motDePasse;
        this.telephone = telephone;
        this.adresse = adresse;
        this.actif = false;
    }

    public boolean seConnecter(String email, String mdp) {
        return actif && emailCorrect(email) && motDePasseCorrect(mdp);
    }
    public boolean emailCorrect(String saisi) {
        return saisi != null && email.equals(saisi.trim().toLowerCase());
    }
    public boolean motDePasseCorrect(String saisi) {
        return saisi != null && motDePasse.equals(saisi);
    }
    public void recevoirNotification(String message) {
        notifications.add(new Notification(message));
    }

    /* Renvoie le rôle, pour choisir l'écran après connexion. */
    public abstract String getRole();

    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getEmail() { return email; }
    public String getTelephone() { return telephone; }
    public String getAdresse() { return adresse; }
    public boolean isActif() { return actif; }
    public List<Notification> getNotifications() { return Collections.unmodifiableList(notifications); }
    public void setNom(String nom) { this.nom = nom; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public void setMotDePasse(String nouveauMotDePasse) { this.motDePasse = nouveauMotDePasse; }

    /*Réservé à l'Administrateur (même package). */
    void setActif(boolean actif) { this.actif = actif; }
}
