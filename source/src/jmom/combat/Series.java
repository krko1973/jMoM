package jmom.combat;

import jmom.config.CombatRules;
import jmom.core.Dice;
import jmom.core.Journal;

/** Wynik wielu walk tych samych jednostek. health: średni procent życia, jaki zostaje stronie po walce. */
public record Series(int fights, int attackerWins, int defenderWins, int draws, int bothDead, double turns, double attackerHealth, double defenderHealth) {
    public static Series run(CombatRules rules, Setup attacker, Setup defender, boolean defenderStrikes, int fights, long seed) {
        int[] outcomes = new int[Duel.Outcome.values().length];
        double turns = 0, a = 0, d = 0;
        for (int i = 0; i < fights; i++) {
            Duel duel = new Duel(rules, attacker, defender, defenderStrikes, new Dice(seed + i, new Journal()));
            duel.playToEnd();
            outcomes[duel.outcome().ordinal()]++;
            turns += duel.turn();
            a += 100.0 * duel.attacker.health() / duel.attacker.fullHealth();
            d += 100.0 * duel.defender.health() / duel.defender.fullHealth();
        }
        return new Series(fights, outcomes[Duel.Outcome.ATTACKER_WINS.ordinal()], outcomes[Duel.Outcome.DEFENDER_WINS.ordinal()],
                outcomes[Duel.Outcome.DRAW.ordinal()], outcomes[Duel.Outcome.BOTH_DEAD.ordinal()], turns / fights, a / fights, d / fights);
    }
}
