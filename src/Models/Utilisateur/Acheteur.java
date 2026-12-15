import java.util.ArrayList;
import java.util.List;

public class Acheteur extends Utilisateur implements Evaluable {

    private TypeAcheteur typeAcheteur;
    private double capaciteMensuelle;
    private double quantiteRecue;
    private List<Integer> notes;

    public Acheteur(int id, String nom, String email,
                    String motDePasse, String telephone,
                    String adresse, TypeAcheteur typeAcheteur,
                    double capaciteMensuelle) {

        super(id, nom, email, motDePasse, telephone, adresse);

        this.typeAcheteur = typeAcheteur;
        this.capaciteMensuelle = capaciteMensuelle;
        this.quantiteRecue = 0;
        this.notes = new ArrayList<>();
    }

    public boolean accepte(Dechet d) {

        switch (typeAcheteur) {

            case RECYCLAGE:
                return d instanceof DechetRecyclable;

            case COMPOSTAGE:
                return d instanceof DechetOrganique
                        && !(d instanceof DechetOrganique
                        && ((DechetOrganique) d).getTypeOrganique()
                        == TypeOrganique.HUILE);

            case METHANISATION:
                return d instanceof DechetOrganique
                        && ((DechetOrganique) d).getTypeOrganique()
                        != TypeOrganique.HUILE;

            default:
                return false;
        }
    }

    public double capaciteRestante() {
        return capaciteMensuelle - quantiteRecue;
    }

    public void reserver(Annonce a) {

        if (!accepte(a.getDechet())) {
            throw new IllegalArgumentException(
                    "Type de déchet non accepté."
            );
        }

        if (a.getDechet().getPoids() > capaciteRestante()) {
            throw new IllegalArgumentException(
                    "Capacité mensuelle dépassée."
            );
        }

        a.reserver(this);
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
        return "Acheteur";
    }

    public TypeAcheteur getTypeAcheteur() {
        return typeAcheteur;
    }

    public double getCapaciteMensuelle() {
        return capaciteMensuelle;
    }

    public double getQuantiteRecue() {
        return quantiteRecue;
    }

    public void ajouterQuantiteRecue(double poids) {
        quantiteRecue += poids;
    }

    public List<Integer> getNotes() {
        return notes;
    }
}
