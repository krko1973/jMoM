package jmom.game;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import jmom.city.BuildPlanner;
import jmom.city.City;
import jmom.city.CityEconomy;
import jmom.city.CityReport;
import jmom.city.Hero;
import jmom.city.Project;
import jmom.city.Unit;
import jmom.config.GameConfig;
import jmom.config.HeroSkill;
import jmom.config.HeroType;
import jmom.config.Level;
import jmom.config.Magic;
import jmom.config.Plane;
import jmom.config.Race;
import jmom.config.Retort;
import jmom.config.Wizard;
import jmom.core.Dice;
import jmom.core.Journal;
import jmom.world.IslandGenerator;
import jmom.world.WorldMap;
import jmom.world.WorldMap.Pos;

/** Stan jednej rozgrywki i działania gracza. Nie zna ekranu. */
public final class Game {
    public final GameConfig config;
    public final long seed;
    public final Plane plane;
    public final WorldMap map;
    public final Journal journal = new Journal();
    public final Dice dice;
    /** Wszystkie miasta i osady, w kolejności powstania. */
    public final List<City> cities = new ArrayList<>();
    /** Oddziały gracza od najstarszego. */
    public final List<Unit> units = new ArrayList<>();
    private final boolean[][] explored;
    private final Random names;
    public final CityEconomy economy;
    public final BuildPlanner planner;
    /** Komunikaty dla gracza z ostatniej tury. */
    public final List<String> messages = new ArrayList<>();
    public enum NewsKind { ROZWOJ, BUDOWA, ODDZIAL, KLOPOT }

    /** Krótka wiadomość do okna początku tury; city jest null, gdy nie dotyczy miasta. */
    public record News(City city, NewsKind kind, String text) {}

    public final List<News> news = new ArrayList<>();
    /** Oddziały, które w tej turze przerwały marsz i czekają na decyzję gracza. */
    public final List<Halt> halts = new ArrayList<>();
    /** Budowa, którą gracz widział przy ostatnim zajrzeniu do miasta. */
    private final Map<City, Project> checked = new HashMap<>();
    public int turn = 1;
    public int gold;
    public int mana;
    public int research;
    public int skill;
    public double taxRate;
    public boolean religiousRetort;
    /** Chwała czarodzieja bez dodatku od bohaterów z Legendary. */
    public int baseFame;
    public String difficulty = "Hard";
    /** Wszyscy bohaterowie, także zajęci i polegli. */
    public final List<Hero> heroes = new ArrayList<>();
    /** Bohater, który czeka na odpowiedź; null, gdy nikogo nie ma. */
    public Hero offer;
    /** Gra sama ustawia rolników tak, żeby żywności starczało, a reszta mieszkańców pracowała przy produkcji. */
    public boolean autoFood;
    public Wizard wizard;
    public NewGame.Banner banner = NewGame.Banner.YELLOW;

    public Game(GameConfig config, NewGame choice, long seed) {
        this(config, choice.wizard().plane(), choice.race().name(), seed, choice.wizard(), choice.land());
        banner = choice.banner();
        difficulty = choice.difficulty();
        journal.step("", "Czarodziej " + wizard.name() + ", ksiąg: " + wizard.bookCount() + ", zdolności: "
                + (wizard.retorts().isEmpty() ? "brak" : String.join(", ", wizard.retorts())));
        journal.step("", "Ląd " + choice.land() + ". Trudność " + choice.difficulty() + " wpływa na razie tylko na zgłoszenia bohaterów, magia " + choice.magic() + " na nic");
    }

    /** Gra z czarodziejem, który wydał wszystkie punkty na księgi jednej magii. */
    public Game(GameConfig config, Plane plane, String raceName, long seed) {
        this(config, plane, raceName, seed, null, "Large");
    }

    private Game(GameConfig config, Plane plane, String raceName, long seed, Wizard chosen, String land) {
        this(config, plane, IslandGenerator.generate(config, plane, land, seed), seed);
        if (chosen != null) {
            wizard = chosen;
            religiousRetort = chosen.retorts().stream().anyMatch(Retort.RELIGIOUS::contains);
            if (chosen.has(Retort.FAMOUS)) baseFame = config.hero.famousFame();
        }
        Race race = config.races.get(raceName);
        placeStart(race);
        journal.turn(turn);
        journal.phase("START", "Nowa gra: " + plane + ", " + race.name() + ", ziarno " + seed);
        journal.step("", "Wyspa " + map.width + " × " + map.height + ", miast neutralnych: "
                + cities.stream().filter(c -> c.neutral).count());
        // Osobna kostka: umiejętności bohaterów nie zmieniają przebiegu tur.
        Dice skills = new Dice(seed ^ 0x4865726FL, journal);
        for (Hero h : heroes) h.draw(skills);
        autoFood = true;
        autoBalance();
    }

    /** Pusta gra na podanej mapie; miasta dodaje wywołujący. */
    public Game(GameConfig config, Plane plane, WorldMap map, long seed) {
        Phase.order(config.phaseNames);
        this.config = config;
        this.plane = plane;
        this.map = map;
        this.seed = seed;
        this.dice = new Dice(seed ^ 0x6A4D6F4DL, journal);
        this.economy = new CityEconomy(config, map, cities);
        this.planner = new BuildPlanner(config, map);
        this.explored = new boolean[map.width][map.height];
        this.names = new Random(seed + 2);
        this.gold = config.start.gold();
        this.taxRate = config.start.taxRate();
        for (HeroType h : config.heroes.values()) heroes.add(new Hero(h));
        this.wizard = new Wizard("Czarodziej", Map.of(Magic.LIFE, config.start.picks()), List.of());
    }

    private void placeStart(Race race) {
        Random random = new Random(seed + 1);
        List<Pos> places = new ArrayList<>(map.positions());
        Collections.shuffle(places, random);
        Pos best = places.stream().filter(p -> economy.settleObstacle(p) == null)
                .max(Comparator.comparingInt(p -> economy.landFood(p, null)))
                .orElseThrow(() -> new IllegalStateException("Na wyspie nie ma miejsca na miasto"));
        City capital = new City(nextName(race), race, best, false, config.start.population());
        capital.fortress = true;
        capital.buildings.addAll(config.start.buildings());
        capital.scenario = City.Scenario.PRODUKTYWNOSC;
        addCity(capital);
        for (var u : race.startingUnits()) addUnit(new Unit(u.name(), u.value(), race, best));
        capital.project = chooseNext(capital);

        List<Race> local = config.races.values().stream().filter(r -> r.plane() == plane).toList();
        Race main = local.get(random.nextInt(local.size()));
        int left = IslandGenerator.scaled(config, config.world.neutralCities());
        for (Pos p : places) {
            if (left == 0) break;
            if (economy.settleObstacle(p) != null || economy.landFood(p, null) < config.neutral.minSize()) continue;
            Race r = random.nextInt(100) < config.world.mainRacePercent() ? main : local.get(random.nextInt(local.size()));
            int size = config.neutral.minSize() + random.nextInt(config.neutral.maxSize() - config.neutral.minSize() + 1);
            City c = new City(nextName(r), r, p, true, size * 1000);
            for (var b : config.neutral.buildings()) {
                if (size >= b.value() && !config.buildings.get(b.name()).excludedRaces().contains(r.name())) c.buildings.add(b.name());
            }
            cities.add(c);
            left--;
        }
    }

    /** Losowa wolna nazwa z listy rasy, a gdy wszystkie są zajęte, z listy innej rasy. */
    String nextName(Race race) {
        List<List<String>> lists = new ArrayList<>(List.of(config.cityNames.get(race.name())));
        lists.addAll(config.cityNames.values());
        for (List<String> list : lists) {
            List<String> free = list.stream().filter(n -> cities.stream().noneMatch(c -> c.name.equals(n))).toList();
            if (!free.isEmpty()) return free.get(names.nextInt(free.size()));
        }
        return race.name() + " " + (cities.size() + 1);
    }

    public void addCity(City c) {
        cities.add(c);
        if (!c.neutral) revealAroundCity(c.pos);
        for (Unit u : units) if (u.pos.equals(c.pos)) c.garrison.add(u);
    }

    public void addUnit(Unit u) {
        units.add(u);
        place(u, u.pos);
    }

    void removeUnit(Unit u) {
        units.remove(u);
        if (u.hero != null && u.hero.state == Hero.State.W_SLUZBIE) {
            // Zwolniony zachowuje doświadczenie i może wrócić. Poległemu stan ustawi walka.
            u.hero.state = Hero.State.WOLNY;
            u.hero.experience = u.experience;
        }
        for (City c : cities) c.garrison.remove(u);
    }

    private void place(Unit u, Pos p) {
        for (City c : cities) c.garrison.remove(u);
        u.pos = p;
        City c = cityAt(p);
        if (c != null) c.garrison.add(u);
        reveal(p, u.hero == null ? config.sight.unit() : u.hero.type.sight());
    }

    // --- odkrywanie mapy ---

    public boolean explored(Pos p) {
        return explored[p.x()][p.y()];
    }

    void reveal(Pos centre, int radius) {
        for (int y = centre.y() - radius; y <= centre.y() + radius; y++) {
            for (int x = centre.x() - radius; x <= centre.x() + radius; x++) if (map.inside(x, y)) explored[x][y] = true;
        }
    }

    public List<City> playerCities() {
        return cities.stream().filter(c -> !c.neutral).toList();
    }

    public City cityAt(Pos p) {
        return cities.stream().filter(c -> c.pos.equals(p)).findFirst().orElse(null);
    }

    public List<Unit> unitsAt(Pos p) {
        return units.stream().filter(u -> u.pos.equals(p)).toList();
    }

    public CityEconomy.Realm realm() {
        String capitalRace = cities.stream().filter(c -> c.fortress).map(c -> c.race.name()).findFirst()
                .orElseGet(() -> cities.get(0).race.name());
        return new CityEconomy.Realm(taxRate, capitalRace, wizard.bookCount(), plane, religiousRetort);
    }

    public CityReport report(City c) {
        return economy.report(c, realm());
    }

    /** Miasto widzi kwadrat bez czterech narożników, jak w oryginale. */
    private void revealAroundCity(Pos centre) {
        int r = config.sight.city();
        for (int dy = -r; dy <= r; dy++) {
            for (int dx = -r; dx <= r; dx++) {
                boolean corner = r > 0 && Math.abs(dx) == r && Math.abs(dy) == r;
                int x = centre.x() + dx, y = centre.y() + dy;
                if (!corner && map.inside(x, y)) explored[x][y] = true;
            }
        }
    }

    /** Podział mocy na turę. Punkty z zaokrągleń dostają części z największą resztą, więc 12 daje 4, 4 i 4. */
    public record PowerShare(int mana, int research, int skill) {}

    public PowerShare share(int power) {
        int total = Math.max(0, power);
        int[] percent = {config.powerSplit.mana(), config.powerSplit.research(), config.powerSplit.skill()};
        int[] part = new int[3];
        int left = total;
        for (int i = 0; i < 3; i++) left -= part[i] = total * percent[i] / 100;
        for (; left > 0; left--) {
            int best = 0;
            for (int i = 1; i < 3; i++) {
                if (total * percent[i] - part[i] * 100 > total * percent[best] - part[best] * 100) best = i;
            }
            part[best]++;
        }
        return new PowerShare(part[0], part[1], part[2]);
    }

    /** Mana z podziału mocy. Mana Focusing daje 25% więcej, z zaokrągleniem w dół. */
    public int manaIncome(int power) {
        int mana = share(power).mana();
        return wizard.has(Retort.MANA_FOCUSING) ? mana * 5 / 4 : mana;
    }

    /** Numer poziomu oddziału na liście poziomów, od 0. Doświadczenie daje najwyżej Elite, a Warlord dokłada jeden poziom. */
    public int level(Unit u) {
        if (u.hero != null) return heroLevel(u.experience);
        long earned = config.levels.stream().mapToInt(Level::points).distinct().filter(p -> p <= u.experience).count() - 1;
        return Math.min((int) earned + (wizard.has(Retort.WARLORD) ? 1 : 0), config.levels.size() - 1);
    }

    public Level levelOf(Unit u) {
        return (u.hero == null ? config.levels : config.heroLevels).get(level(u));
    }

    // --- bohaterowie ---

    /** Poziom z samego doświadczenia, od 0. */
    private int earnedLevel(int experience) {
        return (int) config.heroLevels.stream().filter(l -> l.points() <= experience).count() - 1;
    }

    /** Numer poziomu bohatera u tego czarodzieja, od 0. Warlord dokłada jeden poziom. */
    public int heroLevel(int experience) {
        return Math.min(earnedLevel(experience) + (wizard.has(Retort.WARLORD) ? 1 : 0), config.heroLevels.size() - 1);
    }

    public Hero.Stats stats(Hero h) {
        int level = heroLevel(h.experience);
        return h.stats(level, config.heroLevels.get(level), config.combat.hit());
    }

    public List<Unit> hired() {
        return units.stream().filter(u -> u.hero != null).toList();
    }

    /** Chwała razem z dodatkiem od bohaterów z Legendary. */
    public int fame() {
        return baseFame + sum(HeroSkill.LEGENDARY);
    }

    /** Badania od bohaterów z Sage. */
    public int heroResearch() {
        return sum(HeroSkill.SAGE);
    }

    private int sum(HeroSkill s) {
        return hired().stream().mapToInt(u -> u.hero.bonus(s, level(u))).sum();
    }

    /** Złoto od bohaterów z Noble. */
    public int nobleGold() {
        return (int) hired().stream().filter(u -> u.hero.has(HeroSkill.NOBLE)).count() * config.hero.nobleGold();
    }

    /** Utrzymanie podanych oddziałów; każdy punkt chwały zmniejsza je o 1. */
    int upkeep(List<Unit> list) {
        return Math.max(0, list.stream().mapToInt(u -> u.goldUpkeep).sum() - fame());
    }

    /** Szansa na zgłoszenie w tej turze, w dziesiątych częściach procentu. */
    public int offerChance() {
        var r = config.hero;
        int own = hired().size();
        if (own >= r.limit()) return 0;
        int factor = r.difficulty().getOrDefault(difficulty, 100);
        int percent = (r.baseChance() + fame() / r.famePerPercent()) * (wizard.has(Retort.FAMOUS) ? 2 : 1) * Math.max(100, factor) / 100 / ((own + 3) / 2);
        return Math.min(percent, r.maxChance()) * Math.min(100, factor) / 10;
    }

    /** Bohaterowie, którzy mogą się teraz zgłosić sami. */
    public List<Hero> candidates() {
        int fame = fame();
        return heroes.stream().filter(h -> h.state == Hero.State.WOLNY && h.type.forHire() && h.type.fame() <= fame
                && (h.type.book() == null || wizard.books().getOrDefault(h.type.book(), 0) > 0)).toList();
    }

    /** Cena: rośnie z wymaganą chwałą i doświadczeniem, Charismatic płaci połowę. */
    public int fee(Hero h) {
        var r = config.hero;
        int base = r.baseFee() + h.type.fame() * r.feePerFame();
        int fee = base * (100 + r.feePerLevel() * earnedLevel(h.experience)) / 100;
        return wizard.has(Retort.CHARISMATIC) ? fee / 2 : fee;
    }

    /** Dochód złota na turę, gdy ten bohater już służy: żołd, Noble i chwała od Legendary. Niczego nie zmienia. */
    public int goldIncomeWith(Hero h) {
        Unit u = new Unit(h, playerCities().get(0).pos);
        units.add(u);
        try {
            return budget().gold();
        } finally {
            units.remove(u);
        }
    }

    /** Przyjmuje bohatera, który czeka na odpowiedź. Staje w mieście z twierdzą. */
    public Unit hire() {
        Hero h = offer;
        if (h == null) throw new IllegalStateException("Nikt nie czeka na odpowiedź");
        int price = fee(h);
        if (price > gold) throw new IllegalArgumentException("Brakuje złota: potrzeba " + price + ", jest " + gold);
        gold -= price;
        offer = null;
        h.state = Hero.State.W_SLUZBIE;
        City home = playerCities().stream().filter(c -> c.fortress).findFirst().orElse(playerCities().get(0));
        Unit u = new Unit(h, home.pos);
        addUnit(u);
        journal.step(h.type.name(), "Gracz zatrudnia za " + price + " złota, " + home.name);
        news.add(new News(null, NewsKind.ODDZIAL, h.type.name() + " wstępuje na służbę, czeka w: " + home.name));
        return u;
    }

    /** Odmowa: bohater idzie szukać przygód i następnym razem ma o poziom więcej, dopóki nie zostanie Championem. */
    public void refuse() {
        Hero h = offer;
        if (h == null) return;
        offer = null;
        journal.step(h.type.name(), "Odmowa");
        train(h);
    }

    void train(Hero h) {
        int level = earnedLevel(h.experience);
        if (level + 1 >= config.heroLevels.size() || config.heroLevels.stream().limit(level + 1).anyMatch(l -> l.name().equals(Level.CHAMPION))) return;
        h.experience = config.heroLevels.get(level + 1).points();
        journal.step(h.type.name(), "Odchodzi i zdobywa poziom " + config.heroLevels.get(level + 1).name());
    }

    /** Podsumowanie imperium na najbliższą turę. */
    public record Budget(int gold, int food, int power, int research) {}

    public Budget budget() {
        int g = 0, f = 0, p = 0, r = 0;
        for (City c : playerCities()) {
            if (c.outpost()) continue;
            CityReport rep = report(c);
            g += rep.netGold();
            f += Math.max(0, rep.foodSurplus());
            p += rep.power();
            r += rep.research();
        }
        g += nobleGold() - upkeep(units);
        r += heroResearch();
        f -= (int) units.stream().filter(u -> u.hero == null).count();
        if (f > 0) g += f / config.city.foodPerGold();
        return new Budget(g, f, p, r);
    }

    // --- działania gracza ---

    public int cost(City c, Project p) {
        return p.kind() == Project.Kind.BUILDING ? config.buildings.get(p.building()).cost()
                : p.kind() == Project.Kind.SETTLERS ? c.race.settlersCost() : 0;
    }

    /** Powód odmowy albo null, gdy budowę można wybrać. */
    public String cannotBuild(City c, Project p) {
        if (c.outpost()) return "osada niczego nie buduje";
        if (p.kind() == Project.Kind.SETTLERS && c.size() < 2) return "osadnicy wymagają co najmniej 2000 mieszkańców";
        return p.kind() == Project.Kind.BUILDING ? planner.cannotStart(c, p.building()) : null;
    }

    public void choose(City c, Project p) {
        String why = cannotBuild(c, p);
        if (why != null) throw new IllegalArgumentException(why);
        c.queue.clear();
        c.project = p;
        if (p.kind() == Project.Kind.TRADE_GOODS) c.scenario = City.Scenario.BRAK;
        journal.step(c.name, "Gracz wybiera: " + p);
    }

    public void setScenario(City c, City.Scenario s) {
        c.scenario = s;
        journal.step(c.name, s == City.Scenario.BRAK ? "Brak scenariusza" : "Scenariusz: " + s);
        if (!c.project.hasCost() || c.progress == 0 && c.project.kind() == Project.Kind.BUILDING) {
            c.project = chooseNext(c);
        }
    }

    /** Następna budowa. Gdy nic nie zaplanowano, miasto bez scenariusza ustawia Housing, jak w oryginale. */
    Project chooseNext(City c) {
        Project p = planned(c);
        if (p != null) return p;
        return c.scenario == City.Scenario.BRAK && !full(c) ? Project.HOUSING : Project.TRADE_GOODS;
    }

    /** Miasto osiągnęło maksimum ludności, więc Housing nic już nie daje. */
    boolean full(City c) {
        return c.size() >= report(c).maxPopulation();
    }

    /** Budowa z kolejki albo ze scenariusza; null, gdy nic nie zaplanowano. */
    Project planned(City c) {
        while (!c.queue.isEmpty()) {
            Project p = c.queue.remove(0);
            if (cannotBuild(c, p) == null) return p;
        }
        String b = planner.next(c);
        return b == null ? null : Project.of(b);
    }

    /** Cena dokończenia budowy; -1, gdy zakup nie ma sensu albo nie jest możliwy. */
    public int buyPrice(City c) {
        if (c.outpost() || !c.project.hasCost()) return -1;
        int cost = cost(c, c.project), left = cost - c.progress;
        if (left <= report(c).production()) return -1;
        int factor = c.progress == 0 ? config.buy.fromZero() : c.progress * 3 < cost ? config.buy.upToThird() : config.buy.above();
        return left * factor;
    }

    public void buy(City c) {
        int price = buyPrice(c);
        if (price < 0 || price > gold) throw new IllegalArgumentException("Nie można kupić tej budowy");
        gold -= price;
        c.progress = cost(c, c.project);
        journal.step(c.name, "Gracz kupuje " + c.project + " za " + price + " złota");
    }

    /** Propozycja liczby dodatkowych rolników w miastach, żeby wojsko miało co jeść. Niczego nie zmienia. */
    public Map<City, Integer> foodPlan() {
        Map<City, Integer> old = new HashMap<>();
        for (City c : playerCities()) old.put(c, c.extraFarmers);
        Map<City, Integer> plan = new LinkedHashMap<>();
        int food = budget().food();
        while (food < 0) {
            City best = null;
            double bestLoss = Double.MAX_VALUE;
            for (City c : playerCities()) {
                if (c.outpost()) continue;
                CityReport before = report(c);
                if (before.workers() == 0) continue;
                c.extraFarmers++;
                CityReport after = report(c);
                c.extraFarmers--;
                int gain = after.food() - before.food();
                double loss = gain == 0 ? Double.MAX_VALUE : (double) (before.production() - after.production()) / gain;
                if (loss < bestLoss) {
                    bestLoss = loss;
                    best = c;
                }
            }
            if (best == null) break;
            best.extraFarmers++;
            plan.put(best, best.extraFarmers);
            food = budget().food();
        }
        old.forEach((c, n) -> c.extraFarmers = n);
        return plan;
    }

    /** Bilans żywności po wykonaniu planu. Niczego nie zmienia. */
    public int foodAfter(Map<City, Integer> plan) {
        Map<City, Integer> old = new HashMap<>();
        plan.forEach((c, n) -> {
            old.put(c, c.extraFarmers);
            c.extraFarmers = n;
        });
        int food = budget().food();
        old.forEach((c, n) -> c.extraFarmers = n);
        return food;
    }

    public void balanceFood(Map<City, Integer> plan) {
        plan.forEach((c, n) -> {
            c.extraFarmers = n;
            journal.step(c.name, "Dodatkowych rolników: " + n);
        });
    }

    /**
     * Automatyczny bilans: najmniejsza liczba rolników, która wyżywi miasta i wojsko. Dodatkowych przydziela tam,
     * gdzie kosztuje to najmniej produkcji. Nic nie robi, gdy gracz wyłączył bilans.
     */
    public void autoBalance() {
        if (!autoFood) return;
        Map<City, Integer> old = new LinkedHashMap<>();
        for (City c : playerCities()) {
            old.put(c, c.extraFarmers);
            c.extraFarmers = 0;
        }
        foodPlan().forEach((c, n) -> c.extraFarmers = n);
        old.forEach((c, n) -> {
            if (c.extraFarmers != n) journal.step(c.name, "Automatyczny bilans, dodatkowych rolników: " + c.extraFarmers);
        });
    }

    /**
     * Najkrótsza droga lądem, bez pola startowego; null, gdy jej nie ma. Korzysta tylko z tego, co gracz widział:
     * nieodkryte pola uznaje za możliwe do przejścia.
     */
    public List<Pos> path(Pos from, Pos to) {
        Map<Pos, Pos> previous = new HashMap<>();
        ArrayDeque<Pos> queue = new ArrayDeque<>(List.of(from));
        previous.put(from, null);
        while (!queue.isEmpty()) {
            Pos p = queue.poll();
            if (p.equals(to)) {
                List<Pos> out = new ArrayList<>();
                for (Pos q = p; !q.equals(from); q = previous.get(q)) out.add(0, q);
                return out;
            }
            // Najpierw pola w pionie i poziomie, żeby droga nie skręcała bez potrzeby.
            List<Pos> next = new ArrayList<>(map.neighbours(p));
            next.sort(Comparator.comparingInt(n -> Math.abs(n.x() - p.x()) + Math.abs(n.y() - p.y())));
            for (Pos n : next) {
                if (previous.containsKey(n) || explored(n) && blocked(n)) continue;
                previous.put(n, p);
                queue.add(n);
            }
        }
        return null;
    }

    /** Widoczne pole, na które można wejść tylko walką: węzeł, ruiny albo miasto neutralne. */
    public boolean guarded(Pos p) {
        City c = cityAt(p);
        return explored(p) && (map.at(p).encounter() || c != null && c.neutral);
    }

    private boolean blocked(Pos p) {
        City c = cityAt(p);
        return map.at(p).terrain.water() || map.at(p).encounter() || c != null && c.neutral;
    }

    /** Przerwany marsz. planned: ile pól miało zostać; now: ile zostało naprawdę, 0, gdy drogi nie ma. */
    public record Halt(Unit unit, Pos target, int planned, int now) {}

    /** Wysyła oddział na pole. Pierwszy krok robi od razu, jeśli nie ruszał się w tej turze. */
    public void order(Unit u, Pos to) {
        List<Pos> way = path(u.pos, to);
        if (way == null) throw new IllegalArgumentException(u.name + " nie dojdą na to pole");
        u.target = to;
        u.staying = false;
        u.planned = way.size();
        halts.removeIf(h -> h.unit() == u);
        advance(u);
    }

    /** Oddział zostaje na miejscu do następnego rozkazu. */
    public void stay(Unit u) {
        u.target = null;
        u.staying = true;
        halts.removeIf(h -> h.unit() == u);
        journal.step(u.name, "Zostaje na miejscu");
    }

    /** Oddziały, które mogą się ruszyć i nie mają rozkazu. */
    public List<Unit> waiting() {
        return units.stream().filter(u -> u.target == null && !u.staying && !u.moved).toList();
    }

    /**
     * Miasta, które niczego nie budują, a gracz jeszcze tego nie obejrzał. O Housing gra przypomina co turę,
     * o Trade Goods raz, dopóki nie zmieni się budowa.
     */
    public List<City> idleCities() {
        return playerCities().stream().filter(c -> !c.outpost() && !c.project.hasCost() && !c.project.equals(checked.get(c))).toList();
    }

    /** Gracz zajrzał do miasta i widział, co ono robi. */
    public void check(City c) {
        checked.put(c, c.project);
    }

    void advance(Unit u) {
        if (u.moved || u.target == null) return;
        List<Pos> way = path(u.pos, u.target);
        if (way == null || way.size() > u.planned + config.army.detourLimit()) {
            int now = way == null ? 0 : way.size();
            halts.add(new Halt(u, u.target, u.planned, now));
            u.target = null;
            messages.add(u.name + (way == null ? ": droga do celu jest zablokowana" : ": droga wydłużyła się, czeka na rozkaz"));
            journal.step(u.name, way == null ? "Marsz przerwany, cel jest niedostępny"
                    : "Marsz przerwany: zostało " + now + " pól zamiast " + u.planned);
            return;
        }
        if (!way.isEmpty()) {
            if (unitsAt(way.get(0)).size() >= GameConfig.MAX_STACK) {
                messages.add(u.name + ": na następnym polu nie ma już miejsca");
                return;
            }
            place(u, way.get(0));
            u.moved = true;
            u.planned--;
            journal.step(u.name, "Ruch na pole " + u.pos.x() + ", " + u.pos.y());
        }
        if (u.pos.equals(u.target)) u.target = null;
    }

    public City settle(Unit u) {
        String why = economy.settleObstacle(u.pos);
        if (!u.settlers()) why = "osady zakładają tylko osadnicy";
        if (why != null) throw new IllegalArgumentException("Nie można założyć osady: " + why);
        removeUnit(u);
        City c = new City(nextName(u.race), u.race, u.pos, false, 0);
        c.houses = config.outpost.startHouses();
        c.scenario = City.Scenario.PRODUKTYWNOSC;
        addCity(c);
        journal.step(c.name, "Założono osadę: " + c.houses + " z " + config.outpost.cityHouses() + " domków");
        return c;
    }

    public void nextTurn() {
        checked.values().removeIf(Project.HOUSING::equals);
        new TurnEngine(this).run();
    }
}
