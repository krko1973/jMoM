package jmom.config;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Wszystkie wartości z plików w katalogu „konfiguracja”, sprawdzone przy wczytaniu. */
public final class GameConfig {
    // Konfiguracja wewnętrzna: na tych liczbach opiera się logika, więc nie ma ich w plikach.
    /** Granica z oryginału; więcej nie da się też znaleźć w skarbach. */
    public static final int MAX_RETORTS = 6;
    public static final int CITY_RADIUS = 2;
    public static final int MAX_STACK = 9;

    public record Start(int gold, int population, List<String> buildings, int picks, double taxRate) {}

    public record CityRules(int maxPopulation, int minPersons, int starvationLoss, int foodPerGold, int tradeGoodsDivisor,
                            int tradeBonusPerThousand, int shoreBonus, int riverBonus, int minersMineralBonus,
                            int housingBuildersHall, int housingSawmill, int housingSingle, boolean carryOver, boolean growthCarryOver) {}

    public record BuyRules(int fromZero, int upToThird, int above) {}

    public record OutpostRules(int startHouses, int cityHouses, int shrinkChance, int maxGrowth, int maxShrink,
                               int growthMultiplier, int cityDistance) {}

    public record NeutralRules(int growthPercent, int minSize, int maxSize, int growthCap, List<IniFile.Weighted> buildings) {}

    public record PowerSplit(int mana, int research, int skill) {}

    public record ArmyRules(int experiencePerTurn, int battleTurnLimit, int detourLimit) {}

    /** Zgłoszenia bohaterów. difficulty: trudność → mnożnik szansy w procentach. */
    public record HeroRules(int limit, int baseChance, int famePerPercent, int maxChance, Map<String, Integer> difficulty, int baseFee, int feePerFame,
                            int feePerLevel, int nobleGold, int famousFame) {}

    public record SightRules(int unit, int city, int oracle) {}

    public record WorldRules(int width, int height, int margin, Map<String, Integer> landPercent, int upliftPercent, int deserts, int swamps, int regionSteps,
                             int rivers, int riverMin, int riverMax, Map<Plane, Integer> nodes, int lairs, int neutralCities,
                             int mainRacePercent, Map<Plane, Map<Terrain, Integer>> nodeKinds, Map<Plane, Double> mineralChance,
                             Map<Plane, Map<Terrain, List<IniFile.Weighted>>> minerals) {}

    public final Start start;
    public final CityRules city;
    public final BuyRules buy;
    public final OutpostRules outpost;
    public final NeutralRules neutral;
    public final PowerSplit powerSplit;
    public final ArmyRules army;
    public final SightRules sight;
    /** Czy okno początku tury od razu pokazuje rzuty kostką. */
    public final boolean showRolls;
    /** Rasa → nazwy miast z oryginalnej gry. */
    public final Map<String, List<String>> cityNames = new LinkedHashMap<>();
    public final WorldRules world;
    /** Stawka podatku → procent niepokojów. */
    public final TreeMap<Double, Integer> taxes = new TreeMap<>();
    public final Map<Terrain, Terrain.Yield> terrain = new EnumMap<>(Terrain.class);
    public final Map<String, Mineral> minerals = new LinkedHashMap<>();
    public final Map<String, Race> races = new LinkedHashMap<>();
    public final Map<String, Retort> retorts = new LinkedHashMap<>();
    /** Gotowi czarodzieje. */
    public final Map<String, Wizard> wizards = new LinkedHashMap<>();
    public final Map<String, Building> buildings = new LinkedHashMap<>();
    /** Rasa albo „domyslny” → profil → lista celów. */
    public final Map<String, Map<String, List<String>>> scenarios = new LinkedHashMap<>();
    public final List<String> phaseNames;
    /** Zwykłe jednostki, a po nich stwory. */
    public final Map<String, UnitType> units = new LinkedHashMap<>();
    /** Poziomy doświadczenia od najniższego. */
    public final List<Level> levels = new ArrayList<>();
    /** Poziomy bohaterów od najniższego, Hero. */
    public final List<Level> heroLevels = new ArrayList<>();
    public final Map<String, HeroType> heroes = new LinkedHashMap<>();
    public final HeroRules hero;
    public final CombatRules combat;

    public static GameConfig load(Path dir) {
        return new GameConfig(dir);
    }

    private GameConfig(Path dir) {
        IniFile f = IniFile.read(dir.resolve("mineraly.ini"));
        for (var s : f.sections()) {
            minerals.put(s.name(), new Mineral(s.name(), s.integer("zloto", 0, 100, 0), s.integer("moc", 0, 100, 0),
                    s.integer("zywnosc", 0, 100, 0), s.integer("osada", 0, 100, 0)));
        }
        f.rejectUnknownKeys();

        f = IniFile.read(dir.resolve("teren.ini"));
        for (Terrain t : Terrain.values()) {
            var s = f.section(t.label);
            double food = s.number("zywnosc", 0, 20);
            if (food * 2 != Math.rint(food * 2)) throw s.error("zywnosc", "dozwolone są tylko wielokrotności 0.5");
            terrain.put(t, new Terrain.Yield((int) (food * 4), s.integer("produkcja", 0, 100, 0),
                    s.integer("produkcja_wspolna", 0, 100, 0)));
        }
        for (var s : f.sections()) {
            if (Terrain.byLabel(s.name()) == null) throw new ConfigException("teren.ini: nieznany teren [" + s.name() + "]");
        }
        f.rejectUnknownKeys();

        f = IniFile.read(dir.resolve("rasy.ini"));
        for (var s : f.sections()) {
            Map<String, Integer> unrest = new LinkedHashMap<>();
            for (var w : s.weighted("niepokoje", -100, 100)) {
                if (!f.has(w.name())) throw s.error("niepokoje", "nieznana rasa „" + w.name() + "”");
                unrest.put(w.name(), w.value());
            }
            for (var other : f.sections()) {
                if (!unrest.containsKey(other.name())) throw s.error("niepokoje", "brakuje rasy „" + other.name() + "”");
            }
            String plane = s.text("swiat");
            races.put(s.name(), new Race(s.name(), planeByLabel(s, plane), s.integer("rolnik", 1, 20),
                    s.integer("robotnik", 1, 20), s.integer("wzrost", -20, 20), s.integer("osada", 0, 100),
                    s.integer("koszt_osadnikow", 1, 100000), s.integer("utrzymanie_osadnikow", 0, 1000),
                    s.number("moc", 0, 10, 0), s.integer("mnoznik_mineralow", 1, 10, 1),
                    s.integer("mnoznik_podatku", 1, 10, 1), s.integer("premia_handlowa", 0, 500, 0),
                    s.weighted("jednostki_startowe", 0, 100), unrest));
        }
        f.rejectUnknownKeys();

        f = IniFile.read(dir.resolve("nazwy-miast.ini"));
        for (String race : races.keySet()) {
            var s = f.section(race);
            s.text("nazwy");
            cityNames.put(race, s.list("nazwy"));
        }
        f.rejectUnknownKeys();

        f = IniFile.read(dir.resolve("budynki.ini"));
        for (var s : f.sections()) {
            Set<Terrain> ground = new HashSet<>();
            for (String t : s.list("teren")) {
                Terrain found = Terrain.byLabel(t);
                if (found == null) throw s.error("teren", "nieznany teren „" + t + "”");
                ground.add(found);
            }
            for (String r : s.list("wymaga")) if (!f.has(r)) throw s.error("wymaga", "nieznany budynek „" + r + "”");
            for (String r : s.list("bez_ras")) if (!races.containsKey(r)) throw s.error("bez_ras", "nieznana rasa „" + r + "”");
            buildings.put(s.name(), new Building(s.name(), s.integer("koszt", 1, 100000), s.integer("utrzymanie", 0, 1000),
                    s.integer("sprzedaz", 0, 100000), s.list("wymaga"), Set.copyOf(s.list("bez_ras")), Set.copyOf(ground),
                    s.has("brzeg") && s.yesNo("brzeg"), s.integer("produkcja", 0, 1000, 0), s.integer("zloto", 0, 1000, 0),
                    s.integer("zywnosc", 0, 100, 0), s.integer("zbiory", 0, 100, 0), s.integer("wzrost", -100, 100, 0),
                    s.integer("moc", -100, 100, 0), s.integer("spokoj", 0, 25, 0), s.integer("badania", 0, 100, 0),
                    s.integer("rolnik", 0, 20, 0)));
        }
        f.rejectUnknownKeys();
        rejectRequirementCycles();

        f = IniFile.read(dir.resolve("scenariusze.ini"));
        f.section("domyslny");
        for (var s : f.sections()) {
            if (!s.name().equals("domyslny") && !races.containsKey(s.name())) {
                throw new ConfigException("scenariusze.ini: nieznana rasa [" + s.name() + "]");
            }
            Map<String, List<String>> profiles = new LinkedHashMap<>();
            for (String profile : List.of("produktywnosc", "zrownowazony", "bezpieczenstwo", "militarny")) {
                // Rasa może podać tylko część list. Pozostałe bierze z sekcji [domyslny].
                if (!s.name().equals("domyslny") && !s.has(profile)) continue;
                s.text(profile);
                profiles.put(profile, knownBuildings(s, profile, s.list(profile)));
            }
            scenarios.put(s.name(), profiles);
        }
        f.rejectUnknownKeys();

        f = IniFile.read(dir.resolve("zdolnosci.ini"));
        for (var s : f.sections()) {
            retorts.put(s.name(), new Retort(s.name(), s.integer("koszt", 0, 50), s.text("opis"), books(s), s.integer("w_jednej_magii", 0, 50, 0),
                    s.integer("roznych_magii", 0, Magic.values().length, 0), s.integer("ksiag_w_kazdej", 0, 50, 0)));
        }
        // Świat wybiera się zdolnością Myrran, więc bez niej nie da się zagrać na Myrrorze.
        f.section(Retort.MYRRAN);
        f.rejectUnknownKeys();

        f = IniFile.read(dir.resolve("czarodzieje.ini"));
        for (var s : f.sections()) {
            for (String r : s.list("zdolnosci")) if (!retorts.containsKey(r)) throw s.error("zdolnosci", "nieznana zdolność „" + r + "”");
            wizards.put(s.name(), new Wizard(s.name(), books(s), s.list("zdolnosci")));
        }
        f.rejectUnknownKeys();

        f = IniFile.read(dir.resolve("tura.ini"));
        phaseNames = f.section("tura").list("kolejnosc");
        f.rejectUnknownKeys();

        f = IniFile.read(dir.resolve("swiat.ini"));
        world = readWorld(f);
        f.rejectUnknownKeys();

        f = IniFile.read(dir.resolve("zasady.ini"));
        var tax = f.section("podatki");
        for (String key : tax.keys()) {
            double rate;
            try {
                rate = Double.parseDouble(key);
            } catch (NumberFormatException e) {
                throw tax.error(key, "stawka podatku musi być liczbą");
            }
            if (!(rate >= 0 && rate <= 100) || rate * 2 != Math.rint(rate * 2)) {
                throw tax.error(key, "stawka podatku musi być wielokrotnością 0.5 od 0 do 100");
            }
            taxes.put(rate, tax.integer(key, 0, 100));
        }
        var s = f.section("start");
        start = new Start(s.integer("zloto", 0, 30000), s.integer("ludnosc", 1000, 25000),
                knownBuildings(s, "budynki", s.list("budynki")), s.integer("punkty_czarodzieja", 1, 50),
                s.number("stawka_podatku", 0, 100));
        if (!taxes.containsKey(start.taxRate)) throw s.error("stawka_podatku", "tej stawki nie ma w sekcji [podatki]");
        s = f.section("miasto");
        city = new CityRules(s.integer("limit_ludnosci", 1, 100), s.integer("ludnosc_minimalna", 0, 1000),
                s.integer("glod_ubytek", 0, 1000), s.integer("zywnosc_na_zloto", 1, 100), s.integer("towary_dzielnik", 1, 100),
                s.integer("limit_premii_handlowej", 0, 100), s.integer("premia_brzeg", 0, 500), s.integer("premia_rzeka", 0, 500),
                s.integer("premia_mineralow_gildia", 0, 500), s.integer("housing_builders_hall", 0, 500),
                s.integer("housing_sawmill", 0, 500),
                s.integer("housing_jeden_mieszkaniec", 0, 500), s.yesNo("nadwyzka_produkcji_przechodzi"),
                s.yesNo("nadwyzka_mieszkancow_przechodzi"));
        s = f.section("zakup");
        buy = new BuyRules(s.integer("mnoznik_od_zera", 1, 100), s.integer("mnoznik_do_jednej_trzeciej", 1, 100),
                s.integer("mnoznik_powyzej", 1, 100));
        s = f.section("osady");
        int cityHouses = s.integer("domki_do_miasta", 2, 100);
        outpost = new OutpostRules(s.integer("domki_na_start", 1, cityHouses - 1), cityHouses, s.integer("szansa_kurczenia", 0, 100),
                s.integer("wzrost_max", 1, 100), s.integer("kurczenie_max", 1, 100),
                s.integer("mnoznik_szansy_wzrostu", 0, 1000), s.integer("odleglosc_miast", 1, 20));
        s = f.section("miasta_neutralne");
        int minSize = s.integer("wielkosc_min", 1, 25);
        neutral = new NeutralRules(s.integer("tempo_wzrostu", 0, 1000), minSize, s.integer("wielkosc_max", minSize, 25),
                s.integer("limit_wzrostu", 0, 25), s.weighted("budynki_od_wielkosci", 1, 25));
        knownBuildings(s, "budynki_od_wielkosci", neutral.buildings.stream().map(IniFile.Weighted::name).toList());
        s = f.section("moc");
        powerSplit = new PowerSplit(s.integer("mana", 0, 100), s.integer("badania", 0, 100), s.integer("umiejetnosc", 0, 100));
        if (powerSplit.mana + powerSplit.research + powerSplit.skill != 100) {
            throw s.error("mana", "suma mana + badania + umiejetnosc musi wynosić 100");
        }
        s = f.section("widocznosc");
        // Najmniej 1: jednostka musi widzieć pole, na które ma wejść.
        sight = new SightRules(s.integer("jednostka", 1, 10), s.integer("miasto", 1, 10), s.integer("oracle", 1, 10));
        s = f.section("wojsko");
        army = new ArmyRules(s.integer("doswiadczenie_na_ture", 0, 100), s.integer("walka_limit_tur", 1, 1000),
                s.integer("objazd_bez_pytania", 0, 1000));
        s = f.section("bohaterowie");
        Map<String, Integer> factors = new LinkedHashMap<>();
        for (var w : s.weighted("trudnosc", 0, 1000)) factors.put(w.name(), w.value());
        hero = new HeroRules(s.integer("najwiecej", 0, 35), s.integer("szansa_podstawowa", 0, 100), s.integer("chwala_na_procent", 1, 1000),
                s.integer("szansa_najwyzsza", 0, 100), factors, s.integer("koszt_podstawowy", 0, 30000), s.integer("koszt_za_chwale", 0, 1000),
                s.integer("koszt_za_poziom", 0, 1000), s.integer("noble_zloto", 0, 1000), s.integer("chwala_famous", 0, 1000));
        showRolls = f.section("okno_tury").yesNo("pokaz_rzuty");
        f.rejectUnknownKeys();

        combat = readCombat(IniFile.read(dir.resolve("walka.ini")));
        readUnits(IniFile.read(dir.resolve("jednostki.ini")), false);
        readUnits(IniFile.read(dir.resolve("stwory.ini")), true);
        readHeroes(IniFile.read(dir.resolve("bohaterowie.ini")));
    }

    private CombatRules readCombat(IniFile f) {
        levels.addAll(readLevels(f.section("poziomy")));
        heroLevels.addAll(readLevels(f.section("poziomy_bohaterow")));
        if (levels.stream().noneMatch(l -> l.name().equals(UnitType.REGULAR))) throw f.section("poziomy").error(UnitType.REGULAR, "brakuje tego poziomu");
        if (heroLevels.stream().noneMatch(l -> l.name().equals(Level.CHAMPION))) throw f.section("poziomy_bohaterow").error(Level.CHAMPION, "brakuje tego poziomu");
        var dice = f.section("kosci");
        var range = f.section("odleglosc");
        var a = f.section("cechy");
        var duel = f.section("pojedynek");
        String first = duel.text("zaczyna");
        if (!first.equals("atakujacy") && !first.equals("obronca")) throw duel.error("zaczyna", "dozwolone wartości to „atakujacy” i „obronca”");
        CombatRules rules = new CombatRules(tens(dice, "szansa_trafienia"), tens(dice, "szansa_bloku"), tens(dice, "najmniejsza_szansa"),
                tens(range, "kara"), range.integer("co_ile_pol", 1, 100), tens(range, "long_range_kara_max"),
                a.integer("large_shield", 0, 100), a.integer("odpornosc_obrona", 0, 1000), a.integer("weapon_immunity_obrona", 0, 1000),
                a.integer("immolation", 0, 100), a.integer("fireball_spell", 0, 100), a.integer("doom_bolt_spell", 0, 1000),
                a.integer("healing_spell", 0, 1000), duel.integer("odstep", 1, 20), first.equals("atakujacy"), duel.yesNo("obronca_atakuje_wrecz"), army.battleTurnLimit);
        f.rejectUnknownKeys();
        return rules;
    }

    private static List<Level> readLevels(IniFile.Section s) {
        List<Level> out = new ArrayList<>();
        for (String name : s.keys()) {
            Map<String, Integer> v = new LinkedHashMap<>();
            for (var w : s.weighted(name, 0, 100000)) v.put(w.name(), w.value());
            if (!v.keySet().equals(Set.of("punkty", "atak", "trafienie", "obrona", "odpornosc", "zycie"))) {
                throw s.error(name, "potrzebne są: punkty, atak, trafienie, obrona, odpornosc, zycie");
            }
            if (v.get("trafienie") % 10 != 0) throw s.error(name, "trafienie musi być wielokrotnością 10");
            if (out.isEmpty() ? v.get("punkty") != 0 : v.get("punkty") < out.get(out.size() - 1).points()) {
                throw s.error(name, "punkty muszą zaczynać się od 0 i nie mogą maleć");
            }
            out.add(new Level(name, v.get("punkty"), v.get("atak"), v.get("trafienie"), v.get("obrona"), v.get("odpornosc"), v.get("zycie")));
        }
        return out;
    }

    private static int tens(IniFile.Section s, String key) {
        int v = s.integer(key, 0, 100);
        if (v % 10 != 0) throw s.error(key, "wartość musi być wielokrotnością 10");
        return v;
    }

    private void readUnits(IniFile f, boolean fantastic) {
        for (var s : f.sections()) {
            Set<String> owners = new LinkedHashSet<>(s.list("rasy"));
            for (String r : owners) if (!races.containsKey(r)) throw s.error("rasy", "nieznana rasa „" + r + "”");
            if (!fantastic && owners.isEmpty()) throw s.error("rasy", "brakuje tej wartości");
            Set<UnitType.Movement> movement = EnumSet.noneOf(UnitType.Movement.class);
            s.text("porusza");
            for (String m : s.list("porusza")) {
                UnitType.Movement move = null;
                for (var x : UnitType.Movement.values()) if (x.label.equals(m)) move = x;
                if (move == null) throw s.error("porusza", "dozwolone wartości to ziemia, woda i powietrze, a jest „" + m + "”");
                movement.add(move);
            }
            var found = shot(s);
            UnitType.Shot shot = found == null ? null : found.kind();
            int ranged = found == null ? 0 : found.strength();
            int hit = s.integer("trafienie", 0, 100, 0);
            if (hit % 10 != 0) throw s.error("trafienie", "wartość musi być wielokrotnością 10");
            boolean regular = s.has("od_poziomu");
            if (regular && !s.text("od_poziomu").equals(UnitType.REGULAR)) throw s.error("od_poziomu", "jedyna dozwolona wartość to Regular");
            UnitType u = new UnitType(s.name(), owners, fantastic ? realm(s, "magia") : null, knownBuildings(s, "wymaga", s.list("wymaga")),
                    fantastic ? 0 : s.integer("koszt", 1, 100000), fantastic ? 0 : s.integer("utrzymanie", 0, 1000), regular,
                    s.integer("figury", 1, 20), s.integer("ruch", 1, 20), movement, s.integer("atak", 0, 200), shot,
                    s.has("magia_strzalu") ? realm(s, "magia_strzalu") : null, ranged, shot == null ? 0 : s.integer("amunicja", 1, 1000),
                    s.integer("obrona", 0, 200), s.integer("odpornosc", 0, 100), s.integer("zycie", 1, 1000), hit, abilities(s));
            if (units.put(u.name(), u) != null) throw new ConfigException("jednostka [" + u.name() + "] jest w obu plikach: jednostki.ini i stwory.ini");
        }
        f.rejectUnknownKeys();
    }

    private void readHeroes(IniFile f) {
        for (var s : f.sections()) {
            if (!s.name().contains(" the ")) throw new ConfigException("bohaterowie.ini: [" + s.name() + "] nie ma postaci „Imię the Przydomek”");
            Map<HeroSkill, Integer> skills = new EnumMap<>(HeroSkill.class);
            for (String text : s.list("umiejetnosci")) {
                boolean strong = text.endsWith("*");
                HeroSkill skill = HeroSkill.byLabel(strong ? text.substring(0, text.length() - 1) : text);
                if (skill == null) throw s.error("umiejetnosci", "nieznana umiejętność „" + text + "”");
                if (strong && skill.limit != 2) throw s.error("umiejetnosci", skill.label + " nie ma wersji z gwiazdką");
                if (skills.put(skill, strong ? 2 : 1) != null) throw s.error("umiejetnosci", "„" + skill.label + "” występuje drugi raz");
            }
            int picks = s.integer("losowane", 0, 10, 0);
            HeroSkill.Pool pool = null;
            if (picks > 0) {
                for (var p : HeroSkill.Pool.values()) if (p.label.equals(s.text("lista"))) pool = p;
                if (pool == null) throw s.error("lista", "dozwolone wartości to Any, Fighter i Mage");
            }
            HeroType.Weapon weapon = null;
            for (var w : HeroType.Weapon.values()) if (w.label.equals(s.text("bron"))) weapon = w;
            if (weapon == null) throw s.error("bron", "dozwolone wartości to biała, łuk, różdżka, biała lub różdżka");
            Magic book = null;
            if (s.has("ksiega")) {
                for (Magic m : Magic.values()) if (m.label.equals(s.text("ksiega"))) book = m;
                if (book == null) throw s.error("ksiega", "nieznana magia „" + s.text("ksiega") + "”");
            }
            var shot = shot(s);
            heroes.put(s.name(), new HeroType(s.name(), s.integer("chwala", 0, 10000), !s.has("zglasza_sie") || s.yesNo("zglasza_sie"),
                    s.integer("utrzymanie", 0, 1000), s.integer("ruch", 1, 20), s.integer("atak", 0, 200), shot == null ? null : shot.kind(),
                    shot == null ? 0 : shot.strength(), s.integer("obrona", 0, 200), s.integer("odpornosc", 0, 100), s.integer("zycie", 1, 1000), weapon,
                    s.number("mana", 0, 1000, 0), abilities(s), skills, picks, pool, book, s.integer("wzrok", 1, 10, sight.unit),
                    s.list("czary"), s.text("historia"), s.text("cel")));
        }
        f.rejectUnknownKeys();
    }

    private record ShotValue(UnitType.Shot kind, int strength) {}

    /** Wpis „dystans”; null, gdy go nie ma. */
    private static ShotValue shot(IniFile.Section s) {
        var shots = s.weighted("dystans", 1, 100);
        if (shots.isEmpty()) return null;
        if (shots.size() > 1) throw s.error("dystans", "dozwolony jest jeden rodzaj strzału");
        for (var x : UnitType.Shot.values()) if (x.label.equals(shots.get(0).name())) return new ShotValue(x, shots.get(0).value());
        throw s.error("dystans", "dozwolone wartości to łuk, proca, głaz i magia");
    }

    private static Map<Ability, Integer> abilities(IniFile.Section s) {
        Map<Ability, Integer> out = new EnumMap<>(Ability.class);
        for (String text : s.list("cechy")) {
            int colon = text.indexOf(':');
            Ability a = Ability.byLabel(colon < 0 ? text : text.substring(0, colon).strip());
            if (a == null) throw s.error("cechy", "nieznana cecha „" + text + "”");
            int value = 1;
            if (a.valued != colon >= 0) throw s.error("cechy", "„" + text + "”: " + (a.valued ? "brakuje liczby po dwukropku" : "ta cecha nie ma liczby"));
            if (a.valued) {
                try {
                    value = Integer.parseInt(text.substring(colon + 1).strip());
                } catch (NumberFormatException e) {
                    throw s.error("cechy", "w „" + text + "” po dwukropku musi być liczba całkowita");
                }
                if (value < 0 || value > 100) throw s.error("cechy", "„" + text + "” jest poza zakresem od 0 do 100");
            }
            if (out.put(a, value) != null) throw s.error("cechy", "cecha „" + a.label + "” występuje drugi raz");
        }
        return out;
    }

    /** Nazwa magii. Arcane nie ma ksiąg, więc nie ma jej w Magic. */
    private static String realm(IniFile.Section s, String key) {
        String text = s.text(key);
        if (text.equals("Arcane")) return text;
        for (Magic m : Magic.values()) if (m.label.equals(text)) return text;
        throw s.error(key, "nieznana magia „" + text + "”");
    }

    /** Jednostki, które rasa może mieć. Wspólne, np. okręty, są na końcu. */
    public List<UnitType> unitsOf(String race) {
        return units.values().stream().filter(u -> u.races().contains(race)).toList();
    }

    private WorldRules readWorld(IniFile f) {
        var m = f.section("mapa");
        int width = m.integer("szerokosc", 16, 200);
        int height = m.integer("wysokosc", 14, 200);
        int margin = m.integer("margines", 1, 5);
        Map<String, Integer> land = Map.of("Small", m.integer("lad_small", 15, 60), "Medium", m.integer("lad_medium", 15, 60),
                "Large", m.integer("lad_large", 15, 60));
        var t = f.section("teren");
        var o = f.section("obiekty");
        var kinds = f.section("rodzaje_wezlow");
        var r = f.section("mineraly");
        Map<Plane, Map<Terrain, Integer>> nodeKinds = new EnumMap<>(Plane.class);
        for (Plane p : Plane.values()) nodeKinds.put(p, nodeKinds(kinds, p.label.toLowerCase(java.util.Locale.ROOT)));
        Map<Plane, Map<Terrain, List<IniFile.Weighted>>> table = new EnumMap<>(Plane.class);
        for (Plane p : Plane.values()) {
            Map<Terrain, List<IniFile.Weighted>> byTerrain = new EnumMap<>(Terrain.class);
            for (Terrain ground : List.of(Terrain.HILL, Terrain.MOUNTAIN, Terrain.DESERT, Terrain.FOREST, Terrain.SWAMP)) {
                String key = (p.label + "_" + ground.label).toLowerCase(java.util.Locale.ROOT);
                var list = r.weighted(key, 1, 1000);
                for (var w : list) if (!minerals.containsKey(w.name())) throw r.error(key, "nieznany minerał „" + w.name() + "”");
                byTerrain.put(ground, list);
            }
            table.put(p, byTerrain);
        }
        int riverMin = t.integer("rzeka_min", 1, 100);
        return new WorldRules(width, height, margin, land, t.integer("wzniesienia", 0, 1000), t.integer("pustynie", 0, 100), t.integer("bagna", 0, 100),
                t.integer("rozmiar_obszaru", 1, 1000), t.integer("rzeki", 0, 100), riverMin, t.integer("rzeka_max", riverMin, 1000),
                Map.of(Plane.ARCANUS, o.integer("wezly_arcanus", 0, 200), Plane.MYRROR, o.integer("wezly_myrror", 0, 200)),
                o.integer("ruiny", 0, 500), o.integer("miasta_neutralne", 0, 100), o.integer("rasa_wyspy_procent", 0, 100),
                nodeKinds,
                Map.of(Plane.ARCANUS, r.number("szansa_arcanus", 0, 100), Plane.MYRROR, r.number("szansa_myrror", 0, 100)), table);
    }

    private static Map<Terrain, Integer> nodeKinds(IniFile.Section s, String key) {
        Map<Terrain, Integer> out = new EnumMap<>(Terrain.class);
        for (var w : s.weighted(key, 0, 1000)) {
            Terrain kind = switch (w.name()) {
                case "Sorcery" -> Terrain.SORCERY_NODE;
                case "Nature" -> Terrain.NATURE_NODE;
                case "Chaos" -> Terrain.CHAOS_NODE;
                default -> throw s.error(key, "dozwolone rodzaje to Sorcery, Nature i Chaos, a jest „" + w.name() + "”");
            };
            if (out.put(kind, w.value()) != null) throw s.error(key, "rodzaj „" + w.name() + "” występuje drugi raz");
        }
        if (out.values().stream().mapToInt(i -> i).sum() == 0) throw s.error(key, "przynajmniej jedna liczba musi być większa od zera");
        return out;
    }

    private static Map<Magic, Integer> books(IniFile.Section s) {
        Map<Magic, Integer> out = new EnumMap<>(Magic.class);
        for (var w : s.weighted("ksiegi", 1, 50)) {
            Magic found = null;
            for (Magic m : Magic.values()) if (m.label.equals(w.name())) found = m;
            if (found == null) throw s.error("ksiegi", "nieznana magia „" + w.name() + "”");
            if (out.put(found, w.value()) != null) throw s.error("ksiegi", "magia „" + w.name() + "” występuje drugi raz");
        }
        return out;
    }

    private static Plane planeByLabel(IniFile.Section s, String label) {
        for (Plane p : Plane.values()) if (p.label.equals(label)) return p;
        throw s.error("swiat", "dozwolone wartości to Arcanus i Myrror, a jest „" + label + "”");
    }

    private List<String> knownBuildings(IniFile.Section s, String key, List<String> names) {
        for (String b : names) if (!buildings.containsKey(b)) throw s.error(key, "nieznany budynek „" + b + "”");
        return List.copyOf(names);
    }

    private void rejectRequirementCycles() {
        for (String b : buildings.keySet()) visit(b, new ArrayList<>());
    }

    private void visit(String b, List<String> path) {
        if (path.contains(b)) throw new ConfigException("budynki.ini: wymagania tworzą pętlę: " + String.join(" → ", path) + " → " + b);
        path.add(b);
        for (String r : buildings.get(b).requires()) visit(r, path);
        path.remove(path.size() - 1);
    }

    public List<String> scenario(String race, String profile) {
        List<String> own = scenarios.getOrDefault(race, Map.of()).get(profile);
        return own != null ? own : scenarios.get("domyslny").get(profile);
    }
}
