package Models;
import java.time.LocalDate;

public class Transaction {
    public static final double TAUX_COMMISSION = 0.10;

    // Compteur partagé par toutes les transactions, pour donner un numéro unique à chacune.
    private static int compteur = 1;

    private int id;
    private Annonce annonce;
    private double poidsReel;
    private double montant;
    private double commission;
    private LocalDate date;
    public Transaction(Annonce a, double poidsReel) {
        if (poidsReel <= 0) {
            throw new IllegalArgumentException("Le poids réel doit être positif.");
        }

        this.id = compteur;
        compteur++;

        this.annonce = a;
        this.poidsReel = poidsReel;
        this.date = LocalDate.now();

        // 1) Montant = poids réel x prix au kilo x coefficient de qualité du tri
        Dechet d = a.getDechet();
        double prixKg = d.getPrixKg();
        double coefficient = d.getQualiteTri().getCoefficient();
        this.montant = arrondir(poidsReel * prixKg * coefficient);

        // 2) Commission = 10 % du montant
        this.commission = arrondir(montant * TAUX_COMMISSION);
    }

    /**
     * Ce que le producteur touche vraiment : le montant moins la commission.
     */
    public double getMontantProducteur() {
        return arrondir(montant - commission);
    }
    private double arrondir(double valeur) {
        return Math.round(valeur * 1000) / 1000.0;
    }

    // ===================== GETTERS =====================

    public int getId() {
        return id;
    }

    public Annonce getAnnonce() {
        return annonce;
    }

    public double getPoidsReel() {
        return poidsReel;
    }

    public double getMontant() {
        return montant;
    }

    public double getCommission() {
        return commission;
    }

    public LocalDate getDate() {
        return date;
    }

    @Override
    public String toString() {
        return "Transaction n°" + id + " : " + poidsReel + " kg, montant " + montant
                + " DT, commission " + commission + " DT, producteur " + getMontantProducteur() + " DT";
    }

}
