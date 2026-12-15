import java.util.ArrayList;
import java.util.List;

public class Producteur extends Utilisateur implements Evaluable {

    private TypeProducteur typeProducteur;
    private int ecoPoints;
    private List<Integer> notes;

    public Producteur(int id, String nom, String email,
                      String motDePasse, String telephone,
                      String adresse, TypeProducteur typeProducteur) {

        super(id, nom, email, motDePasse, telephone, adresse);

        this.typeProducteur = typeProducteur;
        this.ecoPoints = 0;
        this.notes = new ArrayList<>();
    }

    public void ajouterEcoPoints(double poids, QualiteTri qualite) {

        double points = poids;

        if (qualite == QualiteTri.PARFAIT) {
            points = points * 1.2;
        }

        ecoPoints += (int) Math.round(points);
    }

    public String getBadge() {

        if (ecoPoints >= 1500) {
            return "Or";
        } else if (ecoPoints >= 500) {
            return "Argent";
        } else if (ecoPoints >= 100) {
            return "Bronze";
        } else {
            return "Aucun badge";
        }
    }

    @Override
    public void ajouterNote(int note) {

        if (note < 1 || note > 5) {
            throw new IllegalArgumentException(
                    "La note doit être entre 1 et 5."
            );
        }

        notes.add(note);
    }

    @Override
    public double getNoteMoyenne() {

        if (notes.isEmpty()) {
            return 0;
        }

        int somme = 0;

        for (int note : notes) {
            somme += note;
        }

        return (double) somme / notes.size();
    }

    @Override
    public String getRole() {
        return "Producteur";
    }

    public TypeProducteur getTypeProducteur() {
        return typeProducteur;
    }

    public int getEcoPoints() {
        return ecoPoints;
    }

    public List<Integer> getNotes() {
        return notes;
    }
}