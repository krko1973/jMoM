package jmom.core;

import java.util.Random;
import java.util.StringJoiner;
import java.util.function.IntUnaryOperator;

/** Jedyne źródło losowości w rozgrywce. Każdy rzut trafia do dziennika. */
public final class Dice {
    /** Dla liczby ścianek zwraca wynik od 1 do tej liczby. */
    private final IntUnaryOperator source;
    private final Journal journal;

    public Dice(long seed, Journal journal) {
        Random random = new Random(seed);
        this.source = sides -> random.nextInt(sides) + 1;
        this.journal = journal;
    }

    /** Kości o znanych wynikach: odtwarzanie walk krok po kroku. */
    public Dice(IntUnaryOperator source, Journal journal) {
        this.source = source;
        this.journal = journal;
    }

    /** Rzut 1..100; zdarzenie następuje, gdy wynik nie przekracza szansy. */
    public boolean percent(String place, String what, int chance) {
        int roll = source.applyAsInt(100);
        boolean happened = roll <= chance;
        int hit = Math.max(0, Math.min(100, chance));
        journal.roll(place, what, hit + "%", String.valueOf(roll), happened);
        journal.chance(new Journal.Roll(place, what, 100, hit, roll));
        return happened;
    }

    /** Jak percent, ale szansa jest w dziesiątych częściach procentu, a kostka ma 1000 ścianek. */
    public boolean tenths(String place, String what, int chance) {
        int roll = source.applyAsInt(1000);
        boolean happened = roll <= chance;
        journal.roll(place, what, chance / 10 + (chance % 10 == 0 ? "" : "," + chance % 10) + "%", roll + " z 1000", happened);
        journal.chance(new Journal.Roll(place, what, 1000, chance, roll));
        return happened;
    }

    /** Losowa liczba z przedziału 1..max. */
    public int oneTo(String place, String what, int max) {
        int roll = source.applyAsInt(max);
        journal.roll(place, what, "1–" + max, String.valueOf(roll), true);
        return roll;
    }

    /** Garść kości dziesięciościennych, w dzienniku jako jeden wpis z wszystkimi wynikami. */
    public int[] tens(String place, String what, String chance, int count) {
        int[] rolls = new int[count];
        if (count == 0) return rolls;
        StringJoiner text = new StringJoiner(" ");
        for (int i = 0; i < count; i++) {
            rolls[i] = source.applyAsInt(10);
            text.add(String.valueOf(rolls[i]));
        }
        journal.roll(place, what, chance, text.toString(), true);
        return rolls;
    }
}
