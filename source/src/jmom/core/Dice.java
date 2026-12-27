package jmom.core;

import java.util.Random;

/** Jedyne źródło losowości w rozgrywce. Każdy rzut trafia do dziennika. */
public final class Dice {
    private final Random random;
    private final Journal journal;

    public Dice(long seed, Journal journal) {
        this.random = new Random(seed);
        this.journal = journal;
    }

    /** Rzut 1..100; zdarzenie następuje, gdy wynik nie przekracza szansy. */
    public boolean percent(String place, String what, int chance) {
        int roll = random.nextInt(100) + 1;
        boolean happened = roll <= chance;
        journal.roll(place, what, Math.max(0, Math.min(100, chance)) + "%", String.valueOf(roll), happened);
        return happened;
    }

    /** Losowa liczba z przedziału 1..max. */
    public int oneTo(String place, String what, int max) {
        int roll = random.nextInt(max) + 1;
        journal.roll(place, what, "1–" + max, String.valueOf(roll), true);
        return roll;
    }
}
