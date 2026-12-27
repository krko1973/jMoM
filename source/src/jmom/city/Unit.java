package jmom.city;

import jmom.config.Race;
import jmom.world.WorldMap.Pos;

/** Oddział zwykłych jednostek na mapie albo w mieście. Zjada 1 żywności na turę i chodzi o jedno pole. */
public final class Unit {
    public static final String SETTLERS = "Settlers";

    public final String name;
    public final int goldUpkeep;
    public final Race race;
    public Pos pos;
    public int experience;
    public boolean moved;
    /** Cel marszu albo null. Drogę wyznacza się na nowo przy każdym kroku, bo po drodze odkrywa się teren. */
    public Pos target;
    /** Rozkaz „Zostań”: oddział stoi i nie czeka na decyzję, dopóki nie dostanie celu. */
    public boolean staying;
    /** Ile pól powinno jeszcze zostać według drogi wyznaczonej przy rozkazie. */
    public int planned;

    public Unit(String name, int goldUpkeep, Race race, Pos pos) {
        this.name = name;
        this.goldUpkeep = goldUpkeep;
        this.race = race;
        this.pos = pos;
    }

    public boolean settlers() {
        return name.equals(SETTLERS);
    }
}
