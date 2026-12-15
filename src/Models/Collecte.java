package Models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import Models.*;
import Models.enums.*;

public class Collecte {

    private int id;
    private Acheteur acheteur;
    private List<Annonce> annonces;
    private LocalDate date;
    private String creneau;

    public Collecte(int id, Acheteur acheteur,
                    LocalDate date, String creneau) {

        this.id = id;
        this.acheteur = acheteur;
        this.date = date;
        this.creneau = creneau;
        this.annonces = new ArrayList<>();
    }

    public void ajouterAnnonce(Annonce a) {

        if (a.getStatut() != StatutAnnonce.RESERVEE) {
            throw new IllegalStateException(
                    "L'annonce doit être réservée."
            );
        }

        if (a.getAcheteur() != acheteur) {
            throw new IllegalArgumentException(
                    "Acheteur différent."
            );
        }

        annonces.add(a);
    }

    public double getPoidsTotal() {

        double total = 0;

        for (Annonce a : annonces) {
            total += a.getDechet().getPoids();
        }

        return total;
    }

    public Transaction confirmer(Annonce a, double poidsReel) {

        if (!annonces.contains(a)) {
            throw new IllegalArgumentException(
                    "Annonce inexistante dans cette collecte."
            );
        }

        Transaction transaction = new Transaction(a, poidsReel);

        a.marquerCollectee();

        a.getProducteur().ajouterEcoPoints(
                poidsReel,
                a.getDechet().getQualiteTri()
        );

        return transaction;
    }

    public int getId() {
        return id;
    }

    public Acheteur getAcheteur() {
        return acheteur;
    }

    public List<Annonce> getAnnonces() {
        return annonces;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getCreneau() {
        return creneau;
    }
}
