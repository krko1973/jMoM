package jmom.city;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import jmom.config.Race;
import jmom.world.WorldMap.Pos;

public final class City {
    public enum Scenario {
        BRAK("brak scenariusza", null), PRODUKTYWNOSC("produktywny", "produktywnosc"),
        ZROWNOWAZONY("zrównoważony", "zrownowazony"), BEZPIECZENSTWO("bezpieczny", "bezpieczenstwo"),
        MILITARNY("militarny", "militarny");

        public final String label;
        /** Klucz w scenariusze.ini. */
        public final String key;

        Scenario(String label, String key) {
            this.label = label;
            this.key = key;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public final String name;
    public final Race race;
    public final Pos pos;
    public final boolean neutral;
    public boolean fortress;
    /** Liczba mieszkańców. Osada ma 0. */
    public int persons;
    /** Zapełnione domki osady; 0, gdy to już miasto. */
    public int houses;
    /** O ile domków osada zmieniła się w ostatniej turze; null, gdy dopiero powstała. */
    public Integer housesChange;
    public final int startSize;
    public final Set<String> buildings = new LinkedHashSet<>();
    /** Oddziały stojące w mieście. Listę utrzymuje Game. */
    public final List<Unit> garrison = new ArrayList<>();
    /** Rolnicy ponad liczbę potrzebną do wyżywienia miasta. */
    public int extraFarmers;
    public Project project = Project.TRADE_GOODS;
    public int progress;
    public Scenario scenario = Scenario.BRAK;
    /** Budowy wybrane ręcznie. Mają pierwszeństwo przed scenariuszem. */
    public final List<Project> queue = new ArrayList<>();
    /** Premia handlowa z dróg w procentach. Drogi jeszcze nie działają, więc w grze jest 0. */
    public int roadBonus;

    public City(String name, Race race, Pos pos, boolean neutral, int persons) {
        this.name = name;
        this.race = race;
        this.pos = pos;
        this.neutral = neutral;
        this.persons = persons;
        this.startSize = persons / 1000;
    }

    public boolean outpost() {
        return houses > 0;
    }

    public int size() {
        return persons / 1000;
    }

    public boolean has(String building) {
        return buildings.contains(building);
    }

    public String sizeName() {
        int s = size();
        return outpost() ? "Outpost" : s < 5 ? "Hamlet" : s < 9 ? "Village" : s < 13 ? "Town" : s < 17 ? "City" : "Capital";
    }
}
