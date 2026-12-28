package jmom.city;

import jmom.config.Race;
import jmom.world.WorldMap.Pos;

/** Oddział zwykłych jednostek albo bohater. Zwykły zjada 1 żywności na turę, bohater nie je. Na razie każdy chodzi o jedno pole. */
public final class Unit {
    public static final String SETTLERS = "Settlers";

    public final String name;
    public final int goldUpkeep;
    /** null u bohatera. */
    public final Race race;
    /** null u zwykłego oddziału. */
    public final Hero hero;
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
        this.hero = null;
        this.pos = pos;
    }

    public Unit(Hero hero, Pos pos) {
        this.name = hero.type.name();
        this.goldUpkeep = hero.upkeep();
        this.race = null;
        this.hero = hero;
        this.pos = pos;
        this.experience = hero.experience;
    }

    public boolean settlers() {
        return name.equals(SETTLERS);
    }
}
