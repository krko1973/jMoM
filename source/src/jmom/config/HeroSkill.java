package jmom.config;

import java.util.List;

/** Umiejętność, którą mają tylko bohaterowie. Rośnie z poziomem; wersja z gwiazdką daje o połowę więcej. */
public enum HeroSkill {
    AGILITY("Agility", true, false, 2, 1), ARCANE_POWER("Arcane Power", false, true, 2, 1), ARMSMASTER("Armsmaster", true, false, 2, 2),
    BLADEMASTER("Blademaster", true, false, 2, 5), CASTER("Caster", false, true, Integer.MAX_VALUE, 2.5), CHARMED("Charmed", true, true, 1, 0),
    CONSTITUTION("Constitution", true, false, 2, 1), LEADERSHIP("Leadership", true, false, 2, 1 / 3.0), LEGENDARY("Legendary", true, false, 2, 3),
    LUCKY("Lucky", true, true, 1, 0), MIGHT("Might", true, false, 2, 1), NOBLE("Noble", true, true, 1, 0),
    PRAYERMASTER("Prayermaster", false, true, 2, 1), SAGE("Sage", false, true, 2, 3);

    /** Lista, z której bohater losuje dodatkowe umiejętności. */
    public enum Pool {
        ANY("Any"), FIGHTER("Fighter"), MAGE("Mage");

        public final String label;

        Pool(String label) {
            this.label = label;
        }

        public List<HeroSkill> skills() {
            return List.of(HeroSkill.values()).stream().filter(s -> this == ANY || (this == FIGHTER ? s.fighter : s.mage)).toList();
        }
    }

    public final String label;
    private final boolean fighter;
    private final boolean mage;
    /** Ile razy można ją mieć. Druga oznacza wersję z gwiazdką, a Caster za każdym razem powiększa manę. */
    public final int limit;
    private final double perLevel;

    HeroSkill(String label, boolean fighter, boolean mage, int limit, double perLevel) {
        this.label = label;
        this.fighter = fighter;
        this.mage = mage;
        this.limit = limit;
        this.perLevel = perLevel;
    }

    /** Premia na poziomie liczonym od 1, zaokrąglona w dół; count: 1 zwykła, 2 z gwiazdką. */
    public int bonus(int level, int count) {
        double factor = count <= 0 ? 0 : this == CASTER ? count : count == 1 ? 1 : 1.5;
        return (int) Math.floor(perLevel * level * factor + 1e-9);
    }

    public static HeroSkill byLabel(String label) {
        for (HeroSkill s : values()) if (s.label.equals(label)) return s;
        return null;
    }
}
