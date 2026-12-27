package jmom.city;

import java.util.ArrayList;
import java.util.List;
import jmom.config.Building;
import jmom.config.GameConfig;
import jmom.world.WorldMap;

/** Wybiera następną budowę według scenariusza i mówi, dlaczego czegoś nie można zbudować. */
public final class BuildPlanner {
    private final GameConfig config;
    private final WorldMap map;

    public BuildPlanner(GameConfig config, WorldMap map) {
        this.config = config;
        this.map = map;
    }

    /** Trwała przeszkoda: rasa albo teren. null, gdy jej nie ma. Nie sprawdza brakujących wymagań. */
    private String obstacle(City c, Building b) {
        if (b.excludedRaces().contains(c.race.name())) return c.race.name() + " nie budują " + b.name();
        if (b.needsShore() && !map.touchesShore(c.pos)) return "miasto nie leży przy brzegu";
        if (!b.terrain().isEmpty() && map.catchment(c.pos).stream().noneMatch(p -> b.terrain().contains(map.at(p).terrain))) {
            return "w obszarze miasta brakuje odpowiedniego terenu";
        }
        return null;
    }

    /** Powód, dla którego budynku nie można teraz zacząć, albo null. */
    public String cannotStart(City c, String name) {
        Building b = config.buildings.get(name);
        if (c.has(name)) return "już stoi";
        String o = obstacle(c, b);
        if (o != null) return o;
        List<String> missing = b.requires().stream().filter(r -> !c.has(r)).toList();
        return missing.isEmpty() ? null : "wymaga: " + String.join(", ", missing);
    }

    public List<String> available(City c) {
        return config.buildings.keySet().stream().filter(b -> cannotStart(c, b) == null).toList();
    }

    /** Cały łańcuch potrzebny do postawienia budynku, od najwcześniejszego; null, gdy coś jest nieosiągalne. */
    public List<String> chain(City c, String name) {
        List<String> out = new ArrayList<>();
        return collect(c, name, out) ? out : null;
    }

    private boolean collect(City c, String name, List<String> out) {
        if (c.has(name) || out.contains(name)) return true;
        Building b = config.buildings.get(name);
        if (obstacle(c, b) != null) return false;
        for (String r : b.requires()) if (!collect(c, r, out)) return false;
        out.add(name);
        return true;
    }

    /** Następny budynek ze scenariusza albo null, gdy nic już nie zostało. */
    public String next(City c) {
        if (c.scenario == City.Scenario.BRAK) return null;
        for (String goal : config.scenario(c.race.name(), c.scenario.key)) {
            if (c.has(goal)) continue;
            List<String> chain = chain(c, goal);
            if (chain != null) return chain.get(0);
        }
        return null;
    }
}
