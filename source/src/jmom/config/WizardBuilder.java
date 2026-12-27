package jmom.config;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Składanie własnego czarodzieja z punktów, według zasad oryginału. */
public final class WizardBuilder {
    private final GameConfig config;
    private final Map<Magic, Integer> books = new EnumMap<>(Magic.class);
    private final List<String> retorts = new ArrayList<>();

    public WizardBuilder(GameConfig config) {
        this.config = config;
    }

    public int books(Magic m) {
        return books.getOrDefault(m, 0);
    }

    public boolean has(String retort) {
        return retorts.contains(retort);
    }

    public int left() {
        return config.start.picks() - books.values().stream().mapToInt(Integer::intValue).sum()
                - retorts.stream().mapToInt(r -> config.retorts.get(r).cost()).sum();
    }

    /** Powód, dla którego nie można dołożyć księgi, albo null. */
    public String cannotAdd(Magic m) {
        if (m == Magic.LIFE && books(Magic.DEATH) > 0 || m == Magic.DEATH && books(Magic.LIFE) > 0) return "Life i Death wykluczają się";
        return left() < 1 ? "Brak punktów" : null;
    }

    public void add(Magic m) {
        String why = cannotAdd(m);
        if (why != null) throw new IllegalArgumentException(why);
        books.merge(m, 1, Integer::sum);
    }

    /** Oddaje księgę. Zdolności, które straciły przez to wymagania, też odpadają. */
    public void remove(Magic m) {
        if (books(m) == 0) return;
        books.computeIfPresent(m, (k, n) -> n == 1 ? null : n - 1);
        retorts.removeIf(r -> !config.retorts.get(r).allowed(books));
    }

    /** Powód, dla którego nie można wziąć zdolności, albo null. */
    public String cannotTake(Retort r) {
        if (!r.allowed(books)) return "Wymaga: " + r.needs();
        if (retorts.size() >= GameConfig.MAX_RETORTS) return "Najwyżej " + GameConfig.MAX_RETORTS + " zdolności";
        return left() < r.cost() ? "Za mało punktów, koszt " + r.cost() : null;
    }

    public void toggle(Retort r) {
        if (retorts.remove(r.name())) return;
        String why = cannotTake(r);
        if (why != null) throw new IllegalArgumentException(why);
        retorts.add(r.name());
    }

    public Wizard build(String name) {
        return new Wizard(name, books, retorts);
    }
}
