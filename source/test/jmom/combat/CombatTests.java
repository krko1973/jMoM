package jmom.combat;

import static jmom.Check.CONFIG;
import static jmom.Check.eq;
import static jmom.Check.finish;
import static jmom.Check.rejects;
import static jmom.Check.test;
import static jmom.Check.yes;

import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.IntUnaryOperator;
import java.util.stream.Collectors;
import jmom.combat.Duel.Outcome;
import jmom.combat.Duel.Side;
import jmom.combat.Duel.Step;
import jmom.config.Ability;
import jmom.config.CombatRules;
import jmom.config.GameConfig;
import jmom.config.Level;
import jmom.config.UnitType;
import jmom.config.UnitType.Movement;
import jmom.config.UnitType.Shot;
import jmom.core.Dice;
import jmom.core.Journal;

/** Testy walki. Scenariusze i ich numery opisuje docs/symulator-walki.md. */
public final class CombatTests {
    private static final GameConfig C = GameConfig.load(CONFIG);
    /** Kość, na której zawsze wypada 1: nikt nie trafia, każdy rzut na odporność jest udany. */
    private static final IntUnaryOperator ONES = sides -> 1;
    /** Kość, na której zawsze wypada 10: wszystko trafia i blokuje, każdy rzut na odporność poniżej 10 jest nieudany. */
    private static final IntUnaryOperator TENS = sides -> 10;

    public static void main(String[] args) {
        test("D1 Jednostki: liczba w każdej rasie, stwory", CombatTests::unitCounts);
        test("D2 Jednostki: koszt osadników zgodny z rasami, budynki dostępne dla rasy", CombatTests::unitsMatchRaces);
        test("D3 Poziomy: wartości z tabel Fandomu", CombatTests::levels);
        test("D4 Konfiguracja walki: błędy są odrzucane", CombatTests::configErrors);
        test("W1 Fandom, Defense: 7 trafień w High Men Cavalry", CombatTests::fandomDefense);
        test("W2 Fandom, Multi-Gaze: Chaos Spawn i Hydra", CombatTests::fandomMultiGaze);
        test("W3 Fandom, Regeneration: Elven Lords wracają po jednym życiu", CombatTests::fandomRegeneration);
        test("K1 Kolejność: zwykły cios i kontratak", CombatTests::plainOrder);
        test("K2 Kolejność: Haste po każdej ze stron", CombatTests::hasteOrder);
        test("K3 Kolejność: pełna, z First Strike, Haste, rzutem, spojrzeniami i strachem", CombatTests::fullOrder);
        test("K4 First Strike zabija przed kontratakiem, Negate go odbiera", CombatTests::firstStrike);
        test("K5 Rzut i zionięcie tylko dla atakującego", CombatTests::thrownOnlyWhenAttacking);
        test("S1 Szansa trafienia: odległość, Long Range, Lucky, Invisibility, kontratak", CombatTests::chances);
        test("S2 Obrona: Large Shield, Armor Piercing, odporności, Illusion", CombatTests::shields);
        test("C1 Trucizna", CombatTests::poison);
        test("C2 Strach", CombatTests::fear);
        test("C3 Kamienienie: spojrzenie i dotyk, bez leczenia", CombatTests::stoning);
        test("C4 Wysysanie życia", CombatTests::lifeSteal);
        test("C5 Ogień obszarowy: Immolation i Fireball", CombatTests::areaDamage);
        test("C6 Regeneracja", CombatTests::regeneration);
        test("C7 Holy Bonus, Resistance to All, Lucky", CombatTests::bonuses);
        test("T1 Dojście: ruch 1, 2, 3 i Haste", CombatTests::walking);
        test("T2 Strzały: amunicja, Haste, potem walka wręcz", CombatTests::shooting);
        test("T3 Latający i niewidzialny", CombatTests::flyingAndInvisible);
        test("T4 Czary raz na walkę", CombatTests::spells);
        test("T5 Limit tur i remis", CombatTests::turnLimit);
        test("T6 Obrońca sam atakuje albo tylko odpowiada", CombatTests::defenderBehaviour);
        test("T7 Zaczyna obrońca, a w turze każda strona atakuje i kontratakuje", CombatTests::defenderFirst);
        test("M1 Średnie obrażenia zgodne z rachunkiem prawdopodobieństwa", CombatTests::averages);
        test("M2 Ten sam numer walki daje tę samą walkę", CombatTests::repeatable);
        test("M3 Każda jednostka z każdą: walka kończy się i trzyma zasad", CombatTests::everyPair);
        finish("Walka");
    }

    // --- budowanie scenariuszy ---

    /** Jednostka testowa; domyślnie jedna figura, 10 życia, bez obrony, z odpornością 5. */
    private static final class Unit {
        private final String name;
        private final Map<Ability, Integer> abilities = new EnumMap<>(Ability.class);
        private String realm;
        private int figures = 1, moves = 1, melee, ranged, ammo, defense, resist = 5, hits = 10, hit;
        private Shot shot;
        private Movement movement = Movement.GROUND;

        Unit(String name) {
            this.name = name;
        }

        Unit figures(int n, int life) {
            figures = n;
            hits = life;
            return this;
        }

        Unit melee(int n) {
            melee = n;
            return this;
        }

        Unit shoots(Shot kind, int strength, int count) {
            shot = kind;
            ranged = strength;
            ammo = count;
            return this;
        }

        Unit defense(int n) {
            defense = n;
            return this;
        }

        Unit resist(int n) {
            resist = n;
            return this;
        }

        Unit moves(int n) {
            moves = n;
            return this;
        }

        Unit flies() {
            movement = Movement.AIR;
            return this;
        }

        Unit creature() {
            realm = "Chaos";
            return this;
        }

        Unit with(Ability a) {
            return with(a, 1);
        }

        Unit with(Ability a, int value) {
            abilities.put(a, value);
            return this;
        }

        Setup setup(boolean haste) {
            return new Setup(new UnitType(name, Set.of(), realm, List.of(), 0, 0, false, figures, moves, Set.of(movement), melee, shot, null, ranged, ammo,
                    defense, resist, hits, hit, Map.copyOf(abilities)), Level.NONE, haste);
        }

        Setup setup() {
            return setup(false);
        }

        Fighter fighter() {
            return new Fighter(setup(), C.combat);
        }
    }

    private static Unit unit() {
        return new Unit("Testowa");
    }

    private static Setup real(String name, String level) {
        Level l = C.levels.stream().filter(x -> x.name().equals(level)).findFirst().orElse(Level.NONE);
        return Setup.of(C, C.units.get(name), l, false);
    }

    /** Zasady z pliku, ale z inną odległością i limitem tur. */
    private static CombatRules rules(int distance, int limit) {
        CombatRules r = C.combat;
        return new CombatRules(r.hit(), r.block(), r.minimum(), r.rangePenalty(), r.rangeStep(), r.longRangeMax(), r.largeShield(), r.immunity(),
                r.weaponImmunity(), r.immolation(), r.fireball(), r.doomBolt(), r.healing(), distance, true, false, limit);
    }

    /** Jednostki stoją obok siebie, a obrońca tylko odpowiada. */
    private static Duel close(Setup a, Setup d, IntUnaryOperator dice) {
        return new Duel(rules(1, 12), a, d, false, new Dice(dice, new Journal()));
    }

    private static final class ScriptEnd extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    /** Kolejne wyniki kości. Po ostatnim walka się zatrzymuje, więc można obejrzeć stan w środku tury. */
    private static IntUnaryOperator script(int... rolls) {
        int[] at = {0};
        return sides -> {
            if (at[0] == rolls.length) throw new ScriptEnd();
            return rolls[at[0]++];
        };
    }

    private static void turnUntilScriptEnds(Duel d) {
        try {
            d.nextTurn();
        } catch (ScriptEnd e) {
            return;
        }
        throw new AssertionError("walka nie zużyła wszystkich zapisanych rzutów");
    }

    private static int[] repeat(int value, int times) {
        int[] out = new int[times];
        java.util.Arrays.fill(out, value);
        return out;
    }

    private static int[] join(int[]... parts) {
        return java.util.Arrays.stream(parts).flatMapToInt(java.util.Arrays::stream).toArray();
    }

    /** Kroki jednej tury w skrócie: A atakujący, O obrońca. */
    private static String steps(Duel d, int turn) {
        return d.events().stream().filter(e -> e.turn() == turn && e.step() != Step.IDLE)
                .map(e -> (e.actor() == Side.ATTACKER ? "A " : "O ") + e.step().label).collect(Collectors.joining(", "));
    }

    private static String firstTurn(Setup a, Setup d) {
        Duel duel = close(a, d, ONES);
        duel.nextTurn();
        return steps(duel, 1);
    }

    /** W turze mieszczą się dwa starcia, każde w tej samej kolejności. */
    private static String twice(String steps) {
        return steps + ", " + steps;
    }

    // --- dane ---

    private static void unitCounts() {
        Map<String, Integer> expected = Map.ofEntries(Map.entry("Barbarians", 10), Map.entry("Beastmen", 13), Map.entry("Dark Elves", 12),
                Map.entry("Draconians", 12), Map.entry("Dwarves", 8), Map.entry("Gnolls", 8), Map.entry("Halflings", 7), Map.entry("High Elves", 12),
                Map.entry("High Men", 14), Map.entry("Klackons", 7), Map.entry("Lizardmen", 7), Map.entry("Nomads", 12), Map.entry("Orcs", 14),
                Map.entry("Trolls", 8));
        eq("rasy", expected.keySet(), C.races.keySet());
        expected.forEach((race, n) -> eq(race, n, C.unitsOf(race).size()));
        eq("zwykłe jednostki", 118L, C.units.values().stream().filter(u -> !u.fantastic()).count());
        eq("stwory", 44L, C.units.values().stream().filter(UnitType::fantastic).count());
        for (UnitType u : C.units.values()) {
            yes(u.name() + ": strzał i amunicja razem", (u.shot() != null) == (u.ammo() > 0) && (u.shot() != null) == (u.ranged() > 0));
        }
    }

    private static void unitsMatchRaces() {
        Set<String> impossible = new TreeSet<>();
        for (var race : C.races.values()) {
            var settlers = C.unitsOf(race.name()).stream().filter(u -> u.has(Ability.CREATE_OUTPOST)).toList();
            eq(race.name() + ": osadnicy", 1, settlers.size());
            eq(race.name() + ": koszt osadników", race.settlersCost(), settlers.get(0).cost());
            eq(race.name() + ": utrzymanie osadników", race.settlersUpkeep(), settlers.get(0).upkeep());
            for (UnitType u : C.unitsOf(race.name())) {
                for (String b : u.requires()) if (C.buildings.get(b).excludedRaces().contains(race.name())) impossible.add(race.name() + ": " + u.name() + " / " + b);
            }
        }
        eq("jednostki, których rasa nie zbuduje", Set.of(), impossible);
    }

    private static void levels() {
        // Kolejno: atak wręcz, strzał, rzut, zionięcie, trafienie, obrona, odporność, życie figury. Tabele ze stron jednostek na Fandomie.
        level("Berserkers", "Recruit", 8, 0, 4, 0, 30, 3, 8, 3);
        level("Berserkers", "Champion", 10, 0, 6, 0, 60, 5, 12, 5);
        level("Orc Magicians", "Recruit", 1, 5, 0, 0, 30, 3, 8, 1);
        level("Orc Magicians", "Elite", 3, 7, 0, 0, 40, 4, 11, 2);
        level("Orc Magicians", "Ultra-Elite", 3, 7, 0, 0, 50, 5, 12, 2);
        // Paladins mają Holy Bonus +1 dla siebie, wliczony także na Fandomie.
        level("Paladins", "Regular", 8, 0, 0, 0, 30, 6, 10, 4);
        level("Paladins", "Champion", 10, 0, 0, 0, 60, 8, 14, 6);
        level("Elven Lords", "Veteran", 6, 0, 0, 0, 50, 5, 11, 3);
        level("Draconian Spearmen", "Veteran", 2, 0, 0, 2, 30, 4, 8, 1);
        level("Stag Beetle", "Recruit", 16, 0, 0, 6, 30, 7, 7, 20);
        // Settlers nie mają ataku, więc doświadczenie im go nie daje.
        level("Orc Settlers", "Champion", 0, 0, 0, 0, 60, 3, 9, 12);
        level("Hydra", "Champion", 6, 0, 0, 5, 40, 4, 11, 10);
    }

    private static void level(String name, String level, int melee, int ranged, int thrown, int breath, int hit, int defense, int resist, int hits) {
        Fighter f = new Fighter(real(name, level), C.combat);
        eq(name + ", " + level, List.of(melee, ranged, thrown, breath, hit, defense, resist, hits),
                List.of(f.melee(), f.ranged(), f.thrown(), f.fireBreath(), f.hit(), f.defense(), f.resist(), f.figureHits()));
    }

    private static void configErrors() throws IOException {
        rejects("walka.ini", "szansa_trafienia = 30", "szansa_trafienia = 35", "wielokrotnością 10");
        rejects("walka.ini", "Regular = punkty:20, atak:1,", "Regular = punkty:20,", "potrzebne są");
        rejects("walka.ini", "zaczyna = obronca", "zaczyna = nikt", "atakujacy");
        rejects("jednostki.ini", "rasy = Barbarians", "rasy = Barbarzyńcy", "nieznana rasa");
        rejects("jednostki.ini", "wymaga = Barracks, Sawmill", "wymaga = Barracks, Tartak", "nieznany budynek");
        rejects("jednostki.ini", "cechy = Thrown:1", "cechy = Thrown", "brakuje liczby");
        rejects("jednostki.ini", "cechy = Thrown:1", "cechy = Rzut:1", "nieznana cecha");
        rejects("jednostki.ini", "dystans = łuk:1", "dystans = kusza:1", "łuk, proca");
        rejects("jednostki.ini", "[Barbarian Spearmen]", "[Zombies]", "w obu plikach");
        rejects("stwory.ini", "magia = Life", "magia = Światło", "nieznana magia");
    }

    // --- walki przeliczone na Fandomie ---

    private static void fandomDefense() {
        // Siedem trafień, obrona 2: najpierw 9 i 2, potem 8 i 10. Ginie jeden jeździec, drugi traci 1 życie.
        Duel d = close(unit().melee(7).setup(), real("High Men Cavalry", "Recruit"), script(join(repeat(10, 7), new int[] {9, 2, 8, 10}, repeat(1, 4 * 4))));
        turnUntilScriptEnds(d);
        eq("życie jazdy", 12 - 4, d.defender.health());
        eq("figury", 3, d.defender.figures());
        eq("życie pierwszej figury", 2, d.defender.topHits());
        // Kontratak jest równoczesny, więc uderzają jeszcze wszystkie cztery figury; same jedynki nie trafiają.
        eq("atakujący cały", 10, d.attacker.health());
    }

    private static void fandomMultiGaze() {
        Duel d = close(real("Chaos Spawn", ""), real("Hydra", ""), script(join(
                repeat(5, 4),                                     // trucizna przy Doom Gaze, odporność 11
                new int[] {1, 1, 3, 5, 6, 6, 7, 8, 10},           // Death Gaze: dwie nieudane
                new int[] {1, 2, 4, 6, 7, 7, 8, 9, 10},           // Stoning Gaze: trzy nieudane
                repeat(10, 4),                                    // strach przed Chaos Spawn: odporność 11
                new int[] {1}, repeat(5, 4),                      // cios o sile 1 chybia, trucizna nie działa
                new int[] {7, 8, 1, 1, 1, 1}, new int[] {8, 9, 10, 1, 1, 1},     // 4 głowy: trafienia 2, obrona 3
                new int[] {7, 8, 9, 1, 1, 1}, new int[] {8, 1, 1, 1, 1, 1},      // 3 i 1
                new int[] {7, 8, 1, 1, 1, 1}, new int[] {8, 9, 1, 1, 1, 1},      // 2 i 2
                new int[] {7, 8, 9, 10, 1, 1}, new int[] {10, 1, 1, 1, 1, 1}))); // 4 i 1
        turnUntilScriptEnds(d);
        eq("Hydra traci 54", 90 - 54, d.defender.health());
        eq("zostają 4 głowy", 4, d.defender.figures());
        eq("Chaos Spawn traci 5", 15 - 5, d.attacker.health());
    }

    private static void fandomRegeneration() {
        // Cztery figury po 3 życia, 8 obrażeń: 2 figury i 4 życia. Potem co turę o jedno więcej.
        Fighter f = unit().figures(4, 3).fighter();
        f.hurt(8, 0);
        List<String> seen = new ArrayList<>();
        for (int i = 0; i <= 4; i++) {
            seen.add(f.figures() + "/" + f.topHits() + "/" + f.health());
            f.heal(1);
        }
        eq("przebieg", List.of("2/1/4", "2/2/5", "2/3/6", "3/1/7", "3/2/8"), seen);
    }

    // --- kolejność kroków ---

    private static void plainOrder() {
        eq("cios i kontratak", twice("A Cios, O Kontratak"), firstTurn(unit().melee(3).setup(), unit().melee(3).setup()));
        eq("obrońca bez ataku", twice("A Cios"), firstTurn(unit().melee(3).setup(), unit().setup()));
        eq("rzut przed ciosem", twice("A Rzut, A Cios, O Kontratak"), firstTurn(unit().melee(3).with(Ability.THROWN).setup(), unit().melee(3).setup()));
        // Oba ciosy są równoczesne: dwie jednostki, które się zabijają, giną razem.
        Duel d = close(unit().melee(10).setup(), unit().melee(10).setup(), TENS);
        d.nextTurn();
        eq("giną razem", Outcome.BOTH_DEAD, d.outcome());
    }

    private static void hasteOrder() {
        Unit u = unit().melee(3);
        eq("atakujący z Haste", twice("A Cios, O Kontratak, A Cios"), firstTurn(u.setup(true), u.setup()));
        eq("obrońca z Haste", twice("A Cios, O Kontratak, O Kontratak"), firstTurn(u.setup(), u.setup(true)));
        eq("obaj z Haste", twice("A Cios, O Kontratak, A Cios, O Kontratak"), firstTurn(u.setup(true), u.setup(true)));
        eq("podwójny rzut", twice("A Rzut, A Rzut, A Cios, O Kontratak, A Cios"), firstTurn(unit().melee(3).with(Ability.THROWN).setup(true), u.setup()));
        eq("First Strike tylko przy pierwszym ciosie", twice("A Cios, A Cios, O Kontratak"),
                firstTurn(unit().melee(3).with(Ability.FIRST_STRIKE).setup(true), u.setup()));
    }

    private static void fullOrder() {
        Unit a = unit().melee(3).with(Ability.THROWN).with(Ability.STONING_GAZE).with(Ability.CAUSE_FEAR).with(Ability.FIRST_STRIKE);
        Unit d = unit().melee(3).with(Ability.THROWN).with(Ability.STONING_GAZE).with(Ability.CAUSE_FEAR).with(Ability.FIRST_STRIKE);
        eq("pełna kolejność", twice("A Rzut, A Rzut, A Spojrzenie, O Spojrzenie, O Strach, A Cios, A Strach, A Cios, O Kontratak, O Kontratak"),
                firstTurn(a.setup(true), d.setup(true)));
        d.with(Ability.NEGATE_FIRST_STRIKE);
        eq("bez First Strike", twice("A Rzut, A Rzut, A Spojrzenie, O Spojrzenie, O Strach, A Strach, A Cios, O Kontratak, A Cios, O Kontratak"),
                firstTurn(a.setup(true), d.setup(true)));
    }

    private static void firstStrike() {
        Unit victim = unit().melee(10);
        Duel d = close(unit().melee(10).with(Ability.FIRST_STRIKE).setup(), victim.setup(), TENS);
        d.nextTurn();
        eq("atakujący cały", Outcome.ATTACKER_WINS, d.outcome());
        eq("bez strat", 10, d.attacker.health());
        d = close(unit().melee(10).with(Ability.FIRST_STRIKE).setup(), victim.with(Ability.NEGATE_FIRST_STRIKE).setup(), TENS);
        d.nextTurn();
        eq("Negate First Strike", Outcome.BOTH_DEAD, d.outcome());
        // W kontrataku First Strike nie działa.
        d = close(unit().melee(10).setup(), unit().melee(10).with(Ability.FIRST_STRIKE).setup(), TENS);
        d.nextTurn();
        eq("First Strike obrońcy", Outcome.BOTH_DEAD, d.outcome());
    }

    private static void thrownOnlyWhenAttacking() {
        for (Ability a : List.of(Ability.THROWN, Ability.FIRE_BREATH, Ability.LIGHTNING_BREATH)) {
            eq(a.label + " obrońcy", twice("A Cios, O Kontratak"), firstTurn(unit().melee(3).setup(), unit().melee(3).with(a, 5).setup()));
        }
        // Figury zabite rzutem już nie kontratakują.
        Duel d = close(unit().melee(1).with(Ability.THROWN, 10).setup(), unit().melee(5).setup(), TENS);
        d.nextTurn();
        eq("zabity rzutem", "A Rzut", steps(d, 1));
        eq("bez strat", 10, d.attacker.health());
    }

    // --- szanse i obrona ---

    private static void chances() {
        Strikes s = new Strikes(C.combat, new Dice(ONES, new Journal()));
        Fighter plain = unit().fighter(), far = unit().with(Ability.LONG_RANGE).fighter(), lucky = unit().with(Ability.LUCKY).fighter();
        Fighter unseen = unit().with(Ability.INVISIBILITY).fighter(), seer = unit().with(Ability.ILLUSIONS_IMMUNITY).fighter();
        int[] byDistance = {30, 30, 20, 20, 20, 10, 10, 10, 10, 10};
        for (int i = 0; i < byDistance.length; i++) eq("łuk, odległość " + (i + 1), byDistance[i], s.chance(plain, plain, Kind.MISSILE, i + 1, false));
        eq("głaz z 5 pól", 20, s.chance(plain, plain, Kind.BOULDER, 5, false));
        eq("Long Range z 9 pól", 20, s.chance(far, plain, Kind.BOULDER, 9, false));
        eq("magia z 9 pól", 30, s.chance(plain, plain, Kind.MAGIC, 9, false));
        eq("Lucky trafia lepiej", 40, s.chance(lucky, plain, Kind.MELEE, 1, false));
        eq("Lucky nie osłabia wroga (poprawka 1.50)", 30, s.chance(plain, lucky, Kind.MELEE, 1, false));
        eq("Lucky blokuje lepiej", 40, lucky.block());
        eq("niewidzialny", 20, s.chance(plain, unseen, Kind.MELEE, 1, false));
        eq("Illusions Immunity widzi", 30, s.chance(seer, unseen, Kind.MELEE, 1, false));
        int[] tired = {30, 30, 20, 20, 10, 10, 10};
        for (int i = 0; i < tired.length; i++) {
            plain.received = i;
            eq("kontratak po atakach: " + i, tired[i], s.chance(plain, lucky, Kind.MELEE, 1, true));
        }
        eq("kara dotyczy tylko kontrataku", 30, s.chance(plain, lucky, Kind.MELEE, 1, false));
    }

    private static void shields() {
        Strikes s = new Strikes(C.combat, new Dice(ONES, new Journal()));
        Unit plain = unit();
        // Kolejność: wręcz, łuk, głaz, magia, rzut, ogień, błyskawica, spojrzenie. Obrona podstawowa 5.
        shields(s, plain, unit(), 5, 5, 5, 5, 5, 5, 2, 5);
        shields(s, plain, unit().with(Ability.LARGE_SHIELD), 5, 7, 7, 7, 7, 7, 3, 7);
        shields(s, plain, unit().with(Ability.MISSILE_IMMUNITY), 5, 50, 5, 5, 5, 5, 2, 5);
        shields(s, plain, unit().with(Ability.MAGIC_IMMUNITY), 5, 5, 5, 50, 5, 50, 50, 50);
        shields(s, plain, unit().with(Ability.FIRE_IMMUNITY), 5, 5, 5, 5, 5, 50, 2, 5);
        shields(s, plain, unit().with(Ability.WEAPON_IMMUNITY), 10, 10, 10, 5, 10, 5, 2, 5);
        shields(s, unit().creature(), unit().with(Ability.WEAPON_IMMUNITY), 5, 5, 5, 5, 5, 5, 2, 5);
        shields(s, plain, unit().with(Ability.WEAPON_IMMUNITY).with(Ability.MISSILE_IMMUNITY), 10, 50, 10, 5, 10, 5, 2, 5);
        shields(s, unit().with(Ability.ARMOR_PIERCING), unit(), 2, 2, 2, 2, 5, 5, 2, 5);
        shields(s, unit().with(Ability.ARMOR_PIERCING), unit().with(Ability.LARGE_SHIELD), 2, 3, 3, 3, 7, 7, 3, 7);
        shields(s, unit().with(Ability.ILLUSION), unit(), 0, 0, 0, 0, 0, 0, 0, 0);
        shields(s, unit().with(Ability.ILLUSION), unit().with(Ability.ILLUSIONS_IMMUNITY), 5, 5, 5, 5, 5, 5, 2, 5);
    }

    private static void shields(Strikes s, Unit attacker, Unit defender, Integer... expected) {
        Fighter a = attacker.fighter(), d = defender.defense(5).fighter();
        List<Integer> actual = new ArrayList<>();
        for (Kind k : List.of(Kind.MELEE, Kind.MISSILE, Kind.BOULDER, Kind.MAGIC, Kind.THROWN, Kind.FIRE_BREATH, Kind.LIGHTNING_BREATH, Kind.GAZE)) {
            actual.add(s.shields(a, d, k));
        }
        eq("obrona, atakujący " + attacker.abilities.keySet() + ", cel " + defender.abilities.keySet(), List.of(expected), actual);
    }

    // --- cechy ---

    private static Strikes.Wound hit(Unit a, Unit d, IntUnaryOperator dice) {
        Fighter me = a.fighter(), target = d.fighter();
        Strikes.Wound w = new Strikes.Wound();
        new Strikes(C.combat, new Dice(dice, new Journal())).attack(w, me, target, Kind.MELEE, me.figures(), me.melee(), 30);
        return w;
    }

    private static void poison() {
        // Dwie figury, siła 1, trucizna 3. Oba ciosy chybiają, a z sześciu rzutów na odporność 5 dwa są nieudane.
        Unit a = unit().figures(2, 5).melee(1).with(Ability.POISON_TOUCH, 3);
        IntUnaryOperator dice = script(1, 1, 5, 6, 1, 10, 4, 5);
        eq("dwa nieudane rzuty", 2, hit(a, unit(), dice).total());
        eq("Poison Immunity", 0, hit(a, unit().with(Ability.POISON_IMMUNITY), script(1, 1)).total());
        eq("odporność 10", 0, hit(a, unit().resist(10), script(1, 1, 10, 10, 10, 10, 10, 10)).total());
        eq("Magic Immunity nie chroni", 6, hit(a, unit().with(Ability.MAGIC_IMMUNITY), script(1, 1, 9, 9, 9, 9, 9, 9)).total());
    }

    private static void fear() {
        Unit scary = unit().melee(1).with(Ability.CAUSE_FEAR);
        // Atakują cztery figury z odpornością 5; dwie się boją, więc obrona rzuca tylko za ciosy dwóch.
        Duel d = close(unit().figures(4, 1).melee(2).setup(), scary.setup(), script(5, 6, 1, 7, 1, 1, 1, 1, 1));
        turnUntilScriptEnds(d);
        eq("strach i cios dwóch figur", "O Strach, A Cios, O Kontratak", steps(d, 1));
        yes("opis: " + d.events().get(0).text(), d.events().get(0).text().contains("przestraszone figury 2"));
        yes("opis: " + d.events().get(1).text(), d.events().get(1).text().startsWith("figury 2 × siła 2"));
        for (Ability a : List.of(Ability.MAGIC_IMMUNITY, Ability.DEATH_IMMUNITY)) {
            Duel safe = close(unit().melee(1).with(a).setup(), scary.setup(), TENS);
            safe.nextTurn();
            yes(a.label, safe.events().get(0).text().contains("nie działa"));
        }
        // Gdy boją się wszyscy, ciosu nie ma, a strona strasząca uderza normalnie.
        d = close(unit().figures(4, 1).melee(2).setup(), scary.setup(), TENS);
        d.nextTurn();
        yes("bez ciosu: " + steps(d, 1), steps(d, 1).startsWith("O Strach, O Kontratak"));
    }

    private static void stoning() {
        // Spojrzenie -2 na odporność 5 oznacza odporność 3. Najpierw ukryty atak o sile 1, potem rzut za każdą z czterech figur celu.
        Fighter a = unit().with(Ability.STONING_GAZE, 2).fighter(), d = unit().figures(4, 3).fighter();
        Strikes.Wound w = new Strikes.Wound();
        new Strikes(C.combat, new Dice(script(1, 3, 4, 2, 10), new Journal())).gaze(w, a, d, 1);
        eq("dwie figury po 3 życia", 6, w.permanent);
        eq("bez zwykłych obrażeń", 0, w.normal);
        d.hurt(w.normal, w.permanent);
        eq("kamienia się nie leczy", 0, d.heal(5));
        d.hurt(2, 0);
        eq("resztę tak", 2, d.heal(5));
        eq("zostają dwie figury", 2, d.figures());
        // Dotyk: jeden rzut za każdą atakującą figurę, nieudany kosztuje całą figurę celu.
        Unit touch = unit().figures(3, 5).melee(1).with(Ability.STONING_TOUCH, 3);
        eq("dotyk", 20, hit(touch, unit().figures(4, 10).resist(9), script(1, 1, 1, 6, 8, 9)).permanent);
        for (Ability i : List.of(Ability.STONING_IMMUNITY, Ability.MAGIC_IMMUNITY)) {
            eq("dotyk, " + i.label, 0, hit(touch, unit().with(i), script(1, 1, 1)).total());
        }
    }

    private static void lifeSteal() {
        // Odporność 5 - 3 = 2, wynik 9: obrażenia 7, leczenie 3.
        Unit a = unit().melee(1).with(Ability.LIFE_STEAL, 3);
        Strikes.Wound w = hit(a, unit(), script(1, 9));
        eq("obrażenia", 7, w.total());
        eq("leczenie", 3, w.drained);
        eq("udany rzut", 0, hit(a, unit(), script(1, 2)).total());
        eq("Death Immunity", 0, hit(a, unit().with(Ability.DEATH_IMMUNITY), script(1)).total());
    }

    private static void areaDamage() {
        // Siła 5 w każdą z trzech figur po 2 życia. Same dziesiątki bez obrony: figura nie straci więcej niż 2.
        Strikes s = new Strikes(C.combat, new Dice(TENS, new Journal()));
        Fighter d = unit().figures(3, 2).fighter();
        d.hurt(1, 0);
        Strikes.Wound w = new Strikes.Wound();
        s.area(w, unit().fighter(), d, "Fireball", 5);
        eq("pierwsza figura ma już tylko 1 życie", 5, w.total());
        w = new Strikes.Wound();
        s.area(w, unit().fighter(), unit().figures(3, 2).with(Ability.MAGIC_IMMUNITY).fighter(), "Fireball", 5);
        eq("Magic Immunity", 0, w.total());
        w = new Strikes.Wound();
        s.area(w, unit().fighter(), unit().figures(3, 2).with(Ability.FIRE_IMMUNITY).fighter(), "Fireball", 5);
        eq("Fire Immunity", 0, w.total());
        eq("Immolation przy ciosie", 1 + 4, hit(unit().melee(1).with(Ability.IMMOLATION), unit(), TENS).total());
    }

    private static void regeneration() {
        // Dwa razy po 2 obrażenia w turze, a na koniec własnego ruchu wraca 1 życie.
        Duel d = close(unit().melee(2).setup(), unit().figures(1, 40).with(Ability.REGENERATION).setup(), TENS);
        d.nextTurn();
        eq("po turze", 40 - 4 + 1, d.defender.health());
        d.nextTurn();
        eq("po dwóch turach", 40 - 8 + 2, d.defender.health());
        yes("krok jest w opisie", steps(d, 1).endsWith("O Regeneracja"));
        // Zabitej jednostki regeneracja w walce nie wskrzesza.
        d = close(unit().melee(10).setup(), unit().with(Ability.REGENERATION).setup(), TENS);
        d.nextTurn();
        eq("zabity nie wraca", 0, d.defender.health());
    }

    private static void bonuses() {
        Fighter f = unit().melee(3).defense(2).with(Ability.HOLY_BONUS, 2).with(Ability.RESISTANCE_TO_ALL, 1).fighter();
        eq("atak, obrona, odporność", List.of(5, 4, 8), List.of(f.melee(), f.defense(), f.resist()));
        eq("Holy Bonus nie daje ataku bezbronnym", 0, unit().with(Ability.HOLY_BONUS).fighter().melee());
        eq("Lucky", List.of(40, 40, 6), List.of(unit().with(Ability.LUCKY).fighter().hit(), unit().with(Ability.LUCKY).fighter().block(),
                unit().with(Ability.LUCKY).fighter().resist()));
    }

    // --- przebieg tur ---

    private static Duel far(Setup a, Setup d, IntUnaryOperator dice, int turns) {
        Duel duel = new Duel(rules(5, 12), a, d, false, new Dice(dice, new Journal()));
        for (int i = 0; i < turns; i++) duel.nextTurn();
        return duel;
    }

    private static String approach(int moves, boolean haste) {
        Duel d = far(unit().melee(1).moves(moves).setup(haste), unit().figures(1, 100).setup(), ONES, 5);
        long first = d.events().stream().filter(e -> e.step() == Step.MELEE).findFirst().orElseThrow().turn();
        long blows = d.events().stream().filter(e -> e.step() == Step.MELEE && e.turn() == first).count();
        return d.history().stream().map(s -> String.valueOf(s.distance())).collect(Collectors.joining(" ")) + ", ciosy w turze " + first + ": " + blows;
    }

    private static void walking() {
        eq("ruch 1", "5 4 3 2 1 1, ciosy w turze 5: 2", approach(1, false));
        eq("ruch 2", "5 3 1 1 1 1, ciosy w turze 3: 2", approach(2, false));
        // Po ostatnim kroku zostają 2 punkty z 3: cios za 1,5 i drugi za resztę.
        eq("ruch 3", "5 2 1 1 1 1, ciosy w turze 2: 2", approach(3, false));
        eq("ruch 4", "5 1 1 1 1 1, ciosy w turze 2: 2", approach(4, false));
        // Haste: ruch 2 z 2, a w turze walki dwa starcia po dwa ciosy.
        eq("ruch 1 i Haste", "5 3 1 1 1 1, ciosy w turze 3: 4", approach(1, true));
        // Ruch 6: cztery kroki, a pozostałe 2 punkty starczają na jedno starcie.
        eq("ruch 3 i Haste", "5 1 1 1 1 1, ciosy w turze 1: 2", approach(3, true));
    }

    private static void shooting() {
        Unit archer = unit().melee(1).shoots(Shot.BOW, 1, 3);
        Duel d = far(archer.setup(), unit().melee(1).setup(), ONES, 8);
        eq("trzy strzały, cztery kroki, walka", "A Strzał|A Strzał|A Strzał|A Ruch|A Ruch|A Ruch|A Ruch|" + twice("A Cios, O Kontratak"),
                String.join("|", java.util.stream.IntStream.rangeClosed(1, 8).mapToObj(t -> steps(d, t)).toList()));
        Duel quick = far(archer.setup(true), unit().setup(), ONES, 2);
        eq("Haste: dwa strzały, potem ostatni", "A Strzał, A Strzał|A Strzał", steps(quick, 1) + "|" + steps(quick, 2));
        eq("amunicja", 0, quick.attacker.ammo());
        Duel caster = far(unit().shoots(Shot.MAGIC, 1, 6).with(Ability.CASTER, 20).setup(true), unit().setup(), ONES, 1);
        eq("strzał za manę nie podwaja się", 5, caster.attacker.ammo());
        Duel back = far(unit().melee(1).setup(), archer.setup(), ONES, 2);
        eq("obrońca też strzela", "A Ruch, O Strzał", steps(back, 1));
        // Jednostka z amunicją strzela także z sąsiedniego pola, a cel strzału nie odpowiada.
        Duel close = close(archer.setup(), unit().melee(5).setup(), ONES);
        close.nextTurn();
        eq("strzał z bliska", "A Strzał", steps(close, 1));
        Duel cannon = far(unit().shoots(Shot.BOULDER, 5, 1).setup(), unit().setup(), ONES, 3);
        eq("działo bez amunicji stoi", 5, cannon.distance());
        yes("i jest powód", cannon.events().stream().anyMatch(e -> e.text().contains("nie ma już amunicji")));
    }

    private static void flyingAndInvisible() {
        Unit walker = unit().melee(5), flyer = unit().melee(5).flies();
        eq("piechota nie zaatakuje latającego", "", firstTurn(walker.setup(), flyer.setup()));
        eq("latający atakuje piechotę, a ta odpowiada", twice("A Cios, O Kontratak"), firstTurn(flyer.setup(), walker.setup()));
        eq("latający kontra latający", twice("A Cios, O Kontratak"), firstTurn(flyer.setup(), flyer.setup()));
        eq("rzucający sięga latającego", twice("A Rzut, A Cios, O Kontratak"), firstTurn(unit().melee(5).with(Ability.THROWN).setup(), flyer.setup()));
        eq("strzał do latającego", "A Strzał", firstTurn(unit().shoots(Shot.BOW, 1, 8).setup(), flyer.setup()));
        Unit unseen = unit().melee(1).with(Ability.INVISIBILITY), archer = unit().melee(1).shoots(Shot.BOW, 1, 8);
        eq("do niewidzialnego się nie strzela", "A Ruch", steps(far(archer.setup(), unseen.setup(), ONES, 1), 1));
        archer.with(Ability.ILLUSIONS_IMMUNITY);
        eq("chyba że strzelec go widzi", "A Strzał", steps(far(archer.setup(), unseen.setup(), ONES, 1), 1));
    }

    private static void spells() {
        Unit bolt = unit().shoots(Shot.MAGIC, 1, 4).with(Ability.DOOM_BOLT_SPELL);
        Duel d = far(bolt.setup(), unit().figures(1, 50).defense(50).setup(), ONES, 2);
        eq("Doom Bolt raz", "A Czar|A Strzał", steps(d, 1) + "|" + steps(d, 2));
        eq("dokładnie 10", 40, d.defender.health());
        d = far(bolt.setup(), unit().with(Ability.MAGIC_IMMUNITY).setup(), ONES, 1);
        eq("Magic Immunity: od razu strzela", "A Strzał", steps(d, 1));
        // Kula ognia: 5 kości na figurę. Opłaca się przeciw wielu figurom, a przeciw jednej dopiero bez amunicji.
        Unit mage = unit().figures(4, 1).shoots(Shot.MAGIC, 5, 1).with(Ability.FIREBALL_SPELL);
        eq("osiem figur", "A Czar", steps(far(mage.setup(), unit().figures(8, 1).setup(), ONES, 1), 1));
        d = far(mage.setup(), unit().setup(), ONES, 2);
        eq("jedna figura", "A Strzał|A Czar", steps(d, 1) + "|" + steps(d, 2));
        // Leczenie dopiero wtedy, gdy jest co leczyć: brakuje 5 życia albo połowy.
        d = close(unit().melee(6).setup(), unit().figures(4, 5).melee(1).with(Ability.HEALING_SPELL).setup(), script(10, 10, 10, 10, 10, 10, 1, 1, 1, 1,
                1, 1, 1, 1, 1, 1, 1, 1, 1));
        d.nextTurn();
        eq("leczenie o 5", 20 - 6 + 5, d.defender.health());
        yes("w ruchu obrońcy: " + steps(d, 1), steps(d, 1).endsWith("O Czar"));
    }

    private static void turnLimit() {
        Duel d = new Duel(C.combat, unit().melee(1).setup(), unit().melee(1).setup(), false, new Dice(ONES, new Journal()));
        d.playToEnd();
        eq("remis", Outcome.DRAW, d.outcome());
        eq("po turze z zasady.ini", C.army.battleTurnLimit(), d.turn());
        eq("stan przed walką i po każdej turze", d.turn() + 1, d.history().size());
        int events = d.events().size();
        d.nextTurn();
        eq("po końcu nic się nie dzieje", events, d.events().size());
    }

    private static void defenderBehaviour() {
        Unit u = unit().melee(1);
        Duel passive = new Duel(rules(2, 12), u.setup(), u.setup(), false, new Dice(ONES, new Journal()));
        passive.nextTurn();
        eq("czeka", "A Ruch", steps(passive, 1));
        Duel active = new Duel(rules(2, 12), u.setup(), u.setup(), true, new Dice(ONES, new Journal()));
        active.nextTurn();
        eq("uderza pierwszy tego, kto podszedł", "A Ruch, " + twice("O Cios, A Kontratak"), steps(active, 1));
    }

    private static void defenderFirst() {
        // Zasady z plików: obrońca rusza się pierwszy i sam atakuje.
        eq("limit tur", 25, C.combat.turnLimit());
        Unit archer = unit().melee(1).shoots(Shot.BOW, 1, 1), walker = unit().melee(1).moves(4);
        Duel d = new Duel(C.combat, walker.setup(), archer.setup(), C.combat.defenderStrikes(), new Dice(ONES, new Journal()));
        d.nextTurn();
        eq("obrońca strzela, zanim atakujący ruszy", "O Strzał, A Ruch", steps(d, 1));
        d.nextTurn();
        eq("każda strona atakuje, a druga odpowiada; na kontratak nikt nie odpowiada",
                twice("O Cios, A Kontratak") + ", " + twice("A Cios, O Kontratak"), steps(d, 2));
    }

    // --- całość ---

    private static void averages() {
        // Jedna figura celu z dużym życiem, więc obrona rzuca raz. Oczekiwane obrażenia liczy osobny wzór: suma po dwóch rozkładach dwumianowych.
        for (int[] c : new int[][] {{8, 0}, {8, 4}, {3, 6}, {12, 8}}) {
            Fighter a = unit().melee(c[0]).fighter(), d = unit().figures(1, 1000).defense(c[1]).fighter();
            Strikes s = new Strikes(C.combat, new Dice(1, new Journal()));
            double sum = 0;
            int n = 40000;
            for (int i = 0; i < n; i++) {
                Strikes.Wound w = new Strikes.Wound();
                s.attack(w, a, d, Kind.MELEE, 1, c[0], 30);
                sum += w.total();
            }
            double expected = 0;
            for (int h = 0; h <= c[0]; h++) for (int b = 0; b < h; b++) expected += binomial(c[0], h) * binomial(c[1], b) * (h - b);
            yes("atak " + c[0] + ", obrona " + c[1] + ": średnio " + sum / n + ", według wzoru " + expected, Math.abs(sum / n - expected) < 0.04);
        }
    }

    /** Szansa na dokładnie k sukcesów w n rzutach po 30%. */
    private static double binomial(int n, int k) {
        if (k > n) return 0;
        double p = Math.pow(0.3, k) * Math.pow(0.7, n - k);
        for (int i = 1; i <= k; i++) p = p * (n - k + i) / i;
        return p;
    }

    private static void repeatable() {
        Setup a = real("Barbarian Cavalry", "Veteran"), d = real("Orc Swordsmen", "Elite");
        eq("te same kroki", fight(a, d, 5), fight(a, d, 5));
        yes("inny numer, inna walka", !fight(a, d, 5).equals(fight(a, d, 6)));
        eq("seria", Series.run(C.combat, a, d, false, 200, 1), Series.run(C.combat, a, d, false, 200, 1));
        Series s = Series.run(C.combat, a, d, false, 200, 1);
        eq("suma wyników", 200, s.attackerWins() + s.defenderWins() + s.draws() + s.bothDead());
    }

    private static List<Duel.Event> fight(Setup a, Setup d, long number) {
        Duel duel = new Duel(C.combat, a, d, true, new Dice(number, new Journal()));
        duel.playToEnd();
        return duel.events();
    }

    private static void everyPair() {
        long number = 0;
        for (UnitType a : C.units.values()) {
            for (UnitType d : C.units.values()) {
                number++;
                // Poziomy, Haste i zachowanie obrońcy zmieniają się z walki na walkę, żeby objąć różne układy.
                Setup one = Setup.of(C, a, C.levels.get((int) (number % 6)), number % 5 == 0);
                Setup two = Setup.of(C, d, C.levels.get((int) (number / 6 % 6)), number % 7 == 0);
                Duel duel = new Duel(C.combat, one, two, number % 2 == 0, new Dice(number, new Journal()));
                duel.playToEnd();
                String name = "walka " + number + ", " + a.name() + " i " + d.name();
                yes(name + ": koniec w limicie", duel.outcome() != null && duel.turn() <= C.combat.turnLimit());
                eq(name + ": wynik", duel.attacker.alive() ? duel.defender.alive() ? Outcome.DRAW : Outcome.ATTACKER_WINS
                        : duel.defender.alive() ? Outcome.DEFENDER_WINS : Outcome.BOTH_DEAD, duel.outcome());
                for (Side side : Side.values()) {
                    Fighter f = side == Side.ATTACKER ? duel.attacker : duel.defender;
                    int before = f.fullHealth(), ammo = f.type.ammo();
                    for (var s : duel.history()) {
                        var state = side == Side.ATTACKER ? s.attacker() : s.defender();
                        yes(name + ": życie w zakresie", state.health() >= 0 && state.health() <= f.fullHealth());
                        yes(name + ": życie rośnie tylko od leczenia", state.health() <= before || f.has(Ability.REGENERATION)
                                || f.has(Ability.HEALING_SPELL) || f.has(Ability.LIFE_STEAL));
                        yes(name + ": amunicja nie rośnie", state.ammo() >= 0 && state.ammo() <= ammo);
                        eq(name + ": figury", (state.health() + f.figureHits() - 1) / f.figureHits(), state.figures());
                        before = state.health();
                        ammo = state.ammo();
                    }
                }
            }
        }
    }
}
