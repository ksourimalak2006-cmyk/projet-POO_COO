package Models.enums;

public enum TypeOrganique {
    ALIMENTAIRE(0.0, 0.0, "Sans emballage ni os"),
    VERT(0.0, 0.0, "Séparer les déchets verts"),
    HUILE(0.0, 0.0, "Laisser refroidir et conserver dans un bidon fermé");

    private final double prixKg;
    private final double facteurCO2;
    private final String consignesTri;

    TypeOrganique(double prixKg, double facteurCO2, String consignesTri) {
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
