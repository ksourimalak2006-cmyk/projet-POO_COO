package Models.enums;

public enum TypeAcheteur {
    RECYCLAGE("Entreprise de recyclage"),
    COMPOSTAGE("Centre de compostage"),
    METHANISATION("Unité de méthanisation");

    private final String libelle;

    TypeAcheteur(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }

    @Override
    public String toString() { return libelle; }
}
