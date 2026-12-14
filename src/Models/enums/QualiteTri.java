package Models.enums;

public enum QualiteTri {

    PARFAIT(1.2),
    CORRECT(1.0),
    MELANGE(0.6);

    private final double coefficient;

    QualiteTri(double coefficient) {
        this.coefficient = coefficient;
    }

    public double getCoefficient() {
        return coefficient;
    }
}