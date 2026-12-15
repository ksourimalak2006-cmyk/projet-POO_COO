
package Models.Dechets;

import Models.exceptions.PoidsInvalideException;
import java.time.LocalDate;
import Models.enums.QualiteTri;

public abstract class Dechet implements Valorisable {

    private int id;
    private double poids;
    private QualiteTri qualiteTri;
    private LocalDate dateDisponibilite;

    // Constructeur
    public Dechet(int id, double poids, QualiteTri qualiteTri,
                  LocalDate dateDisponibilite) throws PoidsInvalideException {

        this.id = id;
        setPoids(poids);
        this.qualiteTri = qualiteTri;
        this.dateDisponibilite = dateDisponibilite;
    }

    // Getters
    public int getId() {
        return id;
    }

    public double getPoids() {
        return poids;
    }

    public QualiteTri getQualiteTri() {
        return qualiteTri;
    }

    public LocalDate getDateDisponibilite() {
        return dateDisponibilite;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setPoids(double poids) throws PoidsInvalideException {
        if (poids < 5) {
            throw new PoidsInvalideException(
                    "Le poids doit être supérieur ou égal à 5 kg."
            );
        }
        this.poids = poids;
    }

    public void setQualiteTri(QualiteTri qualiteTri) {
        this.qualiteTri = qualiteTri;
    }

    public void setDateDisponibilite(LocalDate dateDisponibilite) {
        this.dateDisponibilite = dateDisponibilite;
    }
    @Override
    public int calculerEcoPoints() {
        return (int) (calculerCO2Evite() * 10);
    }

    // Calcul du prix
    @Override
    public double calculerPrix() {
        return poids * getPrixKg() * qualiteTri.getCoefficient();
    }

    // Calcul du CO2 évité
    @Override
    public double calculerCO2Evite() {
        return poids * getFacteurCO2();
    }

    // Méthodes abstraites
    public abstract double getPrixKg();

    public abstract double getFacteurCO2();

    public abstract String getConsignesTri();

    // Unité par défaut
    public String getUnite() {
        return "kg";
    }
}
