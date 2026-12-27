package jmom.config;

/** Pięć magii, do których są księgi. Kolejność jak na ekranie oryginału. */
public enum Magic {
    LIFE("Life"), DEATH("Death"), CHAOS("Chaos"), NATURE("Nature"), SORCERY("Sorcery");

    public final String label;

    Magic(String label) {
        this.label = label;
    }
}
