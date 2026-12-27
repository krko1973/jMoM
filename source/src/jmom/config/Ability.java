package jmom.config;

/** Cecha jednostki pod nazwą z oryginału. Opis mówi, co robi w walce; null, gdy nic w niej nie zmienia. */
public enum Ability {
    ARMOR_PIERCING("Armor Piercing", false, "połowa obrony celu, wręcz i na odległość"),
    CAUSE_FEAR("Cause Fear", false, "figury wroga, które nie zdadzą rzutu na odporność, nie zadają ciosów"),
    COLD_IMMUNITY("Cold Immunity", false, null),
    DEATH_GAZE("Death Gaze", true, "spojrzenie zabija figury, które nie zdadzą rzutu na odporność"),
    DEATH_IMMUNITY("Death Immunity", false, "chroni przed strachem, Death Gaze i Life Steal"),
    DOOM_BOLT_SPELL("Doom Bolt Spell", true, "raz na walkę pewne obrażenia"),
    DOOM_GAZE("Doom Gaze", true, "spojrzenie zadaje pewne obrażenia"),
    FIRE_BREATH("Fire Breath", true, "zionie ogniem przed ciosem, gdy sam atakuje"),
    FIRE_IMMUNITY("Fire Immunity", false, "obrona 50 przeciw ogniowi"),
    FIREBALL_SPELL("Fireball Spell", true, "raz na walkę kula ognia, osobno w każdą figurę"),
    FIRST_STRIKE("First Strike", false, "gdy sam atakuje, uderza przed kontratakiem"),
    HEALING_SPELL("Healing Spell", true, "raz na walkę leczy"),
    HOLY_BONUS("Holy Bonus", true, "premia do ataku wręcz, obrony i odporności"),
    ILLUSION("Illusion", false, "obrona celu nie działa"),
    ILLUSIONS_IMMUNITY("Illusions Immunity", false, "widzi niewidzialnych, a Illusion na niego nie działa"),
    IMMOLATION("Immolation", false, "każdy atak parzy ogniem wszystkie figury celu"),
    INVISIBILITY("Invisibility", false, "nie można do niego strzelać, a ataki trafiają o 10 punktów rzadziej"),
    LARGE_SHIELD("Large Shield", false, "obrona +2 przeciw strzałom, rzutom, zionięciom i czarom"),
    LIFE_STEAL("Life Steal", true, "dotyk wysysa życie i leczy atakującego"),
    LIGHTNING_BREATH("Lightning Breath", true, "zionie błyskawicą przed ciosem, połowa obrony celu"),
    LONG_RANGE("Long Range", false, "kara za odległość najwyżej 10 punktów"),
    LUCKY("Lucky", false, "trafienie i blok +10 punktów, odporność +1"),
    MAGIC_IMMUNITY("Magic Immunity", false, "obrona 50 przeciw magii i zionięciom; czary, strach i kamienienie nie działają"),
    MISSILE_IMMUNITY("Missile Immunity", false, "obrona 50 przeciw łukom i procom"),
    NEGATE_FIRST_STRIKE("Negate First Strike", false, "First Strike przeciw niemu nie działa"),
    POISON_IMMUNITY("Poison Immunity", false, "trucizna nie działa"),
    POISON_TOUCH("Poison Touch", true, "każda atakująca figura zatruwa: tyle rzutów na odporność celu"),
    REGENERATION("Regeneration", false, "co turę odzyskuje 1 życie"),
    RESISTANCE_TO_ALL("Resistance to All", true, "premia do odporności"),
    STONING_GAZE("Stoning Gaze", true, "spojrzenie zamienia w kamień figury, które nie zdadzą rzutu na odporność"),
    STONING_IMMUNITY("Stoning Immunity", false, "kamienienie nie działa"),
    STONING_TOUCH("Stoning Touch", true, "dotyk zamienia w kamień"),
    THROWN("Thrown", true, "rzuca przed ciosem, gdy sam atakuje"),
    WEAPON_IMMUNITY("Weapon Immunity", false, "obrona najmniej 10 przeciw zwykłej broni"),

    CASTER("Caster", true, null),
    CONSTRUCTION("Construction", false, null),
    CREATE_OUTPOST("Create Outpost", false, null),
    CREATE_UNDEAD("Create Undead", false, null),
    DISPEL_EVIL("Dispel Evil", false, null),
    FORESTER("Forester", false, null),
    HEALER("Healer", false, null),
    MELD("Meld", false, null),
    MERGING("Merging", false, null),
    MOUNTAINEER("Mountaineer", false, null),
    NON_CORPOREAL("Non-Corporeal", false, null),
    PATHFINDING("Pathfinding", false, null),
    PLANE_SHIFT("Plane Shift", false, null),
    PURIFY("Purify", false, null),
    SCOUTING("Scouting", false, null),
    SUMMON_DEMONS("Summon Demons", true, null),
    TELEPORTING("Teleporting", false, null),
    TRANSPORT("Transport", true, null),
    WALL_CRUSHER("Wall Crusher", false, null),
    WEB_SPELL("Web Spell", false, null),
    WIND_WALKING("Wind Walking", false, null);

    public final String label;
    /** Czy w pliku po dwukropku musi stać liczba. */
    public final boolean valued;
    public final String effect;

    Ability(String label, boolean valued, String effect) {
        this.label = label;
        this.valued = valued;
        this.effect = effect;
    }

    public static Ability byLabel(String label) {
        for (Ability a : values()) if (a.label.equals(label)) return a;
        return null;
    }
}
