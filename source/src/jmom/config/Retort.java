package jmom.config;

import java.util.Map;
import java.util.Set;

/** Zdolność czarodzieja i księgi, których wymaga przy tworzeniu postaci. */
public record Retort(String name, int cost, String text, Map<Magic, Integer> books, int inOne, int realms, int each) {
    public static final String MYRRAN = "Myrran";
    public static final String WARLORD = "Warlord";
    public static final String MANA_FOCUSING = "Mana Focusing";
    public static final String FAMOUS = "Famous";
    public static final String CHARISMATIC = "Charismatic";
    /** Obie dają to samo i nie sumują się. */
    public static final Set<String> RELIGIOUS = Set.of("Divine Power", "Infernal Power");
    private static final Set<String> WORKING = Set.of(MYRRAN, MANA_FOCUSING, FAMOUS, CHARISMATIC, "Divine Power", "Infernal Power");

    /** Czy zdolność już wpływa na rozgrywkę. Reszta czeka na czary, walkę i bohaterów. */
    public boolean works() {
        return WORKING.contains(name);
    }

    public boolean allowed(Map<Magic, Integer> owned) {
        for (var need : books.entrySet()) if (owned.getOrDefault(need.getKey(), 0) < need.getValue()) return false;
        if (owned.values().stream().noneMatch(n -> n >= inOne) && inOne > 0) return false;
        return owned.values().stream().filter(n -> n >= each).count() >= realms;
    }

    /** Wymagania słowami; pusty tekst, gdy ich nie ma. */
    public String needs() {
        if (inOne > 0) return "księgi jednej magii: " + inOne;
        if (realms > 0) return "różne magie: " + realms + ", ksiąg w każdej: " + each;
        StringBuilder s = new StringBuilder();
        for (Magic m : Magic.values()) {
            if (books.containsKey(m)) s.append(s.isEmpty() ? "księgi " : ", ").append(m.label).append(": ").append(books.get(m));
        }
        return s.toString();
    }
}
