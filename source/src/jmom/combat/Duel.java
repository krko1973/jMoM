package jmom.combat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import jmom.config.Ability;
import jmom.config.CombatRules;
import jmom.config.UnitType;
import jmom.core.Dice;

/**
 * Pojedynek dwóch jednostek na pustym polu, tura po turze. Atakujący podchodzi, obrońca stoi w miejscu.
 * W swoim ruchu każda strona robi to, co może: czar, strzał, a z sąsiedniego pola walka wręcz.
 * Czy obrońca sam zaczyna walkę wręcz, zależy od ustawienia; kontratakuje zawsze.
 */
public final class Duel {
    public enum Side { ATTACKER, DEFENDER }

    public enum Outcome {
        ATTACKER_WINS("Wygrywa atakujący"), DEFENDER_WINS("Wygrywa obrońca"), DRAW("Remis: skończyły się tury"), BOTH_DEAD("Zginęły obie strony");

        public final String label;

        Outcome(String label) {
            this.label = label;
        }
    }

    public enum Step {
        WALK("Ruch"), SPELL("Czar"), SHOT("Strzał"), THROWN("Rzut"), BREATH("Zionięcie"), GAZE("Spojrzenie"), FEAR("Strach"),
        MELEE("Cios"), COUNTER("Kontratak"), REGENERATION("Regeneracja"), IDLE("Czeka");

        public final String label;

        Step(String label) {
            this.label = label;
        }
    }

    /** Jeden krok walki. actor: kto działa. */
    public record Event(int turn, Side actor, Step step, String text, List<String> rolls) {}

    /** Stan strony po turze. */
    public record State(int figures, int health, int topHits, int ammo) {}

    public record Snapshot(int turn, int distance, State attacker, State defender) {}

    private static final int WALK_COST = 2;
    private static final int SHOT_COST = 20;

    public final Fighter attacker;
    public final Fighter defender;
    private final CombatRules rules;
    private final boolean defenderStrikes;
    private final Strikes strikes;
    private final List<Event> events = new ArrayList<>();
    private final List<Snapshot> history = new ArrayList<>();
    private int distance;
    private int turn;
    private Outcome outcome;

    public Duel(CombatRules rules, Setup attacker, Setup defender, boolean defenderStrikes, Dice dice) {
        this.rules = rules;
        this.defenderStrikes = defenderStrikes;
        this.attacker = new Fighter(attacker, rules);
        this.defender = new Fighter(defender, rules);
        this.strikes = new Strikes(rules, dice);
        distance = rules.distance();
        remember();
    }

    public int turn() {
        return turn;
    }

    /** 1 oznacza sąsiednie pola. */
    public int distance() {
        return distance;
    }

    /** null, dopóki walka trwa. */
    public Outcome outcome() {
        return outcome;
    }

    public List<Event> events() {
        return Collections.unmodifiableList(events);
    }

    /** Stan przed walką i po każdej turze. */
    public List<Snapshot> history() {
        return Collections.unmodifiableList(history);
    }

    /** Tura: ruch jednej strony, a potem drugiej. */
    public void nextTurn() {
        if (outcome != null) return;
        turn++;
        act(rules.attackerFirst() ? Side.ATTACKER : Side.DEFENDER);
        if (outcome == null) act(rules.attackerFirst() ? Side.DEFENDER : Side.ATTACKER);
        if (outcome == null && turn >= rules.turnLimit()) outcome = Outcome.DRAW;
        remember();
    }

    public void playToEnd() {
        while (outcome == null) nextTurn();
    }

    private void remember() {
        history.add(new Snapshot(turn, distance, state(attacker), state(defender)));
    }

    private static State state(Fighter f) {
        return new State(f.figures(), f.health(), f.topHits(), f.ammo);
    }

    private Fighter fighter(Side s) {
        return s == Side.ATTACKER ? attacker : defender;
    }

    private static Side other(Side s) {
        return s == Side.ATTACKER ? Side.DEFENDER : Side.ATTACKER;
    }

    // --- ruch jednej strony ---

    private void act(Side side) {
        Fighter me = fighter(side), enemy = fighter(other(side));
        me.movesLeft = me.fullMoves();
        // Kara do kontrataku liczy tylko ataki z bieżącego ruchu przeciwnika.
        me.received = 0;
        enemy.received = 0;
        boolean acted = false;
        while (outcome == null && me.movesLeft > 0) {
            if (castSpell(side, me, enemy)) me.movesLeft = 0;
            else if (canShoot(me, enemy)) shoot(side, me, enemy);
            else if (distance > 1 && side == Side.ATTACKER && fightsHandToHand(me)) walk(side, me);
            else if (distance == 1 && (side == Side.ATTACKER || defenderStrikes) && canStrike(me, enemy)) {
                me.movesLeft -= Math.min(me.movesLeft, me.fullMoves() / 2);
                exchange(side, me, enemy);
            } else break;
            acted = true;
            checkEnd();
        }
        if (!acted) note(side, Step.IDLE, idleReason(side, me, enemy));
        if (outcome == null && me.has(Ability.REGENERATION) && me.heal(1) > 0) note(side, Step.REGENERATION, "odzyskane życie 1, zostało " + condition(me));
    }

    private void checkEnd() {
        if (attacker.alive() && defender.alive()) return;
        outcome = attacker.alive() ? Outcome.ATTACKER_WINS : defender.alive() ? Outcome.DEFENDER_WINS : Outcome.BOTH_DEAD;
    }

    private void walk(Side side, Fighter me) {
        int from = distance;
        while (distance > 1 && me.movesLeft > 0) {
            me.movesLeft -= Math.min(me.movesLeft, WALK_COST);
            distance--;
        }
        note(side, Step.WALK, "odległość " + from + " → " + distance);
    }

    private static boolean fightsHandToHand(Fighter f) {
        return f.melee() > 0 || f.reachesFlyers();
    }

    /** Czy może sam zacząć walkę wręcz. Kontratak nie ma tego ograniczenia. */
    private static boolean canStrike(Fighter me, Fighter enemy) {
        return fightsHandToHand(me) && (!enemy.type.flies() || me.type.flies() || me.reachesFlyers());
    }

    private static boolean canShoot(Fighter me, Fighter enemy) {
        return me.ranged() > 0 && me.ammo > 0 && me.sees(enemy);
    }

    private String idleReason(Side side, Fighter me, Fighter enemy) {
        if (me.ranged() > 0 && me.ammo > 0) return "nie widzi celu, do którego mógłby strzelać";
        if (!fightsHandToHand(me)) return me.type.ranged() > 0 && me.ammo == 0 ? "nie ma już amunicji, a wręcz nie walczy" : "nie ma czym atakować";
        if (side == Side.DEFENDER && !defenderStrikes) return "czeka, żeby odpowiedzieć na atak";
        if (distance == 1) return "nie sięgnie latającego przeciwnika";
        return side == Side.DEFENDER ? "stoi i czeka na atakującego" : "nie może zaatakować";
    }

    // --- czary i strzały ---

    private boolean castSpell(Side side, Fighter me, Fighter enemy) {
        if (me.spellUsed) return false;
        boolean visible = me.sees(enemy) || distance == 1;
        if (me.has(Ability.HEALING_SPELL) && me.fullHealth() - me.health() >= Math.min(rules.healing(), me.fullHealth() / 2)) {
            int healed = me.heal(rules.healing());
            if (healed == 0) return false;
            me.spellUsed = true;
            note(side, Step.SPELL, "Healing: odzyskane życie " + healed + ", zostało " + condition(me));
            return true;
        }
        if (enemy.has(Ability.MAGIC_IMMUNITY) || !visible) return false;
        Strikes.Wound w = new Strikes.Wound();
        if (me.has(Ability.DOOM_BOLT_SPELL)) {
            w.normal = rules.doomBolt();
            w.lines.add("Doom Bolt: pewne obrażenia " + w.normal);
        } else if (me.has(Ability.FIREBALL_SPELL) && fireballPays(me, enemy)) {
            strikes.area(w, me, enemy, "Fireball", rules.fireball());
        } else {
            return false;
        }
        me.spellUsed = true;
        land(side, Step.SPELL, w);
        return true;
    }

    /** Kula ognia zamiast strzału, gdy rzuca się za nią więcej kości ataku albo nie da się już strzelać. */
    private boolean fireballPays(Fighter me, Fighter enemy) {
        return !canShoot(me, enemy) || rules.fireball() * enemy.figures() > me.ranged() * me.figures();
    }

    private void shoot(Side side, Fighter me, Fighter enemy) {
        me.movesLeft -= Math.min(me.movesLeft, SHOT_COST);
        Kind kind = me.type.shot() == UnitType.Shot.MAGIC ? Kind.MAGIC : me.type.shot() == UnitType.Shot.BOULDER ? Kind.BOULDER : Kind.MISSILE;
        // Strzały opłacane maną nie podwajają się pod wpływem Haste.
        int shots = me.haste && !me.has(Ability.CASTER) ? Math.min(2, me.ammo) : 1;
        for (int i = 0; i < shots && enemy.alive(); i++) {
            me.ammo--;
            Strikes.Wound w = new Strikes.Wound();
            strikes.attack(w, me, enemy, kind, me.figures(), me.ranged(), strikes.chance(me, enemy, kind, distance, false));
            land(side, Step.SHOT, w);
        }
        enemy.received++;
    }

    // --- walka wręcz: kolejność z oryginału ---

    private void exchange(Side side, Fighter me, Fighter enemy) {
        Side foe = other(side);
        int blows = me.haste ? 2 : 1, replies = enemy.haste ? 2 : 1;
        for (int i = 0; i < blows; i++) shortRange(side, me, enemy);
        gaze(side, me, enemy);
        gaze(foe, enemy, me);
        int[] afraid = new int[2];
        if (me.has(Ability.FIRST_STRIKE) && !enemy.has(Ability.NEGATE_FIRST_STRIKE)) {
            afraid[0] = fear(foe, enemy, me);
            blow(side, me, enemy, afraid[0], false);
            afraid[1] = fear(side, me, enemy);
            blows--;
        } else {
            afraid[0] = fear(foe, enemy, me);
            afraid[1] = fear(side, me, enemy);
        }
        for (int i = 0; i < Math.max(blows, replies); i++) {
            // Obie strony uderzają naraz, więc obrażenia obu ciosów liczymy przed nałożeniem.
            Strikes.Wound mine = i < blows ? melee(me, enemy, afraid[0], false) : null;
            Strikes.Wound theirs = i < replies ? melee(enemy, me, afraid[1], true) : null;
            if (mine != null) land(side, Step.MELEE, mine);
            if (theirs != null) land(foe, Step.COUNTER, theirs);
        }
        enemy.received++;
    }

    /** Rzut albo zionięcie, tylko dla strony, która zaczęła. */
    private void shortRange(Side side, Fighter me, Fighter enemy) {
        Kind kind;
        int strength;
        if (me.thrown() > 0) {
            kind = Kind.THROWN;
            strength = me.thrown();
        } else if (me.fireBreath() > 0) {
            kind = Kind.FIRE_BREATH;
            strength = me.fireBreath();
        } else {
            kind = Kind.LIGHTNING_BREATH;
            strength = me.lightningBreath();
        }
        if (strength == 0 || !enemy.alive()) return;
        Strikes.Wound w = new Strikes.Wound();
        strikes.attack(w, me, enemy, kind, me.figures(), strength, strikes.chance(me, enemy, kind, distance, false));
        land(side, kind == Kind.THROWN ? Step.THROWN : Step.BREATH, w);
    }

    private void gaze(Side side, Fighter me, Fighter enemy) {
        if (!me.gazes() || !me.alive() || !enemy.alive()) return;
        Strikes.Wound w = new Strikes.Wound();
        strikes.gaze(w, me, enemy, distance);
        land(side, Step.GAZE, w);
    }

    /** Zwraca, ile figur celu nie zada ciosów do końca tego starcia. */
    private int fear(Side side, Fighter me, Fighter enemy) {
        if (!me.has(Ability.CAUSE_FEAR) || !me.alive() || !enemy.alive()) return 0;
        Strikes.Wound w = new Strikes.Wound();
        int afraid = strikes.fear(w, enemy);
        note(side, Step.FEAR, String.join("; ", w.lines), w.rolls);
        return afraid;
    }

    private void blow(Side side, Fighter me, Fighter enemy, int afraid, boolean counter) {
        Strikes.Wound w = melee(me, enemy, afraid, counter);
        if (w != null) land(side, Step.MELEE, w);
    }

    /** null, gdy nie ma kto albo kogo uderzyć. */
    private Strikes.Wound melee(Fighter me, Fighter enemy, int afraid, boolean counter) {
        int figures = me.figures() - afraid;
        if (figures <= 0 || me.melee() == 0 || !enemy.alive()) return null;
        Strikes.Wound w = new Strikes.Wound();
        strikes.attack(w, me, enemy, Kind.MELEE, figures, me.melee(), strikes.chance(me, enemy, Kind.MELEE, distance, counter));
        return w;
    }

    // --- skutki i opis ---

    private void land(Side side, Step step, Strikes.Wound w) {
        Fighter target = fighter(other(side)), me = fighter(side);
        target.hurt(w.normal, w.permanent);
        String text = String.join("; ", w.lines);
        if (w.total() > 0) text += ". Cel: " + condition(target);
        if (w.drained > 0) {
            int healed = me.alive() ? me.heal(w.drained) : 0;
            if (healed > 0) text += ". Odzyskane życie " + healed;
        }
        note(side, step, text, w.rolls);
    }

    private static String condition(Fighter f) {
        return f.alive() ? "figury " + f.figures() + ", życie " + f.health() + " z " + f.fullHealth() : "zniszczony";
    }

    private void note(Side side, Step step, String text) {
        note(side, step, text, List.of());
    }

    private void note(Side side, Step step, String text, List<String> rolls) {
        events.add(new Event(turn, side, step, text, List.copyOf(rolls)));
    }
}
