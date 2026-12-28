package jmom.config;

import java.util.List;
import java.util.Map;

/** Bohater z pliku bohaterowie.ini. Wartości dotyczą poziomu Hero, bez premii z umiejętności. */
public record HeroType(String name, int fame, boolean forHire, int upkeep, int moves, int melee, UnitType.Shot shot, int ranged, int defense, int resist,
                       int hits, Weapon weapon, double mana, Map<Ability, Integer> abilities, Map<HeroSkill, Integer> skills, int picks,
                       HeroSkill.Pool pool, Magic book, int sight, List<String> spells, String story, String goal) {
    /** Co bohater może trzymać w ręku. */
    public enum Weapon {
        MELEE("biała"), BOW("łuk"), STAFF("różdżka"), ANY("biała lub różdżka");

        public final String label;

        Weapon(String label) {
            this.label = label;
        }
    }

    public HeroType {
        abilities = Map.copyOf(abilities);
        skills = Map.copyOf(skills);
        spells = List.copyOf(spells);
    }

    /** Imię bez przydomka, np. Brax. */
    public String shortName() {
        return name.substring(0, name.indexOf(" the "));
    }

    public String title() {
        return name.substring(name.indexOf(" the ") + 1);
    }
}
