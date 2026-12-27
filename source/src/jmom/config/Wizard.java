package jmom.config;

import java.util.List;
import java.util.Map;

/** Czarodziej: gotowy z czarodzieje.ini albo złożony przez gracza. */
public record Wizard(String name, Map<Magic, Integer> books, List<String> retorts) {
    public Wizard {
        books = Map.copyOf(books);
        retorts = List.copyOf(retorts);
    }

    public int bookCount() {
        return books.values().stream().mapToInt(Integer::intValue).sum();
    }

    public boolean has(String retort) {
        return retorts.contains(retort);
    }

    /** Myrran zaczyna na Myrrorze, każdy inny na Arcanusie. */
    public Plane plane() {
        return has(Retort.MYRRAN) ? Plane.MYRROR : Plane.ARCANUS;
    }

    public Wizard named(String other) {
        return new Wizard(other, books, retorts);
    }
}
