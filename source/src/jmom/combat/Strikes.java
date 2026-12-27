package jmom.combat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringJoiner;
import jmom.config.Ability;
import jmom.config.CombatRules;
import jmom.core.Dice;

/** Rozstrzyga pojedyncze ataki. Niczego nie zmienia w jednostkach: zwraca obrażenia, które walka nakłada na koniec kroku. */
final class Strikes {
    /** Skutek ataku. drained: ile życia odzyska atakujący. lines: opis dla gracza, rolls: kości figura po figurze. */
    static final class Wound {
        int normal, permanent, drained;
        final List<String> lines = new ArrayList<>();
        final List<String> rolls = new ArrayList<>();

        int total() {
            return normal + permanent;
        }
    }

    private final CombatRules rules;
    private final Dice dice;

    Strikes(CombatRules rules, Dice dice) {
        this.rules = rules;
        this.dice = dice;
    }

    // --- szanse i obrona ---

    int chance(Fighter a, Fighter d, Kind kind, int distance, boolean counter) {
        int c = a.hit();
        if (!a.sees(d)) c -= 10;
        if (kind.suffersFromDistance()) {
            int penalty = rules.rangePenalty() * (distance / rules.rangeStep());
            c -= a.has(Ability.LONG_RANGE) ? Math.min(penalty, rules.longRangeMax()) : penalty;
        }
        if (counter) c -= 10 * (a.received / 2);
        return Math.max(rules.minimum(), Math.min(100, c));
    }

    /** Ile kości obrony ma jedna figura celu przeciw takiemu atakowi. */
    int shields(Fighter a, Fighter d, Kind kind) {
        int n = d.defense();
        if (kind != Kind.MELEE && d.has(Ability.LARGE_SHIELD)) n += rules.largeShield();
        boolean weapon = kind == Kind.MELEE || kind == Kind.MISSILE || kind == Kind.BOULDER;
        if (kind == Kind.LIGHTNING_BREATH || a.has(Ability.ARMOR_PIERCING) && (weapon || kind == Kind.MAGIC)) n /= 2;
        if (d.has(Ability.WEAPON_IMMUNITY) && !a.type.fantastic() && (weapon || kind == Kind.THROWN)) n = Math.max(n, rules.weaponImmunity());
        boolean immune = switch (kind) {
            case MISSILE -> d.has(Ability.MISSILE_IMMUNITY);
            case FIRE_BREATH -> d.has(Ability.FIRE_IMMUNITY) || d.has(Ability.MAGIC_IMMUNITY);
            case MAGIC, LIGHTNING_BREATH, GAZE -> d.has(Ability.MAGIC_IMMUNITY);
            default -> false;
        };
        if (immune) n = Math.max(n, rules.immunity());
        if (a.has(Ability.ILLUSION) && !d.has(Ability.ILLUSIONS_IMMUNITY)) n = 0;
        return n;
    }

    // --- zwykłe obrażenia ---

    /** Atak każdej figury z osobna, razem z tym, co niesie dotyk (trucizna, kamienienie, wysysanie, ogień). */
    void attack(Wound w, Fighter a, Fighter d, Kind kind, int figures, int strength, int chance) {
        int shields = shields(a, d, kind), hits = 0, blocked = 0, damage = 0;
        for (int f = 1; f <= figures; f++) {
            int[] roll = dice.tens(name(a), "trafienie, figura " + f, chance + "%", strength);
            int left = successes(roll, chance);
            hits += left;
            StringBuilder text = new StringBuilder("figura " + f + ": atak " + show(roll) + " → trafienia " + left);
            // Każda figura celu broni się osobno. Oryginał przyjmuje, że cios trafia zawsze w zdrową figurę.
            while (left > 0) {
                int[] guard = dice.tens(name(d), "obrona", d.block() + "%", shields);
                int stopped = Math.min(left, successes(guard, d.block()));
                blocked += stopped;
                left -= stopped;
                int taken = Math.min(left, d.figureHits());
                damage += taken;
                left -= taken;
                text.append("; obrona ").append(show(guard)).append(" → zatrzymane ").append(stopped).append(", obrażenia ").append(taken);
            }
            w.rolls.add(text.toString());
        }
        w.normal += damage;
        w.lines.add("figury " + figures + " × siła " + strength + ", szansa " + chance + "%, obrona " + shields + ": trafienia " + hits + ", zatrzymane "
                + blocked + ", obrażenia " + damage);
        touches(w, a, d, figures);
    }

    // --- dotyk ---

    private void touches(Wound w, Fighter a, Fighter d, int figures) {
        if (a.has(Ability.POISON_TOUCH)) poison(w, a, d, figures);
        if (a.has(Ability.STONING_TOUCH)) {
            int resist = d.resist() - a.type.value(Ability.STONING_TOUCH);
            if (stoneproof(d)) w.lines.add("kamienienie nie działa na cel");
            else w.permanent += deaths(w, d, "Stoning Touch", figures, resist);
        }
        if (a.has(Ability.LIFE_STEAL)) drain(w, a, d, figures);
        if (a.has(Ability.IMMOLATION)) for (int i = 0; i < figures; i++) area(w, a, d, "Immolation", rules.immolation());
    }

    private void poison(Wound w, Fighter a, Fighter d, int figures) {
        if (d.has(Ability.POISON_IMMUNITY)) {
            w.lines.add("trucizna nie działa na cel");
            return;
        }
        int count = figures * a.type.value(Ability.POISON_TOUCH);
        int failed = failures(w, d, "Poison Touch", count, d.resist());
        w.normal += failed;
        w.lines.add("trucizna: rzuty na odporność " + count + ", nieudane " + failed + ", obrażenia " + failed);
    }

    private void drain(Wound w, Fighter a, Fighter d, int figures) {
        if (d.has(Ability.DEATH_IMMUNITY) || d.has(Ability.MAGIC_IMMUNITY)) {
            w.lines.add("wysysanie życia nie działa na cel");
            return;
        }
        int resist = d.resist() - a.type.value(Ability.LIFE_STEAL);
        int[] roll = dice.tens(name(d), "odporność na Life Steal", resistChance(resist), figures);
        int damage = Arrays.stream(roll).map(r -> Math.max(0, r - resist)).sum();
        w.normal += damage;
        // Fandom: stwory odzyskują połowę zadanych obrażeń.
        w.drained += damage / 2;
        w.rolls.add("Life Steal, odporność " + resist + ": " + show(roll));
        w.lines.add("wysysanie życia: obrażenia " + damage + ", leczenie " + damage / 2);
    }

    // --- spojrzenia ---

    void gaze(Wound w, Fighter a, Fighter d, int distance) {
        if (a.has(Ability.DOOM_GAZE)) {
            int n = a.type.value(Ability.DOOM_GAZE);
            w.normal += n;
            w.lines.add("Doom Gaze: pewne obrażenia " + n);
            touches(w, a, d, 1);
        } else {
            // Ukryty atak o sile 1, do którego oryginał dołącza skutek spojrzenia.
            attack(w, a, d, Kind.GAZE, 1, 1, chance(a, d, Kind.GAZE, distance, false));
        }
        if (a.has(Ability.DEATH_GAZE)) {
            if (deathproof(d)) w.lines.add("Death Gaze nie działa na cel");
            else w.normal += deaths(w, d, "Death Gaze", d.figures(), d.resist() - a.type.value(Ability.DEATH_GAZE));
        }
        if (a.has(Ability.STONING_GAZE)) {
            if (stoneproof(d)) w.lines.add("kamienienie nie działa na cel");
            else w.permanent += deaths(w, d, "Stoning Gaze", d.figures(), d.resist() - a.type.value(Ability.STONING_GAZE));
        }
    }

    /** Każdy nieudany rzut kosztuje całą figurę. */
    private int deaths(Wound w, Fighter d, String what, int count, int resist) {
        int failed = failures(w, d, what, count, resist);
        w.lines.add(what + ": rzuty na odporność " + Math.max(0, resist) + ": " + count + ", nieudane " + failed + ", obrażenia " + failed * d.figureHits());
        return failed * d.figureHits();
    }

    /** Ile figur celu się przestraszyło. */
    int fear(Wound w, Fighter d) {
        if (deathproof(d)) {
            w.lines.add("strach nie działa na cel");
            return 0;
        }
        int failed = failures(w, d, "Cause Fear", d.figures(), d.resist());
        w.lines.add("rzuty na odporność " + d.resist() + ": " + d.figures() + ", przestraszone figury " + failed);
        return failed;
    }

    // --- obrażenia od czarów ---

    /** Osobny atak na każdą figurę. Figura nie straci więcej, niż ma życia. */
    void area(Wound w, Fighter a, Fighter d, String what, int strength) {
        if (d.has(Ability.MAGIC_IMMUNITY)) {
            w.lines.add(what + " nie działa na cel");
            return;
        }
        int shields = d.defense() + (d.has(Ability.LARGE_SHIELD) ? rules.largeShield() : 0);
        if (d.has(Ability.FIRE_IMMUNITY)) shields = Math.max(shields, rules.immunity());
        int damage = 0;
        for (int f = 1; f <= d.figures(); f++) {
            int[] roll = dice.tens(name(a), what + ", cel " + f, rules.hit() + "%", strength);
            int hits = successes(roll, rules.hit());
            int[] guard = dice.tens(name(d), "obrona", d.block() + "%", hits == 0 ? 0 : shields);
            int taken = Math.min(Math.max(0, hits - successes(guard, d.block())), f == 1 ? d.topHits() : d.figureHits());
            damage += taken;
            w.rolls.add(what + ", figura celu " + f + ": atak " + show(roll) + ", obrona " + show(guard) + " → obrażenia " + taken);
        }
        w.normal += damage;
        w.lines.add(what + ": siła " + strength + " w każdą z figur (" + d.figures() + "), obrona " + shields + ", obrażenia " + damage);
    }

    // --- pomocnicze ---

    private static boolean stoneproof(Fighter d) {
        return d.has(Ability.STONING_IMMUNITY) || d.has(Ability.MAGIC_IMMUNITY);
    }

    private static boolean deathproof(Fighter d) {
        return d.has(Ability.DEATH_IMMUNITY) || d.has(Ability.MAGIC_IMMUNITY);
    }

    private int failures(Wound w, Fighter d, String what, int count, int resist) {
        int[] roll = dice.tens(name(d), "odporność na " + what, resistChance(resist), count);
        w.rolls.add(what + ", odporność " + Math.max(0, resist) + ": " + show(roll));
        return (int) Arrays.stream(roll).filter(r -> r > resist).count();
    }

    private static String resistChance(int resist) {
        return Math.max(0, Math.min(100, resist * 10)) + "%";
    }

    /** Przy 30% udane są wyniki 8, 9 i 10. */
    private static int successes(int[] roll, int chance) {
        return (int) Arrays.stream(roll).filter(r -> r > 10 - chance / 10).count();
    }

    private static String show(int[] roll) {
        if (roll.length == 0) return "–";
        StringJoiner s = new StringJoiner(" ");
        for (int r : roll) s.add(String.valueOf(r));
        return s.toString();
    }

    private static String name(Fighter f) {
        return f.type.name();
    }
}
