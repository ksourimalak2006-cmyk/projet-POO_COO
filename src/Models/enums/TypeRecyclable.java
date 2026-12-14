package Models.enums;

public enum TypeRecyclable {
    CARTON(0.0, 0.0, "Carton sec et aplati"),
    PLASTIQUE(0.0, 0.0, "Nettoyer et séparer les plastiques"),
    VERRE(0.0, 0.0, "Retirer les bouchons"),
    METAL(0.0, 0.0, "Nettoyer et trier les métaux");

    private final double prixKg;
    private final double facteurCO2;
    private final String consignesTri;

    TypeRecyclable(double prixKg, double facteurCO2, String consignesTri) {
        this.prixKg = prixKg;
        this.facteurCO2 = facteurCO2;
        this.consignesTri = consignesTri;
    }

    public double getPrixKg() {
        return prixKg;
    }

    public double getFacteurCO2() {
        return facteurCO2;
    }

    public String getConsignesTri() {
        return consignesTri;
    }
}