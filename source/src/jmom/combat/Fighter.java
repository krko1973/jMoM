package jmom.combat;

import jmom.config.Ability;
import jmom.config.CombatRules;
import jmom.config.Level;
import jmom.config.UnitType;

/** Jednostka w trakcie walki: cechy z poziomem i premiami oraz to, co się zużywa. */
public final class Fighter {
    public final UnitType type;
    public final Level level;
    public final boolean haste;
    private final CombatRules rules;
    private int damage;
    /** Część obrażeń, której nie da się wyleczyć: skamienienie. */
    private int irreversible;
    int ammo;
    /** Ruch w połówkach punktu, jak w oryginale. */
    int movesLeft;
    boolean spellUsed;
    /** Ile razy zaatakowano jednostkę w bieżącym ruchu przeciwnika. */
    int received;

    Fighter(Setup s, CombatRules rules) {
        type = s.type();
        level = s.level();
        haste = s.haste();
        this.rules = rules;
        ammo = type.ammo();
        movesLeft = fullMoves();
    }

    public boolean has(Ability a) {
        return type.has(a);
    }

    private int value(Ability a) {
        return type.value(a);
    }

    // --- stan ---

    /** Życie jednej zdrowej figury. */
    public int figureHits() {
        return type.hits() + level.hits();
    }

    public int fullHealth() {
        return figureHits() * type.figures();
    }

    public int health() {
        return fullHealth() - damage;
    }

    public int figures() {
        return (health() + figureHits() - 1) / figureHits();
    }

    /** Życie pierwszej figury, tej która przyjmuje ciosy. */
    public int topHits() {
        return health() == 0 ? 0 : health() - (figures() - 1) * figureHits();
    }

    public boolean alive() {
        return health() > 0;
    }

    void hurt(int normal, int permanent) {
        int taken = Math.min(health(), normal + permanent);
        damage += taken;
        irreversible = Math.min(damage, irreversible + permanent);
    }

    /** Zwraca, ile życia naprawdę wróciło. */
    int heal(int points) {
        int healed = Math.max(0, Math.min(points, damage - irreversible));
        damage -= healed;
        return healed;
    }

    // --- cechy liczone razem z poziomem ---

    private int attack(int base) {
        return base == 0 ? 0 : base + level.attack();
    }

    public int melee() {
        return type.melee() == 0 ? 0 : attack(type.melee()) + value(Ability.HOLY_BONUS);
    }

    public int ranged() {
        return attack(type.ranged());
    }

    public int thrown() {
        return attack(value(Ability.THROWN));
    }

    public int fireBreath() {
        return attack(value(Ability.FIRE_BREATH));
    }

    public int lightningBreath() {
        return attack(value(Ability.LIGHTNING_BREATH));
    }

    public int defense() {
        return type.defense() + level.defense() + value(Ability.HOLY_BONUS);
    }

    public int resist() {
        return type.resist() + level.resist() + value(Ability.HOLY_BONUS) + value(Ability.RESISTANCE_TO_ALL) + (has(Ability.LUCKY) ? 1 : 0);
    }

    /** Szansa trafienia w procentach, bez premii i kar zależnych od celu. */
    public int hit() {
        return rules.hit() + type.hit() + level.hit() + (has(Ability.LUCKY) ? 10 : 0);
    }

    public int block() {
        return rules.block() + (has(Ability.LUCKY) ? 10 : 0);
    }

    public int fullMoves() {
        return type.moves() * 2 * (haste ? 2 : 1);
    }

    public int movesLeft() {
        return movesLeft;
    }

    public int ammo() {
        return ammo;
    }

    boolean gazes() {
        return has(Ability.STONING_GAZE) || has(Ability.DEATH_GAZE) || has(Ability.DOOM_GAZE);
    }

    /** Rzut, zionięcie albo spojrzenie: z nimi jednostka naziemna może zaatakować latającą. */
    boolean reachesFlyers() {
        return thrown() > 0 || fireBreath() > 0 || lightningBreath() > 0 || gazes();
    }

    boolean sees(Fighter other) {
        return !other.has(Ability.INVISIBILITY) || has(Ability.ILLUSIONS_IMMUNITY);
    }
}
