package jmom.city;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import jmom.config.Building;
import jmom.config.GameConfig;
import jmom.config.Mineral;
import jmom.config.Plane;
import jmom.config.Race;
import jmom.config.Terrain;
import jmom.world.Tile;
import jmom.world.WorldMap;
import jmom.world.WorldMap.Pos;

/** Wzory gospodarki miasta. Źródło: artykuły Town, Food, Production, Unrest i Population Growth na Fandomie. */
public final class CityEconomy {
    /** Dane imperium, od których zależy miasto. */
    public record Realm(double taxRate, String capitalRace, int spellbooks, Plane plane, boolean religiousRetort) {}

    /** Co dałoby miasto założone w danym miejscu, zanim powstaną w nim budynki. Liczą się tylko pola znane graczowi. */
    public record Site(int maxPopulation, int productionBonus, int tradeBonus, int mineralGold, int mineralPower, List<String> minerals,
                       List<Pos> shared, List<String> neighbours, int unknown, int outpostGrowthChance) {}

    private final GameConfig config;
    private final WorldMap map;
    private final Collection<City> cities;

    public CityEconomy(GameConfig config, WorldMap map, Collection<City> cities) {
        this.config = config;
        this.map = map;
        this.cities = cities;
    }

    /** Żywność, jaką może dać teren, bez Wild Game i budynków. „owner” nie liczy się jako miasto dzielące pola. */
    public int landFood(Pos pos, City owner) {
        return landFood(map.catchment(pos), owner);
    }

    private int landFood(List<Pos> area, City owner) {
        int quarters = 0;
        for (Pos p : area) {
            int q = config.terrain.get(map.at(p).terrain).foodQuarters();
            quarters += shared(p, owner) ? q / 2 : q;
        }
        return quarters / 4;
    }

    public int terrainProduction(Pos pos, City owner) {
        return terrainProduction(map.catchment(pos), owner);
    }

    private int terrainProduction(List<Pos> area, City owner) {
        int sum = 0;
        for (Pos p : area) {
            Terrain.Yield y = config.terrain.get(map.at(p).terrain);
            sum += shared(p, owner) ? y.sharedProduction() : y.production();
        }
        return sum;
    }

    private int wildGame(List<Pos> area, City owner) {
        int sum = 0;
        for (Pos p : area) {
            Mineral m = mineral(p);
            if (m != null) sum += shared(p, owner) ? m.food() / 2 : m.food();
        }
        return sum;
    }

    /** Złoto albo moc z minerałów. Połowę ze wspólnego pola zaokrągla się w dół osobno dla każdego pola. */
    private int minerals(List<Pos> area, City owner, Race race, int percent, ToIntFunction<Mineral> value) {
        int sum = 0;
        for (Pos p : area) {
            Mineral m = mineral(p);
            if (m == null) continue;
            int full = value.applyAsInt(m) * race.mineralMultiplier() * percent / 100;
            sum += shared(p, owner) ? full / 2 : full;
        }
        return sum;
    }

    /** Odpowiednik Surveyora (F1) dla miejsca pod nowe miasto. */
    public Site site(Pos pos, Race race, Predicate<Pos> known) {
        List<Pos> all = map.catchment(pos), area = all.stream().filter(known).toList();
        int trade = race.tradeBonus();
        if (map.at(pos).terrain == Terrain.RIVER) trade += config.city.riverBonus();
        if (map.neighbours(pos).stream().anyMatch(n -> known.test(n) && map.at(n).terrain == Terrain.SHORE)) trade += config.city.shoreBonus();
        List<String> neighbours = new ArrayList<>();
        for (City c : cities) {
            if (known.test(c.pos) && area.stream().anyMatch(p -> WorldMap.inCatchment(c.pos, p))) neighbours.add(c.name);
        }
        return new Site(Math.min(config.city.maxPopulation(), landFood(area, null) + wildGame(area, null)), terrainProduction(area, null), trade,
                minerals(area, null, race, 100, Mineral::gold), minerals(area, null, race, 100, Mineral::power),
                area.stream().map(p -> map.at(p).mineral).filter(java.util.Objects::nonNull).toList(),
                sharedTiles(area, null), neighbours, all.size() - area.size(), outpostGrowthChance(area, null, race));
    }

    /** Pola, z których korzysta też inne miasto albo osada. */
    public List<Pos> sharedTiles(List<Pos> area, City owner) {
        return area.stream().filter(p -> shared(p, owner)).toList();
    }

    private boolean shared(Pos p, City owner) {
        for (City c : cities) if (c != owner && WorldMap.inCatchment(c.pos, p)) return true;
        return false;
    }

    private Mineral mineral(Pos p) {
        Tile t = map.at(p);
        return t.mineral == null ? null : config.minerals.get(t.mineral);
    }

    private int buildings(City c, ToIntFunction<Building> value) {
        int sum = 0;
        for (String b : c.buildings) sum += value.applyAsInt(config.buildings.get(b));
        return sum;
    }

    public CityReport report(City c, Realm realm) {
        int size = c.size();
        int land = landFood(c.pos, c);
        int flatFood = buildings(c, Building::food) + wildGame(map.catchment(c.pos), c);
        int growthCeiling = land + flatFood;
        int maxPopulation = Math.min(config.city.maxPopulation(), growthCeiling);

        int rebels = rebels(c, realm);
        int able = size - rebels;
        int perFarmer = Math.max(c.race.foodPerFarmer(), c.buildings.stream()
                .mapToInt(b -> config.buildings.get(b).foodPerFarmer()).max().orElse(0));
        int harvest = buildings(c, Building::harvest);
        int subsistence = 0;
        while (subsistence < able && food(subsistence, perFarmer, harvest, land, flatFood) < size) subsistence++;
        int farmers = Math.min(able, subsistence + c.extraFarmers);
        int workers = able - farmers;
        int food = food(farmers, perFarmer, harvest, land, flatFood);

        int productionBonus = terrainProduction(c.pos, c) + buildings(c, Building::productionPercent);
        int production = ((farmers + 1) / 2 + workers * c.race.productionPerWorker()) * (100 + productionBonus) / 100;

        int taxes = (int) Math.floor(realm.taxRate * able * c.race.taxMultiplier());
        int boost = c.has("Miners' Guild") ? 100 + config.city.minersMineralBonus() : 100;
        int mineralGold = minerals(map.catchment(c.pos), c, c.race, boost, Mineral::gold);
        int mineralPower = minerals(map.catchment(c.pos), c, c.race, boost, Mineral::power);
        int goldBonus = buildings(c, Building::goldPercent) + tradeBonus(c);
        int tradeGoods = c.project.kind() == Project.Kind.TRADE_GOODS ? production / config.city.tradeGoodsDivisor() : 0;

        int religion = buildings(c, b -> b.religious() ? b.power() : 0);
        int otherPower = buildings(c, b -> b.religious() ? 0 : b.power());
        int power = (int) Math.floor(size * c.race.powerPerThousand()) + mineralPower + otherPower
                + (realm.religiousRetort ? religion * 3 / 2 : religion);
        if (c.fortress) power += realm.spellbooks + (realm.plane == Plane.MYRROR ? 5 : 0);

        int foodSurplus = food - size;
        int growth = growth(c, growthCeiling, workers, foodSurplus);
        return new CityReport(land, maxPopulation, growthCeiling, rebels, subsistence, farmers, workers, food, foodSurplus,
                production, productionBonus, taxes, mineralGold, goldBonus, tradeGoods, buildings(c, Building::upkeep), power,
                buildings(c, Building::research), growth);
    }

    private static int food(int farmers, int perFarmer, int harvest, int land, int flat) {
        int raw = farmers * perFarmer + harvest;
        return (raw > land ? land + (raw - land) / 2 : raw) + flat;
    }

    private int rebels(City c, Realm realm) {
        if (c.neutral) return 0;
        int percent = config.taxes.get(realm.taxRate) + c.race.unrestByCapitalRace().get(realm.capitalRace);
        int base = c.size() * Math.max(0, percent) / 100;
        int religion = buildings(c, b -> b.religious() ? b.calm() : 0);
        int calm = c.garrison.size() / 2 + buildings(c, b -> b.religious() ? 0 : b.calm())
                + (realm.religiousRetort ? religion * 3 / 2 : religion);
        return Math.max(0, Math.min(c.size(), base - calm));
    }

    private int tradeBonus(City c) {
        int bonus = c.roadBonus + c.race.tradeBonus();
        if (map.at(c.pos).terrain == Terrain.RIVER) bonus += config.city.riverBonus();
        if (map.touchesShore(c.pos)) bonus += config.city.shoreBonus();
        return Math.min(bonus, c.size() * config.city.tradeBonusPerThousand());
    }

    /** Zmiana liczby mieszkańców na turę. */
    private int growth(City c, int ceiling, int workers, int foodSurplus) {
        if (foodSurplus < 0) return foodSurplus * config.city.starvationLoss();
        int size = c.size();
        int limit = c.neutral ? Math.min(ceiling, c.startSize + config.neutral.growthCap()) : ceiling;
        limit = Math.min(limit, config.city.maxPopulation());
        int tens = Math.floorDiv(ceiling - size + 1, 2) + c.race.growth() + buildings(c, Building::growth);
        // 1.31 pozwala rosnąć ponad maksimum. To błąd poprawiony w 1.50, więc tu wzrost się zatrzymuje.
        if (size >= limit) return Math.min(0, size == limit ? 0 : tens * 10);
        if (tens > 0 && c.project.kind() == Project.Kind.HOUSING) {
            // Przy jednym mieszkańcu premia jest stała, nawet gdy pracuje jako rolnik (Housing na Fandomie, zrzut Norport).
            int bonus = (size == 1 ? config.city.housingSingle() : workers * 100 / size)
                    + (c.has("Builders' Hall") ? config.city.housingBuildersHall() : 0)
                    + (c.has("Sawmill") ? config.city.housingSawmill() : 0);
            tens = tens * (100 + bonus) / 100;
        }
        int persons = tens * 10;
        return c.neutral ? persons * config.neutral.growthPercent() / 100 : persons;
    }

    /** Szansa wzrostu osady w procentach. Wild Game się nie liczy, jak w oryginale. */
    public int outpostGrowthChance(City c) {
        return outpostGrowthChance(map.catchment(c.pos), c, c.race);
    }

    private int outpostGrowthChance(List<Pos> area, City owner, Race race) {
        int chance = landFood(area, owner) + race.outpostGrowth();
        for (Pos p : area) {
            Mineral m = mineral(p);
            if (m != null) chance += m.outpostGrowth();
        }
        return chance * config.outpost.growthMultiplier() / 100;
    }

    /** Powód, dla którego nie można tu założyć miasta, albo null. */
    public String settleObstacle(Pos p) {
        return settleObstacle(p, any -> true);
    }

    /** Jak wyżej, ale bez nazw miast, których gracz jeszcze nie widział. */
    public String settleObstacle(Pos p, Predicate<Pos> known) {
        Tile t = map.at(p);
        if (t.terrain.water()) return "miasto musi stać na lądzie";
        if (t.terrain.node()) return "na węźle nie można założyć miasta";
        if (t.lair) return "najpierw trzeba zdobyć ruiny na tym polu";
        for (City c : cities) {
            if (c.pos.distance(p) < config.outpost.cityDistance()) {
                return "za blisko miasta" + (known.test(c.pos) ? " " + c.name : ", którego jeszcze nie widać") + " (najmniejsza odległość: " + config.outpost.cityDistance() + ")";
            }
        }
        return null;
    }
}
