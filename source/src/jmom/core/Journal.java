package jmom.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Dziennik karty technicznej: kroki tury i rzuty kostką w kolejności wykonania. */
public final class Journal {
    public enum Kind { FAZA, KROK, RZUT }

    /** chance i result są wypełnione tylko dla rzutów. */
    public record Entry(int turn, String phase, Kind kind, String place, String text, String chance, String result, boolean happened) {}

    private final List<Entry> entries = new ArrayList<>();
    private int turn;
    private String phase = "START";

    public void turn(int turn) {
        this.turn = turn;
    }

    public void phase(String phase, String text) {
        this.phase = phase;
        entries.add(new Entry(turn, phase, Kind.FAZA, "", text, "", "", false));
    }

    public void step(String place, String text) {
        entries.add(new Entry(turn, phase, Kind.KROK, place, text, "", "", false));
    }

    void roll(String place, String text, String chance, String result, boolean happened) {
        entries.add(new Entry(turn, phase, Kind.RZUT, place, text, chance, result, happened));
    }

    public List<Entry> entries() {
        return Collections.unmodifiableList(entries);
    }

    public String toText() {
        StringBuilder sb = new StringBuilder("tura\tfaza\trodzaj\tmiejsce\topis\tszansa\twynik\tnastąpiło\n");
        for (Entry e : entries) {
            sb.append(e.turn).append('\t').append(e.phase).append('\t').append(e.kind).append('\t').append(e.place).append('\t')
                    .append(e.text).append('\t').append(e.chance).append('\t').append(e.result).append('\t')
                    .append(e.kind == Kind.RZUT ? (e.happened ? "tak" : "nie") : "").append('\n');
        }
        return sb.toString();
    }
}
