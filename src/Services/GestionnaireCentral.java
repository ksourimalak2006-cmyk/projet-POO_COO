package Services;

import java.util.ArrayList;
import java.util.List;
import Models.*;
import Models.exceptions.CapaciteDepasseeException;

public class GestionnaireCentral {

    private List<Utilisateur> utilisateurs;
    private List<Annonce> annonces;
    private List<Collecte> collectes;
    private List<Notification> notifications;

    public GestionnaireCentral() {
        utilisateurs = new ArrayList<>();
        annonces = new ArrayList<>();
        collectes = new ArrayList<>();
        notifications = new ArrayList<>();
    }

    // Gestion des utilisateurs
    public void ajouterUtilisateur(Utilisateur u) {
        utilisateurs.add(u);
    }

    // Gestion des annonces
    public void ajouterAnnonce(Annonce a) {
        annonces.add(a);
    }

    public Annonce rechercherAnnonce(int id) {
        for (Annonce a : annonces) {
            if (a.getId() == id) {
                return a;
            }
        }
        return null;
    }

    // Réservation d'une annonce
    public void reserverAnnonce (int id, Acheteur acheteur) throws CapaciteDepasseeException {

        Annonce annonce = rechercherAnnonce(id);

        if (annonce == null) {
            throw new IllegalArgumentException(
                    "Annonce introuvable."
            );
        }

        acheteur.reserver(annonce);

        ajouterNotification(
                new Notification(
                        "Votre réservation de l'annonce "
                                + id + " est confirmée."
                )
        );
    }

    // Gestion des collectes
    public void ajouterCollecte(Collecte c) {
        collectes.add(c);
    }

    // Gestion des notifications
    public void ajouterNotification(Notification n) {
        notifications.add(n);
    }

    public void notifier(String message) {
        notifications.add(new Notification(message));
    }

    // Getters
    public List<Utilisateur> getUtilisateurs() {
        return utilisateurs;
    }

    public List<Annonce> getAnnonces() {
        return annonces;
    }

    public List<Collecte> getCollectes() {
        return collectes;
    }

    public List<Notification> getNotifications() {
        return notifications;
    }
}
