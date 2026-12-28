package jmom;

import static jmom.Check.CONFIG;
import static jmom.Check.eq;
import static jmom.Check.finish;
import static jmom.Check.rejects;
import static jmom.Check.test;
import static jmom.Check.yes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import jmom.city.City;
import jmom.city.CityEconomy;
import jmom.city.CityReport;
import jmom.city.Hero;
import jmom.city.Project;
import jmom.city.Unit;
import jmom.config.GameConfig;
import jmom.config.HeroSkill;
import jmom.config.HeroType;
import jmom.config.Magic;
import jmom.config.Plane;
import jmom.config.Terrain;
import jmom.config.Wizard;
import jmom.config.WizardBuilder;
import jmom.game.Game;
import jmom.game.NewGame;
import jmom.world.IslandGenerator;
import jmom.world.WorldMap;
import jmom.world.WorldMap.Pos;

/** Testy logiki gry bez zewnętrznych bibliotek. Uruchamia je testy.sh. */
public final class Tests {
    private static final GameConfig C = GameConfig.load(CONFIG);
    /** Zasady 1.31 do porównań z oryginałem: nadwyżka produkcji i mieszkańców przepada. */
    private static final GameConfig C131 = original();

    private static GameConfig original() {
        try {
            Path dir = Files.createTempDirectory("jmom131");
            try {
                try (var files = Files.list(CONFIG)) {
                    for (Path f : files.toList()) Files.copy(f, dir.resolve(f.getFileName()));
                }
                Path rules = dir.resolve("zasady.ini");
                Files.writeString(rules, Files.readString(rules).replace("_przechodzi = tak", "_przechodzi = nie"));
                return GameConfig.load(dir);
            } finally {
                try (var files = Files.list(dir)) {
                    for (Path f : files.toList()) Files.delete(f);
                }
                Files.delete(dir);
            }
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    private static void wizard() {
        eq("czarodziejów", 14, C.wizards.size());
        eq("zdolności", 18, C.retorts.size());
        for (Wizard w : C.wizards.values()) {
            int picks = w.bookCount() + w.retorts().stream().mapToInt(r -> C.retorts.get(r).cost()).sum();
            eq("punkty: " + w.name(), w.name().equals("Lo Pan") ? 12 : 11, picks);
            for (String r : w.retorts()) yes(w.name() + " spełnia wymagania " + r, C.retorts.get(r).allowed(w.books()));
        }
        // Zrzut użytkownika: Myrran i 8 ksiąg Life.
        WizardBuilder b = new WizardBuilder(C);
        yes("bez ksiąg nie ma Archmage", b.cannotTake(C.retorts.get("Archmage")) != null);
        b.toggle(C.retorts.get("Myrran"));
        eq("po Myrran", 8, b.left());
        for (int i = 0; i < 8; i++) b.add(Magic.LIFE);
        eq("wszystko wydane", 0, b.left());
        yes("dziewiątej księgi nie ma", b.cannotAdd(Magic.LIFE) != null);
        yes("Life wyklucza Death", b.cannotAdd(Magic.DEATH).contains("wykluczają"));
        Wizard ariel = b.build("Ariel");
        eq("start na Myrrorze", Plane.MYRROR, ariel.plane());
        Game g = new Game(C, new NewGame(ariel, C.races.get("Draconians"), NewGame.Banner.GREEN, "Impossible", "Large", "Powerful"), 7);
        City c = g.playerCities().get(0);
        int minerals = g.map.catchment(c.pos).stream().map(p -> g.map.at(p).mineral).filter(Objects::nonNull).mapToInt(m -> C.minerals.get(m).power()).sum();
        eq("moc jak na zrzucie: 8 ksiąg + 5 + 2", 15, g.budget().power() - minerals);

        b = new WizardBuilder(C);
        for (int i = 0; i < 4; i++) b.add(Magic.DEATH);
        b.toggle(C.retorts.get("Infernal Power"));
        b.toggle(C.retorts.get("Mana Focusing"));
        eq("punkty", 4, b.left());
        b.remove(Magic.DEATH);
        yes("bez czwartej księgi obie odpadają", !b.has("Infernal Power") && !b.has("Mana Focusing"));
        eq("i oddają punkty", 8, b.left());
        for (String r : List.of("Alchemy", "Artificer", "Conjurer", "Charismatic")) b.toggle(C.retorts.get(r));
        b.add(Magic.CHAOS);
        b.toggle(C.retorts.get("Sage Master"));
        yes("Node Mastery wymaga trzech magii", b.cannotTake(C.retorts.get("Node Mastery")).startsWith("Wymaga"));

        Game m = new Game(C, new NewGame(C.wizards.get("Oberic"), C.races.get("High Men"), NewGame.Banner.RED, "Normal", "Medium", "Normal"), 7);
        eq("Mana Focusing: 4 + 25%", 5, m.manaIncome(12));
        eq("Oberic zaczyna na Arcanusie", Plane.ARCANUS, m.plane);
        yes("Rjak ma premię ze świątyń", new Game(C, new NewGame(C.wizards.get("Rjak"), C.races.get("Orcs"), NewGame.Banner.RED, "Normal", "Medium", "Normal"), 7).religiousRetort);
    }

    private static void landSize() {
        for (String magician : List.of("Ariel", "Sss'ra")) {
            Wizard w = C.wizards.get(magician);
            long previous = 0;
            for (String size : NewGame.LANDS) {
                long land = 0;
                for (int seed = 1; seed <= 60; seed++) {
                    Game g = new Game(C, new NewGame(w, C.races.get("High Men"), NewGame.Banner.YELLOW, "Normal", size, "Normal"), seed);
                    yes("miasto na lądzie", !g.map.at(g.playerCities().get(0).pos).terrain.water());
                    yes("jest co zdobywać: " + size + " " + seed, g.cities.size() > 1 && g.map.positions().stream().anyMatch(p -> g.map.at(p).encounter()));
                    land += g.map.positions().stream().filter(p -> !g.map.at(p).terrain.water()).count();
                }
                yes(size + " większy od poprzedniego", land > previous * 5 / 4);
                previous = land;
            }
        }
    }

    private static void foodAfter() {
        Game g = new Game(C, Plane.ARCANUS, grass(), 1);
        City c = city(g, "High Men", 4000);
        for (int i = 0; i < 3; i++) g.addUnit(spearmen(c));
        int farmers = c.extraFarmers;
        var plan = g.foodPlan();
        int promised = g.foodAfter(plan);
        eq("sprawdzanie niczego nie zmienia", farmers, c.extraFarmers);
        g.balanceFood(plan);
        eq("obietnica zgadza się z wynikiem", promised, g.budget().food());
        for (int i = 0; i < 6; i++) g.addUnit(spearmen(c));
        yes("za dużo wojska: plan przyznaje, że nie wystarczy", g.foodAfter(g.foodPlan()) < 0);
    }

    private static void autoFood() {
        Game g = new Game(C, Plane.ARCANUS, grass(), 1);
        City c = city(g, "High Men", 8000), d = new City("Drugie", C.races.get("Klackons"), new Pos(18, 8), false, 6000);
        g.addCity(d);
        List<Unit> army = new java.util.ArrayList<>();
        for (int i = 0; i < 4; i++) army.add(spearmen(c));
        army.forEach(g::addUnit);
        c.extraFarmers = 3;
        g.autoBalance();
        eq("wyłączony niczego nie zmienia", 3, c.extraFarmers);
        g.autoFood = true;
        g.autoBalance();
        eq("dokładnie zero nadwyżki", 0, g.budget().food());
        eq("rolnicy stamtąd, gdzie robotnik robi mniej", 2, c.extraFarmers);
        eq("Klackons robią po 3, więc pracują dalej", 0, d.extraFarmers);
        g.units.remove(army.get(3));
        g.units.remove(army.get(2));
        c.garrison.remove(army.get(3));
        c.garrison.remove(army.get(2));
        g.nextTurn();
        eq("po stracie oddziałów rolnicy wracają do produkcji", 1, c.extraFarmers);
        for (int i = 0; i < 40; i++) {
            if (i % 4 == 0 && g.units.size() < 8) g.addUnit(spearmen(c));
            int units = g.units.size();
            g.nextTurn();
            eq("nikt nie zginął z głodu, tura " + g.turn, units, g.units.size());
            yes("bez zbędnej nadwyżki: " + g.budget().food(), g.budget().food() <= 1 || c.extraFarmers + d.extraFarmers == 0);
        }
    }

    private static void checklist() {
        Game g = new Game(C, Plane.ARCANUS, grass(), 1);
        City c = city(g, "High Men", 4000);
        c.extraFarmers = 1;
        Unit a = spearmen(c), b = spearmen(c);
        g.addUnit(a);
        g.addUnit(b);
        eq("na początku czekają oba", List.of(a, b), g.waiting());
        g.order(a, new Pos(c.pos.x() + 1, c.pos.y()));
        eq("po ruchu czeka drugi", List.of(b), g.waiting());
        g.stay(b);
        eq("„Zostań” to też rozkaz", List.of(), g.waiting());
        g.nextTurn();
        eq("pierwszy doszedł i znów czeka, drugi dalej stoi", List.of(a), g.waiting());
        g.order(b, new Pos(c.pos.x() + 3, c.pos.y()));
        yes("marsz kończy postój", !b.staying && b.target != null);
        g.stay(b);
        yes("„Zostań” przerywa marsz", b.target == null);

        c.scenario = City.Scenario.BRAK;
        c.project = Project.HOUSING;
        eq("Housing do sprawdzenia", List.of(c), g.idleCities());
        g.check(c);
        eq("obejrzane", List.of(), g.idleCities());
        g.nextTurn();
        eq("o Housing przypomina w następnej turze", List.of(c), g.idleCities());
        c.project = Project.TRADE_GOODS;
        eq("zmiana budowy", List.of(c), g.idleCities());
        g.check(c);
        g.nextTurn();
        eq("o Trade Goods nie przypomina drugi raz", List.of(), g.idleCities());
        c.project = Project.SETTLERS;
        eq("budowa jest w porządku", List.of(), g.idleCities());
    }

    public static void main(String[] args) {
        test("Ebony: przykład z artykułu Town", Tests::ebony);
        test("Miasto startowe: podatki, limit handlu, buntownicy", Tests::startingHamlet);
        test("Krasnoludy: minerały podwójne, z gildią potrójne", Tests::dwarves);
        test("Asengard: liczby ze zrzutu oryginału", Tests::asengard);
        test("Lista kontrolna: oddziały bez rozkazu i miasta bez budowy", Tests::checklist);
        test("Czarodziej: punkty, wymagania zdolności, start ze zrzutu", Tests::wizard);
        test("Wielkość lądu zmienia wyspę, a na każdej da się zacząć", Tests::landSize);
        test("Oryginał: Freya, Klackons, Shen-khi, tury 1-8", Tests::shenKhi);
        test("Oryginał: Merlin, Barbarians, Hannover i Norport, tury 1-42", Tests::hannover);
        test("Oryginał: Sss'ra, Gnolls, Creymona i Tiamut, tury 1-45", Tests::creymona);
        test("Wspólne pola: nowa osada zabiera połowę zasobów", Tests::sharedTiles);
        test("Podgląd miejsca pod miasto zgadza się z miastem", Tests::citySite);
        test("Bilans żywności: plan mówi, czy wystarczy", Tests::foodAfter);
        test("Automatyczny bilans żywności", Tests::autoFood);
        test("Podział mocy bez zaokrąglania na korzyść many", Tests::powerShare);
        test("Głód zmniejsza miasto", Tests::starvation);
        test("Wzrost zatrzymuje się na maksimum", Tests::growthStops);
        test("Housing przyspiesza wzrost", Tests::housing);
        test("Miasto bez scenariusza: Housing, a na maksimum Trade Goods", Tests::defaultProject);
        test("Nadwyżka mieszkańców przechodzi dalej, w 1.31 przepada", Tests::growthCarryOver);
        test("Zakup: mnożniki 4, 3 i 2", Tests::buying);
        test("Nadwyżka produkcji przechodzi dalej", Tests::carryOver);
        test("Scenariusz dobudowuje wymagania i pomija niedostępne", Tests::planner);
        test("Scenariusze na mieście bazowym: tury ukończenia i bezpieczeństwo", Tests::baseScenarios);
        test("Osada: rzuty w dzienniku, miasto po 10 domkach", Tests::outpost);
        test("Osadnicy: zabierają tysiąc mieszkańców, idą i zakładają osadę", Tests::settlers);
        test("Mapa zakryta: odkrywają ją miasto i ruch", Tests::exploring);
        test("Miasto odkrywa 21 pól, bez narożników", Tests::citySight);
        test("Nazwy miast z listy rasy, bez powtórzeń", Tests::cityNames);
        test("Brak żywności rozwiązuje najnowszy oddział", Tests::armyStarves);
        test("Poziomy doświadczenia i Warlord", Tests::levels);
        test("Wiadomości i rzuty na początek tury", Tests::turnNews);
        test("Bohaterowie: 35, wartości na poziomach Hero i Demi-God", Tests::heroStats);
        test("Bohaterowie: losowane umiejętności", Tests::heroSkills);
        test("Bohaterowie: szansa na zgłoszenie", Tests::heroChance);
        test("Bohaterowie: kto może przyjść i ile kosztuje", Tests::heroCandidates);
        test("Bohaterowie: zatrudnienie, odmowa, brak złota", Tests::heroHiring);
        test("Bohaterowie: Noble, Sage, Legendary, Armsmaster i żywność", Tests::heroEffects);
        test("Wyspa: spójna, z marginesem, bez rzek donikąd", Tests::islands);
        test("To samo ziarno daje tę samą grę", Tests::repeatable);
        test("200 tur dla każdej rasy bez błędu", Tests::longGames);
        test("Konfiguracja: błąd podaje plik, linię i zakres", Tests::configErrors);
        finish("Logika gry");
    }

    private static WorldMap grass() {
        WorldMap m = new WorldMap(24, 16);
        for (Pos p : m.positions()) m.at(p).terrain = Terrain.GRASSLAND;
        return m;
    }

    private static Unit spearmen(City c) {
        return new Unit("Spearmen", 0, c.race, c.pos);
    }

    private static City city(Game g, String race, int persons, String... buildings) {
        City c = new City("Test", C.races.get(race), new Pos(10, 8), false, persons);
        c.fortress = true;
        c.buildings.addAll(List.of(buildings));
        g.addCity(c);
        return c;
    }

    /** https://masterofmagic.fandom.com/wiki/Town, miasto Ebony. Liczby oczekiwane pochodzą z artykułu. */
    private static void ebony() {
        WorldMap m = grass();
        for (Pos p : m.positions()) m.at(p).terrain = Terrain.DESERT;
        Game g = new Game(C, Plane.ARCANUS, m, 1);
        City c = city(g, "Dark Elves", 20880, "Granary", "Farmers' Market", "Foresters' Guild", "Animists' Guild", "Sawmill",
                "Miners' Guild", "Mechanicians' Guild", "Marketplace", "Bank", "Merchants' Guild", "Shrine", "Temple", "Parthenon",
                "Oracle", "Library", "Sages' Guild", "University", "Alchemists' Guild", "Wizards' Guild");
        c.fortress = false;
        // Druga osada styka się z obszarem Ebony dokładnie na jednym polu.
        City other = new City("Sąsiad", C.races.get("High Men"), new Pos(14, 10), false, 4000);
        other.fortress = true;
        g.addCity(other);
        List<Pos> area = m.catchment(c.pos);
        eq("pola obszaru", 21, area.size());
        Pos shared = area.stream().filter(p -> WorldMap.inCatchment(other.pos, p)).findFirst().orElseThrow();
        eq("pola wspólne", 1L, area.stream().filter(p -> WorldMap.inCatchment(other.pos, p)).count());
        m.at(shared).terrain = Terrain.GRASSLAND;
        m.at(c.pos).terrain = Terrain.GRASSLAND;
        ArrayDeque<Terrain> rest = new ArrayDeque<>();
        for (int i = 0; i < 4; i++) rest.add(Terrain.SHORE);
        for (int i = 0; i < 6; i++) rest.add(Terrain.GRASSLAND);
        for (int i = 0; i < 5; i++) rest.add(Terrain.FOREST);
        for (int i = 0; i < 2; i++) rest.add(Terrain.HILL);
        for (int i = 0; i < 2; i++) rest.add(Terrain.MOUNTAIN);
        List<Pos> order = new java.util.ArrayList<>(area);
        order.sort(java.util.Comparator.comparingInt(p -> p.distance(c.pos)));
        int[] minerals = {0};
        String[] kinds = {"Gems", "Mithril Ore", "Adamantium Ore"};
        for (Pos p : order) {
            if (p.equals(shared) || p.equals(c.pos)) continue;
            m.at(p).terrain = rest.poll();
            if (!m.at(p).terrain.water() && minerals[0] < 3) m.at(p).mineral = kinds[minerals[0]++];
        }
        for (int i = 0; i < 8; i++) g.addUnit(spearmen(c));
        c.extraFarmers = 7;
        c.roadBonus = 100;
        g.taxRate = 2;
        g.religiousRetort = true;
        CityReport r = g.report(c);
        eq("żywność z terenu", 16, r.landFood());
        eq("maksimum ludności", 21, r.maxPopulation());
        eq("buntownicy", 2, r.rebels());
        eq("rolnicy na potrzeby miasta", 5, r.subsistenceFarmers());
        eq("rolnicy", 12, r.farmers());
        eq("robotnicy", 6, r.workers());
        eq("żywność", 32, r.food());
        eq("nadwyżka żywności", 12, r.foodSurplus());
        eq("premia produkcji", 181, r.productionBonus());
        eq("produkcja", 50, r.production());
        eq("podatki", 36, r.taxes());
        eq("złoto z minerałów", 7, r.mineralGold());
        eq("premia złota", 260, r.goldBonus());
        eq("Trade Goods", 25, r.tradeGoods());
        eq("dochód", 179, r.goldIncome());
        eq("moc", 33, r.power());
        eq("badania", 18, r.research());
        eq("wzrost", 40, r.growth());
    }

    /** Gra użytkownika w oryginał, V1.31: docs/porownanie-z-oryginalem.md, trzecia seria. Teren odczytany ze zrzutu miasta. */
    private static void shenKhi() {
        WorldMap m = grass();
        String[] rows = {"-~~F-", "GGHHH", "GFMMF", "~~GFG", "-~~~-"};
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 5; x++) {
                Terrain t = switch (rows[y].charAt(x)) {
                    case '~' -> Terrain.SHORE;
                    case 'F' -> Terrain.FOREST;
                    case 'H' -> Terrain.HILL;
                    case 'M' -> Terrain.MOUNTAIN;
                    default -> Terrain.GRASSLAND;
                };
                m.at(8 + x, 6 + y).terrain = t;
            }
        }
        Game g = new Game(C131, Plane.ARCANUS, m, 1);
        g.wizard = C.wizards.get("Freya");
        g.gold = 125;
        City c = city(g, "Klackons", 4000, "Barracks", "Smithy", "Builders' Hall");
        for (var u : c.race.startingUnits()) g.addUnit(new Unit(u.name(), u.value(), c.race, c.pos));
        c.project = Project.of("Granary");
        eq("produkcja przy 2 rolnikach", 9, g.report(c).production());
        eq("żywność przy 2 rolnikach", 4, g.report(c).food());
        c.extraFarmers = 1;
        CityReport r = g.report(c);
        eq("produkcja przy 3 rolnikach", 6, r.production());
        eq("żywność przy 3 rolnikach", 6, r.food());
        eq("wzrost", 40, r.growth());
        eq("złoto brutto", 4, r.goldIncome());
        eq("utrzymanie", 2, r.upkeep());
        eq("złoto na turę", 1, g.budget().gold());
        eq("żywność na turę", 0, g.budget().food());
        eq("mana na turę", 3, g.manaIncome(g.budget().power()));
        for (int i = 0; i < 6; i++) g.nextTurn();
        eq("złoto w turze 7", 131, g.gold);
        eq("mana w turze 7, bez 50 ze świątyni", 18, g.mana);
        // Oba oddziały zginęły w lochu, więc użytkownik od razu cofnął trzeciego rolnika.
        g.units.clear();
        c.garrison.clear();
        c.extraFarmers = 0;
        eq("dwóch rolników bez nadwyżki", 0, g.budget().food());
        g.nextTurn();
        eq("złoto w turze 8", 133, g.gold);
        yes("Granary stoi w turze 8", c.has("Granary"));
        eq("mieszkańcy", 4280, c.persons);
        c.project = Project.of("Sawmill");
        r = g.report(c);
        eq("wzrost z Granary", 70, r.growth());
        eq("jeden rolnik wystarczy", 1, r.farmers());
        eq("żywność", 4, r.food());
        eq("produkcja", 13, r.production());
        eq("utrzymanie z Granary", 3, r.upkeep());
        eq("złoto na turę w turze 8", 1, g.budget().gold());
        g.nextTurn();
        eq("złoto w turze 9", 134, g.gold);
        eq("mana w turze 9, bez 50 ze świątyni", 24, g.mana);
    }

    /** Gra użytkownika w oryginał: Merlin, Barbarians, tury 1-42. Druga osada ma dwa wspólne pola ze stolicą. */
    private static void hannover() {
        WorldMap m = grass();
        // Norport ma środek w (9,4), Hannover w (10,8).
        String[] rows = {"-~G~--", "FFG~~-", "FFG~G-", "~~~GF-", "-~GFG-", "-~~HFH", "-GFHGH", "-~MF~F", "--~~~-"};
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < 6; x++) {
                m.at(7 + x, 2 + y).terrain = switch (rows[y].charAt(x)) {
                    case '~' -> Terrain.SHORE;
                    case 'F' -> Terrain.FOREST;
                    case 'H' -> Terrain.HILL;
                    case 'M' -> Terrain.MOUNTAIN;
                    default -> Terrain.GRASSLAND;
                };
            }
        }
        Game g = new Game(C131, Plane.ARCANUS, m, 1);
        g.wizard = C.wizards.get("Merlin");
        g.gold = 125;
        City c = city(g, "Barbarians", 4000, "Barracks", "Smithy", "Builders' Hall");
        Pos away = new Pos(11, 8);
        for (var u : c.race.startingUnits()) g.addUnit(new Unit(u.name(), u.value(), c.race, away));
        c.project = Project.of("Granary");
        CityReport r = g.report(c);
        eq("2 rolników: żywność", 4, r.food());
        eq("2 rolników: produkcja", 6, r.production());
        c.extraFarmers = 1;
        r = g.report(c);
        eq("3 rolników: żywność", 6, r.food());
        eq("3 rolników: produkcja", 5, r.production());
        eq("wzrost", 70, r.growth());
        turns(g, 8);
        eq("tura 9: złoto", 133, g.gold);
        eq("tura 9: mana bez 100 ze skarbów", 24, g.mana);
        eq("tura 9: mieszkańcy", 4560, c.persons);
        yes("tura 9: Granary", c.has("Granary"));
        c.project = Project.of("Sawmill");
        r = g.report(c);
        eq("tura 9: wzrost", 100, r.growth());
        eq("tura 9: produkcja", 6, r.production());
        eq("tura 9: utrzymanie", 3, r.upkeep());
        c.progress = 0;
        g.gold += 10;

        turns(g, 5);
        eq("tura 14: nadwyżka ponad 5000 przepada", 5000, c.persons);
        turns(g, 5);
        r = g.report(c);
        eq("tura 19: mieszkańcy", 5500, c.persons);
        eq("tura 19: złoto", 143, g.gold);
        eq("tura 19: buntownicy", 1, r.rebels());
        eq("tura 19: żywność", 8, r.food());
        eq("tura 19: produkcja", 5, r.production());
        eq("tura 19: cena Sawmill", 90, g.buyPrice(c));
        g.buy(c);
        turns(g, 1);
        yes("tura 20: Sawmill", c.has("Sawmill"));
        eq("tura 20: złoto", 53, g.gold);
        eq("tura 20: mieszkańcy", 5600, c.persons);
        c.project = Project.HOUSING;
        eq("tura 20: wzrost z Housing", 140, g.report(c).growth());
        c.project = Project.SETTLERS;
        // W oryginale nadwyżka produkcji przepada.
        c.progress = 0;
        r = g.report(c);
        eq("tura 20: wzrost", 100, r.growth());
        eq("tura 20: produkcja", 6, r.production());
        eq("tura 20: złoto na turę", -2, g.budget().gold());

        turns(g, 4);
        eq("tura 24: złoto", 45, g.gold);
        eq("tura 24: mieszkańcy", 6000, c.persons);
        eq("tura 24: złoto na turę", -1, g.budget().gold());
        eq("tura 24: żywność na turę", 0, g.budget().food());
        turns(g, 4);
        eq("tura 28: osadnicy gotowi", 3, g.units.size());
        eq("tura 28: mieszkańcy", 5360, c.persons);
        eq("tura 28: złoto", 41, g.gold);
        Unit settlers = g.units.get(2);
        g.units.remove(settlers);
        c.garrison.remove(settlers);
        settlers.pos = away;
        g.addUnit(settlers);
        c.project = Project.of("Shrine");
        c.progress = 0;
        eq("tura 28: złoto na turę", -4, g.budget().gold());
        turns(g, 3);
        eq("tura 31: złoto", 29, g.gold);
        turns(g, 1);
        eq("tura 32: złoto", 25, g.gold);
        CityEconomy.Site site = g.economy.site(new Pos(9, 4), c.race, p -> true);
        eq("Surveyor: limit", 15, site.maxPopulation());
        eq("Surveyor: produkcja", 16, site.productionBonus());
        eq("Surveyor: złoto", 10, site.tradeBonus());
        eq("wspólne pola", 2, site.shared().size());
        settlers.pos = new Pos(9, 4);
        City n = g.settle(settlers);

        // Domki są losowe, więc co turę wracają do środka, a przemiana jest ustawiona na turę 38.
        for (int t = 33; t <= 37; t++) {
            n.houses = 5;
            turns(g, 1);
            if (t == 35) eq("tura 35: mieszkańcy", 6000, c.persons);
        }
        n.houses = 12;
        turns(g, 1);
        yes("tura 38: Norport jest miastem", !n.outpost());
        eq("Norport: mieszkańcy po przemianie", 1100, n.persons);
        n.project = Project.HOUSING;
        eq("Norport: Housing przy jednym rolniku", 130, g.report(n).growth());
        n.project = Project.of("Builders' Hall");
        r = g.report(n);
        eq("Norport: wzrost", 90, r.growth());
        eq("Norport: żywność", 2, r.food());
        eq("Norport: produkcja", 1, r.production());
        eq("Norport: złoto", 1, r.goldIncome());
        r = g.report(c);
        eq("tura 38: złoto", 16, g.gold);
        eq("tura 38: mieszkańcy", 6270, c.persons);
        eq("tura 38: wzrost", 90, r.growth());
        eq("tura 38: produkcja", 9, r.production());
        eq("tura 38: złoto stolicy", 5, r.goldIncome());
        eq("tura 38: złoto na turę", 0, g.budget().gold());
        turns(g, 3);
        yes("tura 41: Shrine jeszcze nie", !c.has("Shrine"));
        turns(g, 1);
        yes("tura 42: Shrine", c.has("Shrine"));
        eq("tura 42: mieszkańcy", 6630, c.persons);
        eq("tura 42: Norport", 1460, n.persons);
        c.project = Project.of("Marketplace");
        r = g.report(c);
        eq("tura 42: buntownicy", 0, r.rebels());
        eq("tura 42: produkcja", 12, r.production());
        eq("tura 42: złoto stolicy", 6, r.goldIncome());
        eq("tura 42: moc", 11, r.power());
    }

    /** Gra użytkownika w oryginał, V1.31: docs/porownanie-z-oryginalem.md, piąta seria. Teren odczytany ze zrzutów obu miast. */
    private static void creymona() {
        WorldMap m = grass();
        // Creymona ma środek w (10,8), Tiamut w (10,12).
        String[] rows = {"-~FH-", "~FGF~", "~HHHG", "FMMHF", "~FMF~", "FFRH~", "RRRH~", "GRMR~", "-RRR-"};
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < 5; x++) {
                m.at(8 + x, 6 + y).terrain = switch (rows[y].charAt(x)) {
                    case '~' -> Terrain.SHORE;
                    case 'F' -> Terrain.FOREST;
                    case 'H' -> Terrain.HILL;
                    case 'M' -> Terrain.MOUNTAIN;
                    case 'R' -> Terrain.RIVER;
                    default -> Terrain.GRASSLAND;
                };
            }
        }
        m.at(11, 6).mineral = "Mithril Ore";
        m.at(10, 10).mineral = "Gold Ore";
        m.at(11, 12).mineral = "Mithril Ore";
        m.at(10, 13).mineral = "Silver Ore";
        Game g = new Game(C131, Plane.MYRROR, m, 1);
        g.wizard = C.wizards.get("Sss'ra");
        g.gold = 100;
        City c = city(g, "Gnolls", 4000, "Barracks", "Smithy", "Builders' Hall");
        Pos away = new Pos(11, 8);
        for (var u : c.race.startingUnits()) g.addUnit(new Unit(u.name(), u.value(), c.race, away));
        c.extraFarmers = 1;
        c.project = Project.HOUSING;
        eq("tura 1: wzrost z Housing", 40, g.report(c).growth());
        c.project = Project.of("Granary");
        CityReport r = g.report(c);
        eq("tura 1: wzrost", 30, r.growth());
        eq("tura 1: żywność", 6, r.food());
        eq("tura 1: produkcja", 6, r.production());
        eq("tura 1: złoto stolicy", 7, r.goldIncome());
        eq("tura 1: moc", 14, r.power());
        eq("tura 1: mana na turę", 5, g.manaIncome(g.budget().power()));
        eq("tura 1: złoto na turę", 4, g.budget().gold());
        turns(g, 6);
        eq("tura 7: złoto", 124, g.gold);
        turns(g, 1);
        yes("tura 8: Granary", c.has("Granary"));
        eq("tura 8: mieszkańcy", 4210, c.persons);
        eq("tura 8: złoto", 128, g.gold);
        eq("tura 8: mana bez 50 z jaskini", 35, g.mana);
        c.extraFarmers = 1;
        c.project = Project.SETTLERS;
        c.progress = 0;
        r = g.report(c);
        eq("tura 8: wzrost", 60, r.growth());
        eq("tura 8: żywność", 6, r.food());
        eq("tura 8: produkcja", 7, r.production());
        eq("tura 8: złoto na turę", 3, g.budget().gold());
        turns(g, 8);
        eq("tura 16: mieszkańcy", 4690, c.persons);
        eq("tura 16: oddziały", 2, g.units.size());
        turns(g, 1);
        eq("tura 17: osadnicy gotowi", 3, g.units.size());
        eq("tura 17: mieszkańcy", 3750, c.persons);
        eq("tura 17: złoto", 155, g.gold);
        Unit settlers = g.units.get(2);
        g.units.remove(settlers);
        c.garrison.remove(settlers);
        settlers.pos = away;
        g.addUnit(settlers);
        c.project = Project.of("Sawmill");
        c.progress = 0;
        r = g.report(c);
        eq("tura 17: wzrost", 60, r.growth());
        eq("tura 17: produkcja", 4, r.production());
        eq("tura 17: złoto na turę", 0, g.budget().gold());
        eq("tura 17: żywność na turę", 0, g.budget().food());
        turns(g, 4);
        eq("tura 21: złoto", 155, g.gold);
        CityEconomy.Site site = g.economy.site(new Pos(10, 12), c.race, p -> true);
        eq("Surveyor: limit", 23, site.maxPopulation());
        eq("Surveyor: produkcja", 21, site.productionBonus());
        eq("Surveyor: złoto", 20, site.tradeBonus());
        eq("wspólne pola", 3, site.shared().size());
        settlers.pos = new Pos(10, 12);
        City n = g.settle(settlers);

        // Osada od razu zabiera połowę wspólnych pól: bez tego w turze 25 byłoby 4170 mieszkańców i 166 złota.
        for (int t = 22; t <= 24; t++) {
            n.houses = 5;
            turns(g, 1);
            if (t == 22) eq("tura 22: mieszkańcy", 4000, c.persons);
        }
        n.houses = 12;
        turns(g, 1);
        yes("tura 25: Tiamut jest miastem", !n.outpost());
        eq("tura 25: mieszkańcy Tiamut", 1110, n.persons);
        eq("tura 25: mieszkańcy stolicy", 4150, c.persons);
        eq("tura 25: złoto", 158, g.gold);
        n.project = Project.HOUSING;
        eq("Tiamut: wzrost z Housing", 150, g.report(n).growth());
        n.project = Project.of("Builders' Hall");
        r = g.report(n);
        eq("Tiamut: wzrost", 100, r.growth());
        eq("Tiamut: żywność", 2, r.food());
        eq("Tiamut: produkcja", 1, r.production());
        eq("Tiamut: złoto", 4, r.goldIncome());
        eq("Tiamut: moc", 1, r.power());
        r = g.report(c);
        eq("tura 25: wzrost", 50, r.growth());
        eq("tura 25: produkcja", 7, r.production());
        eq("tura 25: złoto stolicy", 5, r.goldIncome());
        eq("tura 25: złoto na turę", 5, g.budget().gold());
        eq("tura 25: postęp Sawmill", 41, c.progress);
        eq("tura 25: cena Sawmill", 118, g.buyPrice(c));
        g.buy(c);
        turns(g, 1);
        yes("tura 26: Sawmill", c.has("Sawmill"));
        eq("tura 26: złoto", 45, g.gold);
        c.project = Project.of("Marketplace");
        c.progress = 0;
        eq("tura 26: produkcja", 8, g.report(c).production());
        eq("tura 26: złoto na turę", 3, g.budget().gold());

        turns(g, 7);
        eq("tura 33: złoto", 66, g.gold);
        eq("tura 33: mieszkańcy", 4550, c.persons);
        eq("tura 33: Tiamut", 1910, n.persons);
        turns(g, 1);
        eq("tura 34: Tiamut, nadwyżka ponad 2000 przepada", 2000, n.persons);
        r = g.report(n);
        eq("Tiamut, 2 tysiące: produkcja", 3, r.production());
        eq("Tiamut, 2 tysiące: złoto", 5, r.goldIncome());
        turns(g, 5);
        yes("tura 39: Marketplace", c.has("Marketplace"));
        eq("tura 39: mieszkańcy", 4850, c.persons);
        c.project = Project.of("Farmers' Market");
        c.progress = 0;
        eq("tura 39: złoto stolicy", 7, g.report(c).goldIncome());
        turns(g, 3);
        eq("tura 42: złoto", 104, g.gold);
        eq("tura 42: mieszkańcy", 5000, c.persons);
        r = g.report(c);
        eq("tura 42: buntownicy bez garnizonu", 1, r.rebels());
        eq("tura 42: żywność", 8, r.food());
        for (Unit u : g.units) {
            u.pos = c.pos;
            c.garrison.add(u);
        }
        r = g.report(c);
        eq("tura 42: buntownicy z dwoma oddziałami", 0, r.rebels());
        eq("tura 42: produkcja", 10, r.production());
        eq("tura 42: złoto stolicy", 9, r.goldIncome());
        turns(g, 2);
        eq("tura 44: złoto", 118, g.gold);
        eq("tura 44: mieszkańcy", 5100, c.persons);
        eq("tura 44: Tiamut", 3000, n.persons);
        r = g.report(n);
        eq("Tiamut, 3 tysiące: wzrost", 90, r.growth());
        eq("Tiamut, 3 tysiące: żywność", 4, r.food());
        eq("Tiamut, 3 tysiące: produkcja", 3, r.production());
        eq("Tiamut, 3 tysiące: złoto", 6, r.goldIncome());
        eq("Tiamut, 3 tysiące: postęp Builders' Hall", 39, n.progress);
        eq("tura 44: złoto na turę", 9, g.budget().gold());
        eq("tura 44: cena Farmers' Market", 112, g.buyPrice(c));
        g.buy(c);
        c.extraFarmers--;
        eq("tura 44: złoto na turę bez trzeciego rolnika", 8, g.budget().gold());
        turns(g, 1);
        yes("tura 45: Farmers' Market", c.has("Farmers' Market"));
        eq("tura 45: złoto", 14, g.gold);
        eq("tura 45: mieszkańcy", 5150, c.persons);
        eq("tura 45: mana bez 50 z jaskini", 220, g.mana);
        c.project = Project.of("Library");
        c.progress = 0;
        c.extraFarmers = 1;
        r = g.report(c);
        eq("tura 45: rolnicy", 1, r.farmers());
        eq("tura 45: wzrost", 90, r.growth());
        eq("tura 45: żywność", 7, r.food());
        eq("tura 45: produkcja", 15, r.production());
        eq("tura 45: złoto na turę", 6, g.budget().gold());
        eq("tura 45: żywność na turę", 1, g.budget().food());
    }

    private static void turns(Game g, int n) {
        for (int i = 0; i < n; i++) g.nextTurn();
    }

    /** Obszary miast w odległości 4 mają 3 wspólne pola. Minerały: https://masterofmagic.fandom.com/wiki/Adamantium_Ore#Shared_Tiles i Mithril_Ore. */
    private static void sharedTiles() {
        WorldMap m = grass();
        m.at(12, 7).mineral = "Adamantium Ore";
        m.at(12, 8).mineral = "Mithril Ore";
        m.at(12, 9).mineral = "Gold Ore";
        for (int y = 7; y <= 9; y++) m.at(12, y).terrain = Terrain.HILL;
        Game g = new Game(C, Plane.ARCANUS, m, 1);
        City c = city(g, "High Men", 8000);
        c.fortress = false;
        CityReport before = g.report(c);
        eq("moc przed osadą", 3, before.power());
        eq("złoto przed osadą", 3, before.mineralGold());
        eq("produkcja przed osadą", 9, before.productionBonus());
        eq("żywność przed osadą", 28, before.landFood());
        City outpost = new City("Osada", c.race, new Pos(14, 8), false, 0);
        outpost.houses = 3;
        g.addCity(outpost);
        CityReport after = g.report(c);
        eq("adamantium daje 1, a mithril nic", 1, after.power());
        eq("złoto po osadzie", 1, after.mineralGold());
        eq("produkcja po osadzie", 3, after.productionBonus());
        eq("żywność po osadzie", 27, after.landFood());
    }

    private static void citySite() {
        WorldMap m = grass();
        m.at(14, 8).terrain = Terrain.RIVER;
        m.at(14, 7).terrain = Terrain.SHORE;
        m.at(12, 8).mineral = "Gold Ore";
        m.at(15, 9).mineral = "Gems";
        m.at(15, 9).terrain = Terrain.HILL;
        for (int x = 13; x <= 16; x++) m.at(x, 10).terrain = Terrain.DESERT;
        m.at(16, 8).terrain = Terrain.DESERT;
        for (int x = 13; x <= 15; x++) m.at(x, 6).terrain = Terrain.OCEAN;
        Game g = new Game(C, Plane.ARCANUS, m, 1);
        City old = city(g, "High Men", 8000);
        Pos p = new Pos(14, 8);
        var site = g.economy.site(p, C.races.get("Dwarves"), any -> true);
        eq("wspólne pola", 3, site.shared().size());
        eq("sąsiad", List.of(old.name), site.neighbours());
        eq("premia rzeki i brzegu", 30, site.tradeBonus());
        City c = new City("Nowe", C.races.get("Dwarves"), p, false, 10000);
        g.addCity(c);
        CityReport r = g.report(c);
        eq("ludność", r.maxPopulation(), site.maxPopulation());
        eq("produkcja", r.productionBonus(), site.productionBonus());
        eq("złoto z minerałów", r.mineralGold(), site.mineralGold());
        var partly = g.economy.site(new Pos(20, 8), c.race, q -> q.x() <= 20);
        eq("nieodkryte pola się nie liczą", 8, partly.unknown());
        eq("żywność z 13 pól", 19, partly.maxPopulation());
        Game fog = new Game(C, Plane.ARCANUS, grass(), 1);
        Pos far = new Pos(10, 8);
        Unit settlers = new Unit(Unit.SETTLERS, 1, C.races.get("High Men"), far);
        fog.addUnit(settlers);
        eq("osadnicy widzą 9 pól", 13, fog.economy.site(far, settlers.race, fog::explored).maxPopulation());
        int promised = fog.economy.site(far, settlers.race, any -> true).outpostGrowthChance();
        City founded = fog.settle(settlers);
        eq("szansa wzrostu jak w podglądzie", promised, fog.economy.outpostGrowthChance(founded));
        eq("nowa osada nie ma jeszcze zmiany", null, founded.housesChange);
        eq("osada odkrywa cały obszar", 0, fog.economy.site(far, founded.race, fog::explored).unknown());
        eq("limit osady z 21 pól", 25, fog.report(founded).maxPopulation());
        yes("nieznane miasto bez nazwy", !g.economy.settleObstacle(new Pos(16, 8), q -> false).contains("Nowe"));
    }

    private static void startingHamlet() {
        WorldMap m = grass();
        m.at(10, 8).terrain = Terrain.RIVER;
        m.at(10, 7).terrain = Terrain.SHORE;
        Game g = new Game(C, Plane.ARCANUS, m, 1);
        City c = city(g, "High Men", 4000);
        eq("limit premii handlowej 3% na tysiąc", 12, g.report(c).goldBonus());
        c.persons = 10000;
        eq("pełna premia rzeki i brzegu", 30, g.report(c).goldBonus());
        g.taxRate = 1.5;
        eq("buntownicy przy 30%", 3, g.report(c).rebels());
        eq("podatki od 7 mieszkańców", 10, g.report(c).taxes());
        g.addUnit(spearmen(c));
        eq("jeden oddział nie uspokaja", 3, g.report(c).rebels());
        g.addUnit(spearmen(c));
        eq("dwa oddziały uspokajają jednego", 2, g.report(c).rebels());
        eq("moc twierdzy", 11, g.report(c).power());
    }

    private static void dwarves() {
        WorldMap m = grass();
        m.at(11, 8).mineral = "Gold Ore";
        m.at(9, 8).mineral = "Mithril Ore";
        Game g = new Game(C, Plane.ARCANUS, m, 1);
        City c = city(g, "Dwarves", 4000);
        eq("Gold Ore", 6, g.report(c).mineralGold());
        eq("Mithril i twierdza", 2 + 11, g.report(c).power());
        c.buildings.add("Miners' Guild");
        eq("Gold Ore z gildią", 9, g.report(c).mineralGold());
        eq("Mithril z gildią", 3 + 11, g.report(c).power());
    }

    private static void starvation() {
        WorldMap m = grass();
        for (Pos p : m.positions()) m.at(p).terrain = Terrain.DESERT;
        Game g = new Game(C, Plane.ARCANUS, m, 1);
        City c = city(g, "High Men", 4000);
        g.taxRate = 0;
        // 4 rolników zbiera 8, z tego teren nie daje nic, więc zostaje połowa: 4.
        eq("czterech rolników ledwo wystarcza", 0, g.report(c).foodSurplus());
        g.taxRate = 3;
        eq("trzech buntowników, jeden rolnik daje 1", -3, g.report(c).foodSurplus());
        eq("ubytek", -150, g.report(c).growth());
        g.nextTurn();
        eq("mieszkańcy po turze", 3850, c.persons);
    }

    private static void growthStops() {
        Game g = new Game(C, Plane.ARCANUS, grass(), 1);
        City c = city(g, "Barbarians", 25000);
        eq("żywność z terenu ponad 25", 31, g.report(c).landFood());
        eq("maksimum", 25, g.report(c).maxPopulation());
        eq("wzrost na maksimum", 0, g.report(c).growth());
        c.persons = 24000;
        // Podstawa ceil((31 − 24) / 2) = 4 i premia barbarzyńców 2.
        eq("wzrost liczy żywność bez limitu 25", 60, g.report(c).growth());
        c.persons = 24990;
        g.nextTurn();
        eq("najwyżej 25 tysięcy", 25000, c.persons);
    }

    private static void housing() {
        Game g = new Game(C, Plane.ARCANUS, grass(), 1);
        g.taxRate = 0;
        City c = city(g, "High Men", 4000, "Builders' Hall", "Sawmill");
        eq("zwykły wzrost", 140, g.report(c).growth());
        c.project = Project.HOUSING;
        // 2 robotników z 4 mieszkańców: 50% + 15% + 10%.
        eq("robotnicy", 2, g.report(c).workers());
        eq("wzrost z Housing", 240, g.report(c).growth());
    }

    private static void defaultProject() {
        Game g = new Game(C, Plane.ARCANUS, grass(), 1);
        City c = city(g, "High Men", 4000);
        c.project = Project.of("Barracks");
        c.progress = 29;
        g.nextTurn();
        eq("po budowie bez scenariusza", Project.HOUSING, c.project);
        g.choose(c, Project.TRADE_GOODS);
        turns(g, 2);
        eq("Trade Goods wybrane przez gracza zostaje", Project.TRADE_GOODS, c.project);
        g.setScenario(c, City.Scenario.PRODUKTYWNOSC);
        eq("scenariusz zaczyna budowę", Project.Kind.BUILDING, c.project.kind());
        c.progress = 0;
        g.setScenario(c, City.Scenario.BRAK);
        eq("bez scenariusza znowu Housing", Project.HOUSING, c.project);
        g.setScenario(c, City.Scenario.PRODUKTYWNOSC);
        eq("scenariusz zastępuje Housing", Project.Kind.BUILDING, c.project.kind());
        g.choose(c, Project.HOUSING);
        c.persons = 24990;
        g.nextTurn();
        eq("na maksimum", Project.TRADE_GOODS, c.project);
    }

    private static void growthCarryOver() {
        for (GameConfig config : List.of(C, C131)) {
            Game g = new Game(config, Plane.ARCANUS, grass(), 1);
            City c = city(g, "High Men", 4950);
            c.project = Project.of("Builders' Hall");
            int growth = g.report(c).growth();
            yes("przekroczy tysiąc", growth > 50);
            g.nextTurn();
            eq("mieszkańcy", config == C ? 4950 + growth : 5000, c.persons);
        }
    }

    private static void buying() {
        Game g = new Game(C, Plane.ARCANUS, grass(), 1);
        City c = city(g, "High Men", 4000);
        c.project = Project.of("Builders' Hall");
        eq("od zera ×4", 240, g.buyPrice(c));
        c.progress = 10;
        eq("poniżej 1/3 ×3", 150, g.buyPrice(c));
        c.progress = 20;
        eq("od 1/3 ×2", 80, g.buyPrice(c));
        c.progress = 58;
        eq("skończy się samo", -1, g.buyPrice(c));
        c.progress = 20;
        g.gold = 100;
        g.buy(c);
        eq("złoto po zakupie", 20, g.gold);
        g.nextTurn();
        yes("budynek stoi po turze", c.has("Builders' Hall"));
    }

    private static void carryOver() {
        Game g = new Game(C, Plane.ARCANUS, grass(), 1);
        City c = city(g, "High Men", 4000, "Barracks");
        c.project = Project.of("Smithy");
        c.queue.add(Project.of("Armory"));
        c.progress = 38;
        int production = g.report(c).production();
        g.nextTurn();
        eq("następna budowa", Project.of("Armory"), c.project);
        eq("nadwyżka", 38 + production - 40, c.progress);
    }

    /** docs/porownanie-z-oryginalem.md. Zrzut nie pozwala policzyć lasów, przyjęto pięć. */
    private static void asengard() {
        WorldMap m = grass();
        for (Pos p : List.of(new Pos(8, 7), new Pos(8, 8), new Pos(9, 9), new Pos(10, 9), new Pos(9, 10), new Pos(9, 6))) m.at(p).terrain = Terrain.SHORE;
        for (Pos p : List.of(new Pos(11, 7), new Pos(11, 8), new Pos(12, 7), new Pos(12, 9), new Pos(11, 9))) m.at(p).terrain = Terrain.FOREST;
        m.at(12, 8).terrain = Terrain.HILL;
        m.at(11, 6).terrain = Terrain.MOUNTAIN;
        m.at(11, 6).mineral = "Mithril Ore";
        m.at(12, 9).mineral = "Wild Game";
        Game g = new Game(C, Plane.MYRROR, m, 1);
        g.taxRate = 1;
        City c = city(g, "Dwarves", 4240, "Barracks", "Smithy", "Builders' Hall");
        c.fortress = false;
        c.extraFarmers = 1;
        c.project = Project.of("Granary");
        CityReport r = g.report(c);
        eq("żywność", 6, r.food());
        eq("produkcja", 8, r.production());
        eq("złoto", 8, r.goldIncome());
        eq("utrzymanie", 2, r.upkeep());
        eq("moc", 2, r.power());
        eq("wzrost", 60, r.growth());
    }

    private static void powerShare() {
        Game g = new Game(C, Plane.ARCANUS, grass(), 1);
        eq("10 jak w oryginale", new Game.PowerShare(3, 4, 3), g.share(10));
        eq("12 jak w oryginale", new Game.PowerShare(4, 4, 4), g.share(12));
        for (int power = 0; power < 400; power++) {
            var s = g.share(power);
            eq("suma " + power, power, s.mana() + s.research() + s.skill());
        }
        eq("ujemna moc", new Game.PowerShare(0, 0, 0), g.share(-3));
    }

    /** docs/scenariusz-bazowy.md: 11 Grassland, 4 Forest, 2 Hill, 2 Mountain, 2 Shore, High Men od 1000 mieszkańców. */
    private static void baseScenarios() {
        var expected = Map.of(City.Scenario.PRODUKTYWNOSC, 133, City.Scenario.ZROWNOWAZONY, 146, City.Scenario.BEZPIECZENSTWO, 151);
        for (var e : expected.entrySet()) {
            WorldMap m = grass();
            for (Pos p : List.of(new Pos(9, 7), new Pos(11, 7), new Pos(8, 8), new Pos(12, 8))) m.at(p).terrain = Terrain.FOREST;
            for (Pos p : List.of(new Pos(9, 10), new Pos(10, 10))) m.at(p).terrain = Terrain.HILL;
            for (Pos p : List.of(new Pos(9, 6), new Pos(10, 6))) m.at(p).terrain = Terrain.MOUNTAIN;
            for (Pos p : List.of(new Pos(11, 9), new Pos(12, 9))) m.at(p).terrain = Terrain.SHORE;
            Game g = new Game(C, Plane.ARCANUS, m, 1);
            g.taxRate = 1;
            City c = city(g, "High Men", 1000);
            c.fortress = false;
            g.setScenario(c, e.getKey());
            int done = 0;
            for (int t = 1; t <= 400; t++) {
                CityReport r = g.report(c);
                yes(e.getKey() + ": głód w turze " + t, r.foodSurplus() >= 0);
                if (e.getKey() == City.Scenario.BEZPIECZENSTWO) yes("dopłata w turze " + t, r.netGold() + r.foodSurplus() / 2 >= 0);
                g.nextTurn();
                if (done == 0 && c.buildings.size() == 17) done = t;
            }
            eq(e.getKey() + ": komplet", e.getValue(), done);
            eq(e.getKey() + ": na końcu", Project.TRADE_GOODS, c.project);
        }
    }

    private static void planner() {
        WorldMap m = grass();
        Game g = new Game(C, Plane.ARCANUS, m, 1);
        City c = city(g, "Dwarves", 4000);
        eq("łańcuch", List.of("Smithy", "Marketplace", "Builders' Hall", "Granary", "Farmers' Market"),
                g.planner.chain(c, "Farmers' Market"));
        eq("krasnoludy nie mają University", null, g.planner.chain(c, "University"));
        c.scenario = City.Scenario.MILITARNY;
        eq("początek", "Builders' Hall", g.planner.next(c));
        c.buildings.add("Builders' Hall");
        eq("bez gór gildia jest pominięta", "Smithy", g.planner.next(c));
        m.at(11, 8).terrain = Terrain.HILL;
        eq("wzgórze przywraca gildię", "Miners' Guild", g.planner.next(c));
        for (var race : C.races.values()) {
            for (String b : C.buildings.keySet()) {
                City x = new City("x", race, new Pos(10, 8), false, 4000);
                List<String> chain = g.planner.chain(x, b);
                if (chain == null) continue;
                for (String step : chain) {
                    eq(race.name() + ": " + step, null, g.planner.cannotStart(x, step));
                    x.buildings.add(step);
                }
            }
        }
    }

    private static void outpost() {
        Game g = new Game(C, Plane.ARCANUS, grass(), 5);
        city(g, "High Men", 4000);
        City o = new City("Osada", C.races.get("Halflings"), new Pos(3, 3), false, 0);
        o.houses = 3;
        g.addCity(o);
        // 21 pól łąki to 31 żywności, a rasa dodaje 15%.
        eq("szansa wzrostu", 46, g.economy.outpostGrowthChance(o));
        for (int i = 0; i < 100 && o.outpost() && g.cities.contains(o); i++) {
            int before = o.houses, from = g.journal.entries().size();
            g.nextTurn();
            int change = 0;
            var rolls = g.journal.entries().subList(from, g.journal.entries().size()).stream()
                    .filter(e -> e.kind() == jmom.core.Journal.Kind.RZUT).toList();
            for (var e : rolls) {
                if (e.text().equals("O ile domków rośnie")) change += Integer.parseInt(e.result());
                if (e.text().equals("O ile domków maleje")) change -= Integer.parseInt(e.result());
            }
            yes("co turę co najmniej dwa rzuty", rolls.size() >= 2);
            if (o.outpost()) eq("domki zgodne z dziennikiem", before + change, o.houses);
            eq("zmiana pokazywana w panelu", change, o.housesChange);
        }
        yes("osada skończyła jako miasto albo wymarła", !o.outpost());
        if (g.cities.contains(o)) eq("nowe miasto: 1000 i wzrost dla wielkości 0", 1160, o.persons);
    }

    private static void settlers() {
        Game g = new Game(C, Plane.ARCANUS, grass(), 1);
        City c = city(g, "High Men", 4000);
        c.project = Project.SETTLERS;
        c.progress = 60;
        g.nextTurn();
        eq("oddziały osadników", 1, g.units.size());
        yes("miasto straciło tysiąc", c.persons < 4000);
        Unit s = g.units.get(0);
        eq("są w garnizonie", List.of(s), c.garrison);
        City trolls = new City("Trolle", C.races.get("Trolls"), new Pos(3, 3), false, 4000);
        eq("cena osadników zależy od rasy", 180, g.cost(trolls, Project.SETTLERS));
        eq("utrzymanie osadników trolli", 4, trolls.race.settlersUpkeep());
        yes("za blisko stolicy", g.economy.settleObstacle(s.pos) != null);
        g.order(s, new Pos(14, 8));
        eq("pierwszy krok od razu", new Pos(11, 8), s.pos);
        for (int i = 0; i < 3; i++) g.nextTurn();
        eq("na miejscu po trzech turach", new Pos(14, 8), s.pos);
        City o = g.settle(s);
        eq("domki", 3, o.houses);
        eq("osadnicy zniknęli", 0, g.units.size());
    }

    private static long seen(Game g) {
        return g.map.positions().stream().filter(g::explored).count();
    }

    private static void exploring() {
        WorldMap m = grass();
        Game g = new Game(C, Plane.ARCANUS, m, 1);
        City c = city(g, "High Men", 4000);
        eq("miasto widzi 5 × 5 bez narożników", 21L, seen(g));
        c.extraFarmers = 1;
        Unit u = spearmen(c);
        g.addUnit(u);
        // Ściana wody, której gracz jeszcze nie widzi, z przejściem na dole.
        for (int y = 0; y < 15; y++) m.at(14, y).terrain = Terrain.OCEAN;
        g.order(u, new Pos(18, 8));
        eq("krok od razu", new Pos(11, 8), u.pos);
        eq("garnizon wyszedł", 0, c.garrison.size());
        eq("krok w głąb znanego terenu nic nie odkrywa", 21L, seen(g));
        g.order(u, new Pos(18, 8));
        eq("drugi raz w tej samej turze nie idzie", new Pos(11, 8), u.pos);
        int asked = 0;
        for (int i = 0; i < 60 && !u.pos.equals(new Pos(18, 8)); i++) {
            g.nextTurn();
            yes("nie wchodzi do wody", !m.at(u.pos).terrain.water());
            if (g.halts.isEmpty()) continue;
            eq("pyta o właściwy cel", new Pos(18, 8), g.halts.get(0).target());
            yes("pyta dopiero przy dużym objeździe", g.halts.get(0).now() > g.halts.get(0).planned() + C.army.detourLimit());
            Pos before = u.pos;
            g.nextTurn();
            eq("bez rozkazu stoi", before, u.pos);
            g.order(u, new Pos(18, 8));
            asked++;
        }
        yes("zapytał przed objazdem", asked > 0);
        eq("obchodzi przeszkodę", new Pos(18, 8), u.pos);

        // Ta sama ściana bez przejścia: oddział dowiaduje się o tym po drodze i przerywa marsz.
        WorldMap closed = grass();
        for (int y = 0; y < closed.height; y++) closed.at(14, y).terrain = Terrain.OCEAN;
        Game h = new Game(C, Plane.ARCANUS, closed, 1);
        City d = city(h, "High Men", 4000);
        d.extraFarmers = 1;
        Unit v = spearmen(d);
        h.addUnit(v);
        h.order(v, new Pos(18, 8));
        for (int i = 0; i < 60 && v.target != null; i++) h.nextTurn();
        eq("rezygnuje, gdy drogi nie ma", null, v.target);
        yes("został po swojej stronie", v.pos.x() < 14 && h.units.contains(v));
    }

    /** Zrzut użytkownika z oryginału, 2026-12-27: ten sam kształt co obszar miasta. */
    private static void citySight() {
        Game g = new Game(C, Plane.ARCANUS, grass(), 1);
        City c = city(g, "High Men", 4000);
        for (Pos p : g.map.positions()) eq(p.toString(), WorldMap.inCatchment(c.pos, p), g.explored(p));
    }

    private static void cityNames() {
        Game g = new Game(C, Plane.MYRROR, "Dwarves", 3);
        for (City c : g.cities) yes(c.name, C.cityNames.get(c.race.name()).contains(c.name));
        eq("bez powtórzeń", g.cities.size(), (int) g.cities.stream().map(c -> c.name).distinct().count());
        eq("na starcie dwa oddziały w stolicy", 2, g.cities.get(0).garrison.size());
    }

    private static Game heroGame() {
        Game g = new Game(C, Plane.ARCANUS, "High Men", 5);
        g.gold = 10000;
        return g;
    }

    private static Hero hero(Game g, String name) {
        return g.heroes.stream().filter(h -> h.type.name().startsWith(name + " the ")).findFirst().orElseThrow();
    }

    private static Unit hired(Game g, String name) {
        g.offer = hero(g, name);
        return g.hire();
    }

    /** Wartości z List of Heroes, na ostatnim poziomie z Hero Compendium. Umiejętność działa już na pierwszym poziomie. */
    private static void heroStats() {
        eq("liczba bohaterów", 35, C.heroes.size());
        Object[][] table = {
            // imię, poziom 1: wręcz, dystans, obrona, odporność, życie; Demi-God: to samo i trafienie
            {"Brax", List.of(5, 0, 4, 10, 11), List.of(13, 0, 8, 18, 27, 60)},
            {"Gunther", List.of(6, 0, 3, 6, 9), List.of(22, 0, 7, 14, 17, 60)},
            {"Shuri", List.of(5, 4, 3, 6, 7), List.of(13, 12, 7, 14, 15, 100)},
            {"Theria", List.of(5, 0, 6, 6, 7), List.of(13, 0, 18, 14, 15, 60)},
            {"Taki", List.of(6, 0, 6, 6, 6), List.of(14, 0, 22, 14, 14, 60)},
            {"Malleus", List.of(1, 9, 5, 10, 5), List.of(9, 25, 9, 18, 13, 60)},
            {"Warrax", List.of(8, 9, 5, 9, 9), List.of(16, 25, 9, 17, 25, 60)},
            {"Mortu", List.of(10, 0, 5, 6, 11), List.of(26, 0, 9, 14, 27, 100)},
            {"Roland", List.of(10, 0, 5, 6, 8), List.of(30, 0, 9, 14, 16, 60)}};
        for (Object[] row : table) {
            Hero h = new Hero(C.heroes.values().stream().filter(t -> t.name().startsWith(row[0] + " the ")).findFirst().orElseThrow());
            Hero.Stats a = h.stats(0, C.heroLevels.get(0), C.combat.hit()), b = h.stats(8, C.heroLevels.get(8), C.combat.hit());
            eq(row[0] + " Hero", row[1], List.of(a.melee(), a.ranged(), a.defense(), a.resist(), a.hits()));
            eq(row[0] + " Demi-God", row[2], List.of(b.melee(), b.ranged(), b.defense(), b.resist(), b.hits(), b.hit()));
        }
        Hero ravashack = new Hero(C.heroes.get("Ravashack the Necromancer"));
        eq("mana na poziomach 1 i 9", List.of(12, 112), List.of(ravashack.stats(0, C.heroLevels.get(0), 30).mana(), ravashack.stats(8, C.heroLevels.get(8), 30).mana()));
        eq("tylko Torin nie przychodzi sam", List.of("Torin the Chosen"), C.heroes.values().stream().filter(t -> !t.forHire()).map(HeroType::name).toList());
    }

    private static void heroSkills() {
        eq("listy umiejętności", List.of(14, 10, 7), java.util.Arrays.stream(HeroSkill.Pool.values()).map(p -> p.skills().size()).toList());
        for (long seed = 1; seed <= 40; seed++) {
            for (Hero h : new Game(C, Plane.ARCANUS, "High Men", seed).heroes) {
                int before = h.type.skills().values().stream().mapToInt(Integer::intValue).sum(), after = 0;
                for (var e : h.skills().entrySet()) {
                    after += e.getValue();
                    yes(h.type.name() + " " + e, e.getValue() <= e.getKey().limit);
                    if (h.drawn(e.getKey())) yes(h.type.name() + " losuje ze swojej listy", h.type.pool().skills().contains(e.getKey()));
                }
                eq(h.type.name() + " liczba wylosowanych", h.type.picks(), after - before);
            }
        }
        var first = new Game(C, Plane.ARCANUS, "High Men", 7).heroes.stream().map(Hero::skills).toList();
        eq("to samo ziarno, te same umiejętności", first, new Game(C, Plane.ARCANUS, "High Men", 7).heroes.stream().map(Hero::skills).toList());
    }

    /** Tabela z artykułu Hero, w dziesiątych częściach procentu, a potem mnożniki trudności z F-5. */
    private static void heroChance() {
        Game g = heroGame();
        int[] fames = {0, 25, 50, 75, 100, 125, 150, 175, 400};
        int[][] table = {{30, 40, 50, 60, 70, 80, 90, 100, 100}, {10, 20, 20, 30, 30, 40, 40, 50, 90}, {10, 10, 10, 20, 20, 20, 30, 30, 60}, {0, 10, 10, 10, 10, 20, 20, 20, 40}};
        int[] own = {0, 1, 3, 5};
        List<String> names = List.of("Brax", "Rakir", "Valana", "Gunther", "Greyfairer", "Marcus");
        for (int row = 0; row < own.length; row++) {
            while (g.hired().size() < own[row]) hired(g, names.get(g.hired().size()));
            for (int i = 0; i < fames.length; i++) {
                g.baseFame = fames[i];
                eq("bohaterów " + own[row] + ", chwała " + fames[i], table[row][i], g.offerChance());
            }
        }
        hired(g, names.get(5));
        eq("przy sześciu nikt nie przychodzi", 0, g.offerChance());
        Game h = heroGame();
        h.difficulty = "Normal";
        eq("Normal", 15, h.offerChance());
        h.difficulty = "Intro";
        eq("Intro", 60, h.offerChance());
        h.wizard = new Wizard("Sławny", Map.of(), List.of("Famous"));
        eq("Intro i Famous, limit", 100, h.offerChance());
        h.difficulty = "Hard";
        eq("Famous", 60, h.offerChance());
        hired(h, "Brax");
        h.difficulty = "Normal";
        eq("Normal i Famous z jednym bohaterem", 15, h.offerChance());
    }

    private static void heroCandidates() {
        Game g = heroGame();
        g.wizard = new Wizard("Sorcery", Map.of(Magic.SORCERY, 11), List.of());
        int[][] counts = {{0, 10}, {5, 15}, {10, 20}, {20, 25}, {40, 30}};
        for (int[] c : counts) {
            g.baseFame = c[0];
            eq("chwała " + c[0], c[1], g.candidates().size());
        }
        g.wizard = new Wizard("Life", Map.of(Magic.LIFE, 1), List.of());
        yes("księga Life sprowadza Rolanda i Elanę", g.candidates().size() == 32 && g.candidates().contains(hero(g, "Roland")) && !g.candidates().contains(hero(g, "Mortu")));
        eq("ceny", List.of(100, 150, 200, 300, 300, 500), java.util.stream.Stream.of("Brax", "Taki", "Fang", "Shalla", "Mystic X", "Warrax").map(n -> g.fee(hero(g, n))).toList());
        hero(g, "Brax").experience = 60;
        eq("trzeci poziom kosztuje o połowę więcej", 150, g.fee(hero(g, "Brax")));
        g.wizard = new Wizard("Tani", Map.of(), List.of("Charismatic"));
        eq("Charismatic", 50, g.fee(hero(g, "Bahgtru")));
        hero(g, "Brax").state = Hero.State.POLEGL;
        yes("poległy nie wraca", !g.candidates().contains(hero(g, "Brax")));
    }

    private static void heroHiring() {
        Game g = heroGame();
        Hero brax = hero(g, "Brax");
        g.offer = brax;
        int with = g.goldIncomeWith(brax);
        Unit u = g.hire();
        yes("bohater w stolicy", g.playerCities().get(0).garrison.contains(u) && brax.state == Hero.State.W_SLUZBIE && g.offer == null);
        eq("cena", 9900, g.gold);
        eq("zapowiedziany dochód", with, g.budget().gold());
        yes("zatrudniony nie zgłasza się drugi raz", !g.candidates().contains(brax));

        g.offer = hero(g, "Rakir");
        g.refuse();
        eq("odmowa: poziom Myrmidon", 20, hero(g, "Rakir").experience);
        for (int i = 0; i < 9; i++) {
            g.offer = hero(g, "Rakir");
            g.refuse();
        }
        eq("odmowy uczą najwyżej do Championa", 200, hero(g, "Rakir").experience);
        g.offer = hero(g, "Theria");
        g.nextTurn();
        yes("bez odpowiedzi do końca tury odchodzi", hero(g, "Theria").experience == 20 && !g.units.stream().anyMatch(x -> x.name.startsWith("Theria")));

        // Zwykłe tury: w końcu ktoś przychodzi, a bez złota odchodzi z wiadomością.
        Game poor = heroGame();
        Game rich = heroGame();
        boolean came = false, told = false;
        for (int i = 0; i < 400 && !(came && told); i++) {
            rich.gold = 10000;
            rich.nextTurn();
            came |= rich.offer != null;
            poor.gold = Math.min(poor.gold, 60);
            poor.nextTurn();
            told |= poor.news.stream().anyMatch(n -> n.text().contains("nie stanie do służby"));
            yes("bez złota nikt nie czeka", poor.offer == null || poor.fee(poor.offer) <= poor.gold);
        }
        yes("ktoś przyszedł", came);
        yes("brak złota widać w wiadomościach", told);
    }

    private static void heroEffects() {
        Game g = heroGame();
        int gold = g.budget().gold(), food = g.budget().food(), research = g.budget().research();
        hired(g, "B'Shan");
        eq("Noble daje 10 złota", gold + 10, g.budget().gold());
        eq("bohater nie je", food, g.budget().food());
        Unit sage = hired(g, "Zaldron");
        eq("Sage: 3 na poziomie 1", research + 3, g.budget().research());
        sage.experience = 20;
        eq("Sage: 6 na poziomie 2", research + 6, g.budget().research());
        eq("żołd Zaldrona", gold + 8, g.budget().gold());

        Hero spyder = new Hero(C.heroes.get("Spyder the Rogue"));
        Game f = heroGame();
        f.offer = f.heroes.stream().filter(h -> h.type.equals(spyder.type)).findFirst().orElseThrow();
        f.hire();
        eq("Legendary z gwiazdką: 4 chwały", 4, f.fame());
        int before = f.budget().gold();
        f.baseFame = 100;
        eq("chwała pokrywa całe utrzymanie, ale nie daje złota", before + f.units.stream().mapToInt(u -> u.goldUpkeep).sum() - 4, f.budget().gold());

        Game a = heroGame();
        Unit teacher = hired(a, "Deth Stryke"), pupil = a.units.get(0);
        int arms = teacher.hero.bonus(HeroSkill.ARMSMASTER, 0);
        a.nextTurn();
        eq("Armsmaster uczy oddziały obok", 1 + arms, pupil.experience);
        eq("bohater uczy się po swojemu", 1, teacher.experience);

        Game w = heroGame();
        w.wizard = new Wizard("Warlord", Map.of(), List.of("Warlord"));
        eq("Warlord: od razu Myrmidon", "Myrmidon", w.levelOf(hired(w, "Brax")).name());

        Game p = new Game(C, Plane.ARCANUS, grass(), 1);
        City poor = city(p, "High Men", 4000);
        p.taxRate = 0;
        p.gold = 500;
        poor.project = Project.HOUSING;
        Unit warrax = hired(p, "Warrax");
        warrax.experience = 30;
        for (int i = 0; i < 5 && !p.hired().isEmpty(); i++) p.nextTurn();
        yes("bez żołdu bohater odchodzi, ale pamięta doświadczenie", p.hired().isEmpty() && warrax.hero.state == Hero.State.WOLNY && warrax.hero.experience >= 30
                && p.news.stream().anyMatch(n -> n.text().startsWith("Odchodzi bohater Warrax")));
    }

    private static void turnNews() {
        Game g = new Game(C, Plane.ARCANUS, "Klackons", 5);
        City c = g.playerCities().get(0);
        c.project = Project.of("Granary");
        c.progress = 100000;
        Unit settlers = new Unit(Unit.SETTLERS, 0, c.race, g.map.positions().stream().filter(p -> g.economy.settleObstacle(p) == null).findFirst().orElseThrow());
        g.addUnit(settlers);
        City outpost = g.settle(settlers);
        g.nextTurn();
        yes("wiadomość o budowie", g.news.stream().anyMatch(n -> n.city() == c && n.text().equals("Ukończono Granary")));
        var rolls = g.journal.rolls().stream().filter(r -> r.place().equals(outpost.name)).toList();
        eq("rzuty osady", 2, rolls.size());
        yes("rzut na kostce 100", rolls.stream().allMatch(r -> r.sides() == 100 && r.result() >= 1 && r.result() <= 100 && r.happened() == (r.result() <= r.hit())));
        g.nextTurn();
        yes("wiadomości są tylko z bieżącej tury", g.news.stream().noneMatch(n -> n.text().equals("Ukończono Granary")));
    }

    private static void levels() {
        Game g = new Game(C, Plane.ARCANUS, "Klackons", 5);
        Unit u = g.units.get(0);
        int[][] steps = {{0, 0}, {19, 0}, {20, 1}, {59, 1}, {60, 2}, {120, 3}, {5000, 3}};
        for (int[] s : steps) {
            u.experience = s[0];
            eq("poziom przy " + s[0], s[1], g.level(u));
        }
        g.wizard = new Wizard("Warlord", Map.of(), List.of("Warlord"));
        eq("Warlord: Ultra-Elite", "Ultra-Elite", C.levels.get(g.level(u)).name());
        u.experience = 0;
        eq("Warlord: rekrut jest Regular", "Regular", C.levels.get(g.level(u)).name());
    }

    private static void armyStarves() {
        WorldMap m = grass();
        for (Pos p : m.positions()) m.at(p).terrain = Terrain.DESERT;
        Game g = new Game(C, Plane.ARCANUS, m, 1);
        g.taxRate = 0;
        City c = city(g, "High Men", 4000);
        Unit old = spearmen(c), fresh = spearmen(c);
        g.addUnit(old);
        g.addUnit(fresh);
        c.buildings.add("Granary");
        c.extraFarmers = 0;
        int spare = g.report(c).foodSurplus();
        yes("żywności starcza na mniej niż dwa oddziały", spare < 2);
        c.extraFarmers = spare == 1 ? 0 : 1;
        eq("zostaje jedna", 1, g.report(c).foodSurplus());
        g.nextTurn();
        eq("został stary oddział", List.of(old), c.garrison);
    }

    private static void islands() {
        Map<Terrain, Integer> mix = new java.util.EnumMap<>(Terrain.class);
        for (Plane plane : Plane.values()) {
            Map<Terrain, Integer> nodes = new java.util.EnumMap<>(Terrain.class);
            for (long seed = 0; seed < 150; seed++) {
                WorldMap m = IslandGenerator.generate(C, plane, "Large", seed);
                List<Pos> land = m.positions().stream().filter(p -> !m.at(p).terrain.water()).toList();
                eq("wielkość wyspy", 30 * 20 * 45 / 100, land.size());
                Set<Pos> seen = new HashSet<>(Set.of(land.get(0)));
                ArrayDeque<Pos> queue = new ArrayDeque<>(seen);
                while (!queue.isEmpty()) {
                    for (Pos n : m.neighbours(queue.poll())) if (!m.at(n).terrain.water() && seen.add(n)) queue.add(n);
                }
                eq("jedna wyspa, ziarno " + seed, land.size(), seen.size());
                yes("margines", land.stream().allMatch(p -> p.x() >= 2 && p.y() >= 2 && p.x() < 28 && p.y() < 18));
                eq("węzły", plane == Plane.ARCANUS ? 4L : 4L, land.stream().filter(p -> m.at(p).terrain.node()).count());
                for (Pos p : land) mix.merge(m.at(p).terrain, 1, Integer::sum);
                for (Pos p : land) if (m.at(p).terrain.node()) nodes.merge(m.at(p).terrain, 1, Integer::sum);
                for (Pos p : land) {
                    if (m.at(p).terrain != Terrain.RIVER) continue;
                    yes("rzeka dochodzi do morza", riverReachesSea(m, p));
                }
            }
            // 600 węzłów na świat; według swiat.ini Arcanus 25/37,5/37,5%, Myrror 57/21,5/21,5%.
            int sorcery = nodes.get(Terrain.SORCERY_NODE) * 100 / 600;
            int nature = nodes.get(Terrain.NATURE_NODE) * 100 / 600;
            yes("węzły Sorcery, " + plane.label + ": " + sorcery + "%", Math.abs(sorcery - (plane == Plane.ARCANUS ? 25 : 57)) <= 7);
            yes("węzły Nature, " + plane.label + ": " + nature + "%", Math.abs(nature - (plane == Plane.ARCANUS ? 37 : 21)) <= 7);
        }
        int all = mix.values().stream().mapToInt(i -> i).sum();
        System.out.print("      teren w %: ");
        mix.forEach((t, n) -> System.out.print(t.label + " " + n * 100 / all + ", "));
        System.out.println();
        yes("łąki to największa część wyspy", mix.values().stream().allMatch(n -> n <= mix.get(Terrain.GRASSLAND)));
        yes("gór jest mniej niż jedna szósta", mix.get(Terrain.MOUNTAIN) * 6 < all);
    }

    private static boolean riverReachesSea(WorldMap m, Pos from) {
        Set<Pos> seen = new HashSet<>(Set.of(from));
        ArrayDeque<Pos> queue = new ArrayDeque<>(seen);
        while (!queue.isEmpty()) {
            Pos p = queue.poll();
            if (m.touchesShore(p)) return true;
            for (Pos n : m.neighbours(p)) if (m.at(n).terrain == Terrain.RIVER && seen.add(n)) queue.add(n);
        }
        return false;
    }

    private static String play(long seed, String race, int turns) {
        Game g = new Game(C, C.races.get(race).plane(), race, seed);
        for (int i = 0; i < turns; i++) {
            City capital = g.playerCities().get(0);
            if (i % 30 == 10 && g.cannotBuild(capital, Project.SETTLERS) == null) capital.queue.add(0, Project.SETTLERS);
            for (Unit s : List.copyOf(g.units)) {
                if (!s.settlers()) continue;
                if (g.economy.settleObstacle(s.pos) == null) {
                    g.settle(s);
                } else if (s.target == null) {
                    g.map.positions().stream().filter(p -> g.economy.settleObstacle(p) == null && g.path(s.pos, p) != null)
                            .min(java.util.Comparator.comparingInt(p -> p.distance(s.pos))).ifPresent(p -> g.order(s, p));
                }
            }
            g.balanceFood(g.foodPlan());
            g.nextTurn();
            yes("złoto nie jest ujemne", g.gold >= 0);
            for (City c : g.cities) {
                yes(c.name + ": mieszkańcy w zakresie", c.outpost() || c.persons >= 1000 && c.persons <= 25000);
                if (c.outpost()) continue;
                CityReport r = g.report(c);
                eq(c.name + ": podział mieszkańców", c.size(), r.rebels() + r.farmers() + r.workers());
            }
        }
        yes("stolica się rozwija", g.playerCities().get(0).buildings.size() > 5);
        return g.journal.toText();
    }

    private static void repeatable() {
        eq("dziennik", play(7, "High Men", 120), play(7, "High Men", 120));
        yes("inne ziarno daje inną grę", !play(7, "High Men", 120).equals(play(8, "High Men", 120)));
    }

    private static void longGames() {
        for (String race : C.races.keySet()) for (long seed = 1; seed <= 5; seed++) play(seed, race, 200);
    }

    private static void configErrors() throws IOException {
        rejects("zasady.ini", "walka_limit_tur = 25", "walka_limit_tur = 0", "zasady.ini, linia ");
        rejects("zasady.ini", "walka_limit_tur = 25", "walka_limit_tur = dużo", "nie jest liczbą całkowitą");
        rejects("zasady.ini", "walka_limit_tur = 25", "walka_limt_tur = 25", "brakuje tej wartości");
        rejects("zasady.ini", "mana = 33", "mana = 35", "musi wynosić 100");
        rejects("zasady.ini", "tempo_wzrostu = 50", "tempo_wzrostu = 50\nliterowka = 1", "nieznany klucz „literowka”");
        rejects("bohaterowie.ini", "umiejetnosci = Might\n", "umiejetnosci = Mighty\n", "nieznana umiejętność");
        rejects("bohaterowie.ini", "lista = Fighter", "lista = Wojownik", "dozwolone wartości to Any, Fighter i Mage");
        rejects("walka.ini", "Myrmidon = punkty:20", "Myrmidon = punkty:100", "nie mogą maleć");
    }
}
