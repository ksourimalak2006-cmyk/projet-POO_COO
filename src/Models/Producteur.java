package Models;

import Models.enums.QualiteTri;
import Models.enums.TypeProducteur;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Producteur extends Utilisateur implements Evaluable {
    private final TypeProducteur typeProducteur;
    private int ecoPoints;                          // pas de setter
    private final List<Integer> notes = new ArrayList<>();

    public Producteur(int id, String nom, String email, String motDePasse,
                      String telephone, String adresse, TypeProducteur typeProducteur) {
        super(id, nom, email, motDePasse, telephone, adresse);
        this.typeProducteur = typeProducteur;
    }

    public void ajouterEcoPoints(double poids, QualiteTri qualite) {
        if (poids <= 0) {
            throw new IllegalArgumentException("Le poids doit être positif.");
        }
        double bonus = (qualite == QualiteTri.PARFAIT) ? 1.2 : 1.0;
        ecoPoints += (int) Math.floor(poids * bonus + 1e-9);
    }
    public String getBadge() {
        if (ecoPoints >= 1500) return "Or";
        if (ecoPoints >= 500) return "Argent";
        if (ecoPoints >= 100) return "Bronze";
        return "Aucun";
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
    public String getRole() { return "Producteur"; }

    public TypeProducteur getTypeProducteur() { return typeProducteur; }
    public int getEcoPoints() { return ecoPoints; }
    public List<Integer> getNotes() { return Collections.unmodifiableList(notes); }
}
