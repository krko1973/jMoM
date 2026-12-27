package jmom.config;

public enum Terrain {
    OCEAN("Ocean"), SHORE("Shore"), GRASSLAND("Grassland"), FOREST("Forest"), HILL("Hill"), MOUNTAIN("Mountain"),
    DESERT("Desert"), SWAMP("Swamp"), TUNDRA("Tundra"), RIVER("River"), VOLCANO("Volcano"),
    SORCERY_NODE("Sorcery Node"), NATURE_NODE("Nature Node"), CHAOS_NODE("Chaos Node");

    public final String label;

    Terrain(String label) {
        this.label = label;
    }

    public boolean water() {
        return this == OCEAN || this == SHORE;
    }

    public boolean node() {
        return this == SORCERY_NODE || this == NATURE_NODE || this == CHAOS_NODE;
    }

    public static Terrain byLabel(String label) {
        for (Terrain t : values()) if (t.label.equals(label)) return t;
        return null;
    }

    /** Żywność w ćwiartkach, bo pole wspólne dla dwóch miast daje połowę, a najmniejsza wartość to 1/2. */
    public record Yield(int foodQuarters, int production, int sharedProduction) {}
}
