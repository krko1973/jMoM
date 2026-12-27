package jmom.config;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Rodzaj jednostki. races jest puste dla stworów, realm puste (null) dla zwykłych jednostek.
 * Wartości dotyczą jednej figury na poziomie Recruit. hit to dodatek do szansy trafienia.
 */
public record UnitType(String name, Set<String> races, String realm, List<String> requires, int cost, int upkeep, boolean fromRegular,
                       int figures, int moves, Set<Movement> movement, int melee, Shot shot, String shotRealm, int ranged, int ammo,
                       int defense, int resist, int hits, int hit, Map<Ability, Integer> abilities) {
    /** Najniższy poziom jednostek, które nigdy nie są rekrutami. */
    public static final String REGULAR = "Regular";

    public enum Movement {
        GROUND("ziemia"), WATER("woda"), AIR("powietrze");

        public final String label;

        Movement(String label) {
            this.label = label;
        }
    }

    public enum Shot {
        BOW("łuk"), SLING("proca"), BOULDER("głaz"), MAGIC("magia");

        public final String label;

        Shot(String label) {
            this.label = label;
        }
    }

    public boolean fantastic() {
        return realm != null;
    }

    public boolean flies() {
        return movement.contains(Movement.AIR);
    }

    public boolean has(Ability a) {
        return abilities.containsKey(a);
    }

    /** Siła cechy; 0, gdy jednostka jej nie ma, 1 dla cech bez liczby. */
    public int value(Ability a) {
        return abilities.getOrDefault(a, 0);
    }
}
