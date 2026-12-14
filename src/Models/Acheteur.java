package Models;

import Models.enums.TypeOrganique;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Acheteur extends Utilisateur implements Evaluable {
    private TypeAcheteur typeAcheteur;
    private double capaciteMensuelle;   // kg max par mois
    private double quantiteRecue;       // kg déjà reçus ce mois-ci
    private final List<Integer> notes = new ArrayList<>();

    public Acheteur(int id, String nom, String email, String motDePasse,
                    String telephone, String adresse,
                    TypeAcheteur typeAcheteur, double capaciteMensuelle) {
        super(id, nom, email, motDePasse, telephone, adresse);
        this.typeAcheteur = typeAcheteur;
        setCapaciteMensuelle(capaciteMensuelle);
    }

    /**
     * RG06 : recyclage -> recyclables ; compostage -> organiques sauf huile ;
     * méthanisation -> tous les organiques.
     */
    public boolean accepte(Dechet d) {
        if (d == null) return false;
        switch (typeAcheteur) {
            case RECYCLAGE:
                return d instanceof DechetRecyclable;
            case COMPOSTAGE:
                return d instanceof DechetOrganique
                        && ((DechetOrganique) d).getTypeOrganique() != TypeOrganique.HUILE;
            case METHANISATION:
                return d instanceof DechetOrganique;
            default:
                return false;
        }
    }

    public double capaciteRestante() {
        return capaciteMensuelle - quantiteRecue;
    }

    /** RG06 + RG07 : vérifie le type et la capacité, puis réserve l'annonce. */
    public void reserver(Annonce a) throws CapaciteDepasseeException {
        Dechet d = a.getDechet();
        if (!accepte(d)) {
            throw new IllegalArgumentException("Ce type de déchet n'est pas traité par votre établissement.");
        }
        if (d.getPoids() > capaciteRestante()) {
            throw new CapaciteDepasseeException("Capacité mensuelle dépassée : il reste "
                    + capaciteRestante() + " kg.");
        }
        a.reserver(this);               // statut RESERVEE (+ notification au producteur côté Annonce)
        quantiteRecue += d.getPoids();
    }

    /** À appeler si une réservation expire (RG09) ou est annulée. */
    public void libererCapacite(double poids) {
        quantiteRecue = Math.max(0, quantiteRecue - poids);
    }

    /** À appeler au début de chaque mois. */
    public void reinitialiserMois() {
        quantiteRecue = 0;
    }

    @Override
    public void ajouterNote(int note) {
        if (note < 1 || note > 5) {
            throw new IllegalArgumentException("La note doit être comprise entre 1 et 5.");
        }
        notes.add(note);
    }

    @Override
    public double getNoteMoyenne() {
        if (notes.isEmpty()) return 0;
        int somme = 0;
        for (int n : notes) somme += n;
        return (double) somme / notes.size();
    }

    @Override
    public String getRole() { return "Acheteur"; }

    public TypeAcheteur getTypeAcheteur() { return typeAcheteur; }
    public double getCapaciteMensuelle() { return capaciteMensuelle; }
    public double getQuantiteRecue() { return quantiteRecue; }
    public List<Integer> getNotes() { return Collections.unmodifiableList(notes); }

    /** F12 : déclarer les types acceptés et la capacité. */
    public void setTypeAcheteur(TypeAcheteur typeAcheteur) { this.typeAcheteur = typeAcheteur; }

    public void setCapaciteMensuelle(double capaciteMensuelle) {
        if (capaciteMensuelle <= 0) {
            throw new IllegalArgumentException("La capacité mensuelle doit être positive.");
        }
        this.capaciteMensuelle = capaciteMensuelle;
    }
}
