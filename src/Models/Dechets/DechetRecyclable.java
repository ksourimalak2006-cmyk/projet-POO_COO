package Models.Dechets;

import Models.enums.TypeRecyclable;
import Models.exceptions.PoidsInvalideException;
import java.time.LocalDate;
import Models.enums.QualiteTri;

public class DechetRecyclable extends Dechet {

    private TypeRecyclable typeRecyclable;

    public DechetRecyclable(int id, double poids, QualiteTri qualiteTri,
                            LocalDate dateDisponibilite, TypeRecyclable typeRecyclable)
            throws PoidsInvalideException {

        super(id, poids, qualiteTri, dateDisponibilite);
        this.typeRecyclable = typeRecyclable;
    }

    public TypeRecyclable getTypeRecyclable() {
        return typeRecyclable;
    }

    public void setTypeRecyclable(TypeRecyclable typeRecyclable) {
        this.typeRecyclable = typeRecyclable;
    }

    @Override
    public double getPrixKg() {
        return typeRecyclable.getPrixKg();
    }

    @Override
    public double getFacteurCO2() {
        return typeRecyclable.getFacteurCO2();
    }

    @Override
    public String getConsignesTri() {
        return typeRecyclable.getConsignesTri();
    }
}
