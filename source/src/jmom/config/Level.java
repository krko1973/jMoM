package jmom.config;

/** Poziom doświadczenia zwykłej jednostki i jego premie względem rekruta. */
public record Level(String name, int points, int attack, int hit, int defense, int resist, int hits) {
    /** Stwory nie mają poziomów. */
    public static final Level NONE = new Level("bez poziomu", 0, 0, 0, 0, 0, 0);
}
