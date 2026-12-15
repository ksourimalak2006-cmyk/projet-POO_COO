package Models.Dechets;

import Models.enums.TypeOrganique;
import Models.exceptions.PoidsInvalideException;
import java.time.LocalDate;
import Models.enums.QualiteTri;

public class DechetOrganique extends Dechet {

    private TypeOrganique typeOrganique;

    public DechetOrganique(int id, double poids, QualiteTri qualiteTri,
                           LocalDate dateDisponibilite, TypeOrganique typeOrganique)
            throws PoidsInvalideException {

        super(id, poids, qualiteTri, dateDisponibilite);
        this.typeOrganique = typeOrganique;
    }

    public TypeOrganique getTypeOrganique() {
        return typeOrganique;
    }

    public void setTypeOrganique(TypeOrganique typeOrganique) {
        this.typeOrganique = typeOrganique;
    }

    @Override
    public double getPrixKg() {
        return typeOrganique.getPrixKg();
    }

    @Override
    public double getFacteurCO2() {
        return typeOrganique.getFacteurCO2();
    }

    @Override
    public String getConsignesTri() {
        return typeOrganique.getConsignesTri();
    }

    @Override
    public String getUnite() {
        return typeOrganique == TypeOrganique.HUILE ? "litre" : "kg";
    }
}
