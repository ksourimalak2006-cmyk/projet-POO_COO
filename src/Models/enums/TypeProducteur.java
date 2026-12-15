package Models.enums;

public enum TypeProducteur {
    RESTAURANT("Restaurant"),
    CAFE("Café"),
    AGRICULTEUR("Agriculteur"),
    HOTEL("Hôtel");

    private final String libelle;

    TypeProducteur(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }

    @Override
    public String toString() { return libelle; }
}
