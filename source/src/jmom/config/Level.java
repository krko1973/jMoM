package jmom.config;

/** Poziom doświadczenia zwykłej jednostki i jego premie względem rekruta. */
public record Level(String name, int points, int attack, int hit, int defense, int resist, int hits) {
    /** Poziom bohatera, od którego odrzucenie niczego go już nie uczy. */
    public static final String CHAMPION = "Champion";
    /** Stwory nie mają poziomów. */
    public static final Level NONE = new Level("bez poziomu", 0, 0, 0, 0, 0, 0);
}
