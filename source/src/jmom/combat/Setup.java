package jmom.combat;

import jmom.config.GameConfig;
import jmom.config.Level;
import jmom.config.UnitType;

/** Jedna strona pojedynku przed walką. */
public record Setup(UnitType type, Level level, boolean haste) {
    /** Poprawia poziom: stwory go nie mają, a niektóre jednostki zaczynają od Regular. */
    public static Setup of(GameConfig config, UnitType type, Level wanted, boolean haste) {
        if (type.fantastic()) return new Setup(type, Level.NONE, haste);
        int lowest = 0;
        if (type.fromRegular()) while (!config.levels.get(lowest).name().equals(UnitType.REGULAR)) lowest++;
        return new Setup(type, config.levels.get(Math.max(lowest, config.levels.indexOf(wanted))), haste);
    }
}
