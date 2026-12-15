package Models;
import Models.Dechets.Dechet;
import Models.enums.StatutAnnonce;

import java.time.LocalDateTime;
public class Annonce {
    // (Valeur à confirmer avec l'équipe.)
    public static final int DELAI_EXPIRATION_JOURS = 7;

    // Compteur partagé par toutes les annonces, pour donner un numéro unique à chacune.
    private static int compteur = 1;

    private int id;
    private Producteur producteur;
    private Dechet dechet;
    private Acheteur acheteur;              // vide (null) tant que personne n'a réservé
    private StatutAnnonce statut;
    private LocalDateTime dateReservation;  // vide (null) tant que personne n'a réservé
    public Annonce(Producteur producteur, Dechet dechet) {
        this.id = compteur;
        compteur++;

        this.producteur = producteur;
        this.dechet = dechet;
        this.acheteur = null;
        this.statut = StatutAnnonce.PUBLIEE;
        this.dateReservation = null;
    }

    // ===================== RÉSERVATION =====================
    public void reserver(Acheteur a) {
        if (statut != StatutAnnonce.PUBLIEE) {
            throw new IllegalStateException("Ce lot n'est plus disponible.");
        }

        this.acheteur = a;
        this.statut = StatutAnnonce.RESERVEE;
        this.dateReservation = LocalDateTime.now();

        // On prévient le producteur
        producteur.recevoirNotification("Votre lot n°" + id + " a été réservé.");
    }
    // ===================== ANNULATION =====================
    public void annuler() {
        if (statut != StatutAnnonce.PUBLIEE) {
            throw new IllegalStateException(
                    "Impossible de retirer ce lot : il est déjà réservé, collecté ou annulé.");
        }

        this.statut = StatutAnnonce.ANNULEE;
    }
    public boolean estModifiable() {
        return statut == StatutAnnonce.PUBLIEE;
    }
    // ===================== EXPIRATION =====================
    public boolean estExpiree() {
        if (statut != StatutAnnonce.RESERVEE) {
            return false;   // seule une réservation peut expirer
        }

        LocalDateTime dateLimite = dateReservation.plusDays(DELAI_EXPIRATION_JOURS);
        return LocalDateTime.now().isAfter(dateLimite);
    }
    public void verifierExpiration() {
        if (estExpiree()) {
            acheteur.recevoirNotification("Votre réservation du lot n°" + id + " a expiré.");
            producteur.recevoirNotification("La réservation de votre lot n°" + id
                    + " a expiré : il est de nouveau en ligne.");

            this.acheteur = null;
            this.dateReservation = null;
            this.statut = StatutAnnonce.PUBLIEE;
        }
    }
    public void marquerCollectee() {
        if (statut != StatutAnnonce.RESERVEE) {
            throw new IllegalStateException("Seul un lot réservé peut être collecté.");
        }

        this.statut = StatutAnnonce.COLLECTEE;
    }

    // ===================== GETTERS =====================

    public int getId() {
        return id;
    }

    public Producteur getProducteur() {
        return producteur;
    }

    public Dechet getDechet() {
        return dechet;
    }

    public Acheteur getAcheteur() {
        return acheteur;
    }

    public StatutAnnonce getStatut() {
        return statut;
    }

    public LocalDateTime getDateReservation() {
        return dateReservation;
    }

    @Override
    public String toString() {
        return "Annonce n°" + id + " (" + statut + ")";}
}







