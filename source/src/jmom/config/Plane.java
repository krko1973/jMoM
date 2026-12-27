package jmom.config;

public enum Plane {
    ARCANUS("Arcanus"), MYRROR("Myrror");

    public final String label;

    Plane(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
