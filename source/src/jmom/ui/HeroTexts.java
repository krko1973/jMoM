package jmom.ui;

import java.util.ArrayList;
import java.util.List;
import jmom.city.Hero;
import jmom.config.Ability;
import jmom.config.HeroSkill;
import jmom.config.HeroType;
import jmom.game.Game;

/** Umiejętności bohatera opisane jednym krótkim zdaniem, z liczbą na jego obecnym poziomie. */
final class HeroTexts {
    /** icon: nazwa ikony; drawn: umiejętność wylosowana na początku gry. */
    record Line(String icon, String name, String text, boolean drawn) {}

    private HeroTexts() {}

    /** Najpierw umiejętności bohaterskie, bo to one odróżniają go w tej rozgrywce, potem zwykłe cechy. */
    static List<Line> lines(Game game, Hero h) {
        int level = game.heroLevel(h.experience);
        Hero.Stats stats = game.stats(h);
        List<Line> out = new ArrayList<>();
        if (stats.mana() > 0) {
            String spells = h.type.spells().isEmpty() ? "Czaruje w walce." : "Zna: " + String.join(", ", h.type.spells()) + ".";
            out.add(new Line("Caster", "Caster: " + stats.mana() + " many", spells, h.drawn(HeroSkill.CASTER)));
        }
        for (HeroSkill s : HeroSkill.values()) {
            if (s == HeroSkill.CASTER || !h.has(s)) continue;
            int bonus = h.bonus(s, level);
            out.add(new Line(s.label, s.label + (h.count(s) > 1 ? "*" : ""), text(s, bonus, game.config.hero.nobleGold()), h.drawn(s)));
        }
        for (Ability a : Ability.values()) {
            if (!h.type.abilities().containsKey(a)) continue;
            int value = a == Ability.THROWN || a == Ability.FIRE_BREATH ? stats.thrown() : h.type.abilities().get(a);
            String shown = a == Ability.SCOUTING ? a.label + " " + h.type.sight() : a.valued && value > 0 ? a.label + " " + value : a.label;
            out.add(new Line(a.label, shown, text(a, h.type), false));
        }
        return out;
    }

    private static String text(HeroSkill s, int bonus, int gold) {
        return switch (s) {
            case AGILITY -> "Obrona +" + bonus + ", rośnie z poziomem.";
            case ARCANE_POWER -> "Magiczny strzał +" + bonus + ", rośnie z poziomem.";
            case ARMSMASTER -> "Uczy oddziały obok: +" + bonus + " na turę.";
            case BLADEMASTER -> bonus < 10 ? "Trafia częściej od wyższego poziomu." : "Trafienie +" + bonus / 10 * 10 + "%, rośnie z poziomem.";
            case CASTER -> "";
            case CHARMED -> "Zawsze opiera się wrogim czarom.";
            case CONSTITUTION -> "Życie +" + bonus + ", rośnie z poziomem.";
            case LEADERSHIP -> bonus == 0 ? "Wzmocni grupę na wyższym poziomie." : "Atak całej grupy +" + bonus + ".";
            case LEGENDARY -> "Twoja chwała +" + bonus + ", rośnie z poziomem.";
            case LUCKY -> "Częściej trafia i blokuje, wróg pudłuje.";
            case MIGHT -> "Walka wręcz +" + bonus + ", rośnie z poziomem.";
            case NOBLE -> "Nie bierze żołdu, daje " + gold + " złota na turę.";
            case PRAYERMASTER -> "Odporność całej grupy +" + bonus + ".";
            case SAGE -> "Badania +" + bonus + " na turę, rośnie z poziomem.";
        };
    }

    private static String text(Ability a, HeroType type) {
        return switch (a) {
            case ARMOR_PIERCING -> "Połowa obrony wroga się nie liczy.";
            case FIRE_BREATH -> "Zionie ogniem przed ciosem, gdy atakuje.";
            case FIRST_STRIKE -> "Gdy atakuje, uderza pierwszy.";
            case FORESTER -> "Prowadzi grupę szybko przez las.";
            case HEALER -> "Leczy siebie i oddziały, z którymi idzie.";
            case ILLUSION -> "Obrona wroga nie działa na ten strzał.";
            case INVISIBILITY -> "Nie da się do niego strzelać.";
            case LIFE_STEAL -> "Strzał wysysa życie i leczy.";
            case MAGIC_IMMUNITY -> "Czary bojowe prawie nic mu nie robią.";
            case MISSILE_IMMUNITY -> "Strzały z łuków i proc są niegroźne.";
            case MOUNTAINEER -> "Prowadzi grupę szybko przez góry i wzgórza.";
            case PATHFINDING -> "Prowadzi grupę szybko przez każdy teren.";
            case POISON_TOUCH -> "Cios zatruwa: tyle rzutów na odporność.";
            case PURIFY -> "Oczyszcza skażoną ziemię.";
            case SCOUTING -> "Widzi na " + type.sight() + " pola dookoła.";
            case THROWN -> "Rzuca toporem przed ciosem, gdy atakuje.";
            case WIND_WALKING -> "Niesie całą grupę w powietrzu.";
            default -> a.effect == null ? "" : a.effect;
        };
    }
}
