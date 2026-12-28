package jmom.city;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import jmom.config.Ability;
import jmom.config.HeroSkill;
import jmom.config.HeroType;
import jmom.config.Level;
import jmom.config.UnitType;
import jmom.core.Dice;

/** Bohater w jednej rozgrywce: umiejętności wylosowane na początku, doświadczenie i to, czy komuś służy. */
public final class Hero {
    public enum State { WOLNY, W_SLUZBIE, POLEGL }

    /** Wartości na danym poziomie razem z umiejętnościami. thrown: rzut albo zionięcie, 0, gdy go nie ma; hit w procentach. */
    public record Stats(int melee, int ranged, int thrown, int defense, int resist, int hits, int hit, int mana) {}

    public final HeroType type;
    private final Map<HeroSkill, Integer> skills = new EnumMap<>(HeroSkill.class);
    private final Set<HeroSkill> drawn = EnumSet.noneOf(HeroSkill.class);
    /** Dopóki służy, doświadczenie zbiera jego oddział (Unit), a tu wraca przy odejściu. */
    public int experience;
    public State state = State.WOLNY;

    public Hero(HeroType type) {
        this.type = type;
        skills.putAll(type.skills());
    }

    /** Losuje dodatkowe umiejętności. Gdy trafi na taką, której nie da się już dodać, losuje jeszcze raz, jak w oryginale. */
    public void draw(Dice dice) {
        if (type.picks() == 0) return;
        List<HeroSkill> list = type.pool().skills();
        for (int left = type.picks(); left > 0; ) {
            HeroSkill s = list.get(dice.oneTo(type.name(), "Losowana umiejętność z listy " + type.pool().label, list.size()) - 1);
            if (count(s) >= s.limit) continue;
            skills.merge(s, 1, Integer::sum);
            drawn.add(s);
            left--;
        }
    }

    public Map<HeroSkill, Integer> skills() {
        return Collections.unmodifiableMap(skills);
    }

    public boolean drawn(HeroSkill s) {
        return drawn.contains(s);
    }

    public int count(HeroSkill s) {
        return skills.getOrDefault(s, 0);
    }

    public boolean has(HeroSkill s) {
        return count(s) > 0;
    }

    /** Premia umiejętności na poziomie liczonym od 0. */
    public int bonus(HeroSkill s, int level) {
        return s.bonus(level + 1, count(s));
    }

    public int upkeep() {
        return has(HeroSkill.NOBLE) ? 0 : type.upkeep();
    }

    /** Bez premii, które działają tylko w bitwie dla całej grupy: Leadership i Prayermaster. */
    public Stats stats(int level, Level bonus, int baseHit) {
        int lucky = has(HeroSkill.LUCKY) ? 1 : 0;
        int arcane = type.shot() == UnitType.Shot.MAGIC ? bonus(HeroSkill.ARCANE_POWER, level) : 0;
        int thrown = Math.max(type.abilities().getOrDefault(Ability.THROWN, 0), type.abilities().getOrDefault(Ability.FIRE_BREATH, 0));
        return new Stats(type.melee() + bonus.attack() + bonus(HeroSkill.MIGHT, level),
                type.shot() == null ? 0 : type.ranged() + bonus.attack() + arcane,
                thrown == 0 ? 0 : thrown + bonus.attack(),
                type.defense() + bonus.defense() + bonus(HeroSkill.AGILITY, level),
                type.resist() + bonus.resist() + lucky,
                type.hits() + bonus.hits() + bonus(HeroSkill.CONSTITUTION, level),
                baseHit + bonus.hit() + bonus(HeroSkill.BLADEMASTER, level) / 10 * 10 + lucky * 10,
                (int) Math.floor((type.mana() + 2.5 * count(HeroSkill.CASTER)) * (level + 1)));
    }
}
