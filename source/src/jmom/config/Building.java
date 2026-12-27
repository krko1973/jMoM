package jmom.config;

import java.util.List;
import java.util.Set;

public record Building(String name, int cost, int upkeep, int salePrice, List<String> requires, Set<String> excludedRaces,
                       Set<Terrain> terrain, boolean needsShore, int productionPercent, int goldPercent, int food,
                       int harvest, int growth, int power, int calm, int research, int foodPerFarmer) {

    /** Budynki religijne: linia od Shrine do Cathedral. Tylko one dostają premię Divine i Infernal Power. */
    public boolean religious() {
        return power > 0 && calm > 0;
    }
}
