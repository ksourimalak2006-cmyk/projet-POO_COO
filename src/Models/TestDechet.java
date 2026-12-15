package Models;

import Models.Dechets.DechetRecyclable;
import Models.enums.QualiteTri;
import Models.enums.TypeRecyclable;
import Models.exceptions.PoidsInvalideException;
import java.time.LocalDate;

public class TestDechet {

    public static void main(String[] args) throws PoidsInvalideException {

        DechetRecyclable dechet = new DechetRecyclable(
                1,
                10,
                QualiteTri.PARFAIT,
                LocalDate.now(),
                TypeRecyclable.CARTON
        );

        System.out.println("Prix : " + dechet.calculerPrix() + " DT");
        System.out.println("CO2 évité : " + dechet.calculerCO2Evite());
        System.out.println("EcoPoints : " + dechet.calculerEcoPoints());


// Test du poids invalide
        try {
            DechetRecyclable dechetInvalide = new DechetRecyclable(
                    2,
                    3,
                    QualiteTri.PARFAIT,
                    LocalDate.now(),
                    TypeRecyclable.CARTON
            );

        } catch (PoidsInvalideException e) {
            System.out.println("Test réussi : " + e.getMessage());
        }
    }
}
