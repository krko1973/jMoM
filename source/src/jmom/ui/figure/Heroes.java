package jmom.ui.figure;

import java.awt.Color;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import jmom.ui.figure.Beasts.Wings;
import jmom.ui.figure.Look.Beard;
import jmom.ui.figure.Look.Hair;
import jmom.ui.figure.Look.Mark;
import jmom.ui.figure.Person.Dress;
import jmom.ui.figure.Person.Hat;
import jmom.ui.figure.Person.Weapon;

/**
 * Wygląd 35 bohaterów według opisów z wiki Fandom. Wszyscy jadą konno (Fang na Doom Drake'u) i wiozą sztandar w kolorze gracza.
 * Kolejność: według chwały potrzebnej, żeby bohater przyszedł.
 */
final class Heroes {
    private static final Color LIGHT_BROWN = new Color(0xB07A48), BROWN = new Color(0x8D5B34), DARK_BROWN = new Color(0x5A3A28), BLOND = new Color(0xD8B870);
    private static final Color DARK_BLOND = new Color(0xB8935A), BLACK = new Color(0x2B2830), DARK_GREY = new Color(0x5A5D66), LIGHT_GREY = new Color(0xC4C6CC);
    private static final Color WHITE = new Color(0xE9E6E0), BLUE_GREY = new Color(0x7C8CA3);
    private static final int FAIR = 0xF2CFAE, TAN = 0xC98F5F, GOLD = 0xDDB04A, STEEL = 0xB4BECB, LEATHER = 0x6E4627;

    static final Map<String, Consumer<Brush>> ALL = create();

    private Heroes() {}

    private static Consumer<Brush> hero(Color horse, Race race, Dress dress, Hat hat, Weapon weapon, boolean shield, Look look) {
        return b -> {
            b.turn(-24, -46, -7, 1.1, () -> new Gear(b).standard());
            Beasts m = new Beasts(b);
            Color mane = horse.equals(WHITE) || horse.equals(LIGHT_GREY) ? new Color(0xF6F4EE) : horse.equals(new Color(GOLD)) ? new Color(0xF4DC8E) : Brush.dark(horse, 0.45);
            m.horse(horse, mane, null, Wings.NONE, true);
            m.saddle();
            b.at(0, -32, 0.9, 0.9, () -> new Person(b, race, dress, hat, weapon, shield, look).ride());
        };
    }

    private static Map<String, Consumer<Brush>> create() {
        Map<String, Consumer<Brush>> all = new LinkedHashMap<>();
        Race man = Race.HIGH_MAN;
        // chwała 0
        all.put("Brax the Dwarf", hero(new Color(GOLD), Race.DWARF, Dress.CLOTH, Hat.HORNED_CAP, Weapon.AXE, true,
                Look.of(0xE8B78E, 0xF2EFE8, Hair.SHORT).shirt(0xB8322E, GOLD).legs(0x5C4A3A, LEATHER).eyes(0xFFF0A0).mark(Mark.EARRING)));
        all.put("Gunther the Barbarian", hero(BLOND, Race.BARBARIAN, Dress.CLOTH, Hat.WINGED, Weapon.AXE, false,
                Look.of(0xE2A878, 0xE0B858, Hair.LONG).shirt(0xE2A878, GOLD).legs(0x2F62B5, LEATHER).mark(Mark.NECKLACE)));
        all.put("Zaldron the Sage", hero(DARK_GREY, man, Dress.MAGE_ROBE, Hat.NONE, Weapon.POWER, false,
                Look.of(0xE8C0A0, 0xBFC0C4, Hair.BALD).shirt(0x3A5FA8, 0xDDE4F0).beard(Beard.LONG).power(0x6FB4FF)));
        all.put("B'Shan the Dervish", hero(LIGHT_BROWN, Race.NOMAD, Dress.WHITE_ROBE, Hat.WRAPPED, Weapon.BOW, false,
                Look.of(TAN, 0x2E2420, Hair.SHORT).shirt(0x3468B8, GOLD).beard(Beard.GOATEE).hat(0x7A4C94).metal(STEEL)));
        all.put("Rakir the Beastmaster", hero(DARK_GREY, man, Dress.CLOTH, Hat.NONE, Weapon.FALCON, false,
                Look.of(0xC98F63, 0x241E20, Hair.LONG).shirt(0xC98F63, LEATHER).legs(0x7A5232, 0xC98F63).mark(Mark.HEADBAND).hat(0xB8563A).size(1.04, 1)));
        all.put("Valana the Bard", hero(DARK_BLOND, man, Dress.CLOTH, Hat.NONE, Weapon.LUTE, false,
                Look.of(FAIR, 0xC8452A, Hair.LONG).shirt(0x58B84A, GOLD).legs(0x7A5A3C, 0x3468B8).size(0.88, 0.96)));
        all.put("Bahgtru the Orc Warrior", hero(BROWN, Race.ORC, Dress.CLOTH, Hat.NONE, Weapon.AXE, false,
                Look.of(0xE2A698, 0x8E8E90, Hair.BALD).shirt(0x74408E, GOLD).legs(0xB0342E, LEATHER).eyes(0xFF3A2A).mark(Mark.SNOUT).size(1.28, 1)));
        all.put("Serena the Healer", hero(LIGHT_BROWN, man, Dress.WHITE_ROBE, Hat.BERET, Weapon.HOLY, false,
                Look.of(FAIR, 0x231E26, Hair.SHORT).shirt(0x7E4AA0, GOLD).hat(0x5A3A34).mark(Mark.EARRING).size(0.88, 0.98)));
        all.put("Shuri the Huntress", hero(LIGHT_BROWN, man, Dress.CLOTH, Hat.NONE, Weapon.BOW, false,
                Look.of(0xC48A5A, 0xEBCB6A, Hair.LONG).shirt(0x86B8E0, 0xE8F0F8).legs(0x55585F, LEATHER).mark(Mark.HEADBAND).hat(0x2F62B5).size(0.9, 0.98)));
        all.put("Theria the Thief", hero(BLOND, man, Dress.LEATHER, Hat.NONE, Weapon.DAGGERS, false,
                Look.of(FAIR, 0x8CC8EC, Hair.LONG).shirt(0x2C5A98, STEEL).legs(0x24406C, 0x24406C).mark(Mark.HEADBAND).hat(0x1E3558).size(0.88, 0.98)));
        // chwała 5
        all.put("Greyfairer the Druid", hero(WHITE, man, Dress.HIDE_ROBE, Hat.LEAVES, Weapon.NATURE, false,
                Look.of(0xE8B78E, 0xB08A4A, Hair.LONG).shirt(0x8658A4, 0xA9D08E).beard(Beard.GOATEE).mark(Mark.TATTOO)));
        all.put("Taki the War Monk", hero(BLUE_GREY, man, Dress.PLATE, Hat.BANDS, Weapon.FISTS, false,
                Look.of(0xF6E6D8, 0x3A7AD8, Hair.PONYTAIL).shirt(0x9AA6B4, 0xD0483A).legs(0x4A4E5C, 0xF6E6D8).metal(0x8C98A8)));
        all.put("Reywind the Warrior Mage", hero(DARK_BLOND, man, Dress.PLATE, Hat.BIRD, Weapon.SWORD, true,
                Look.of(0xE0AE86, 0x5A3E28, Hair.SHORT).shirt(0x8A95A6, 0xD02A3A).hat(0x6F7F96).cape(0x7A2A34)));
        all.put("Malleus the Magician", hero(new Color(0x8E3E2C), man, Dress.MAGE_ROBE, Hat.NONE, Weapon.FIRE, false,
                Look.of(0xF0BC98, 0xD8301E, Hair.WILD).shirt(0x84202C, GOLD).beard(Beard.FULL).eyes(0xFF4A2A).cape(0x6A3A90)));
        all.put("Tumu the Assassin", hero(BLACK, Race.NOMAD, Dress.WHITE_ROBE, Hat.WRAPPED, Weapon.SPEAR, false,
                Look.of(0x6E4630, 0x1E1816, Hair.SHORT).shirt(0xA6D49A, GOLD).beard(Beard.NONE).hat(0x8CC4EA).mark(Mark.NECKLACE)));
        // chwała 10
        all.put("Jaer the Wind Mage", hero(DARK_BLOND, Race.HIGH_ELF, Dress.CLOTH, Hat.NONE, Weapon.POWER, false,
                Look.of(FAIR, 0xF0D070, Hair.WILD).shirt(0xD8E4F0, GOLD).legs(0x2F62B5, LEATHER).cape(0xC0322E).power(0x9CE0FF).mark(Mark.JEWEL)));
        all.put("Marcus the Ranger", hero(LIGHT_BROWN, man, Dress.LEATHER, Hat.FEATHER_CAP, Weapon.LONGBOW, false,
                Look.of(0xE8B78E, 0xC23E1E, Hair.SHORT).shirt(0x4E8038, 0xF6F3EC).legs(0x3E6630, LEATHER).beard(Beard.FULL).hat(0x4E8038).cape(0x2F5AA0)));
        all.put("Fang the Draconian", b -> {
            b.turn(-26, -46, -10, 1.1, () -> new Gear(b).standard());
            new Beasts(b).dragon(new Color(0x7A4A9A), false);
            b.at(2, -36, 0.86, 0.86, () -> new Person(b, Race.DRACONIAN, Dress.PLATE, Hat.HELM, Weapon.SWORD, true,
                    Look.of(0x4E9A6A, 0x2F6B4A, Hair.BALD).metal(GOLD)).ride());
            b.turn(66, -72, 88, 1, () -> new Gear(b).flame(1.1));
        });
        all.put("Morgana the Witch", hero(BLACK, man, Dress.MAGE_ROBE, Hat.NONE, Weapon.DOOM, false,
                Look.of(0xF8E0CC, 0xF0D880, Hair.LONG).shirt(0x2E2838, 0xB05CFF).mark(Mark.EARRING).cape(0x4A2A62).size(0.88, 1)));
        all.put("Aureus the Golden One", hero(new Color(GOLD), man, Dress.PLATE, Hat.STEEL_CAP, Weapon.SWORD, true,
                Look.of(0xF0C860, 0xF8E090, Hair.SHORT).shirt(0xE8BC4E, 0xFFF0B8).legs(0xD8A83E, 0xD8A83E).metal(0xF0CC66).hat(0xE8BC4E).eyes(0xFFE070).cape(0xB8862A)));
        // chwała 20
        all.put("Shin Bo the Ninja", hero(BLACK, man, Dress.CLOTH, Hat.MASK, Weapon.BLADE, false,
                Look.of(0xE8C090, 0x1E1816, Hair.SHORT).shirt(0x4A3426, 0x2A1E18).legs(0x4A3426, 0x2E211A).hat(0x4A3426)));
        all.put("Spyder the Rogue", hero(DARK_BLOND, man, Dress.CLOTH, Hat.FEATHER_CAP, Weapon.BLADE, false,
                Look.of(0xE8B78E, 0x7A6450, Hair.LONG).shirt(0x8E4AB8, 0xFF8AB8).legs(0x6A6E78, LEATHER).beard(Beard.GOATEE).hat(0x2F62B5)));
        all.put("Shalla the Amazon", hero(DARK_BROWN, man, Dress.PLATE, Hat.ROMAN, Weapon.AXE, true,
                Look.of(FAIR, 0xB8965A, Hair.LONG).shirt(0xC4CEDA, GOLD).legs(0x9CCB86, LEATHER).size(0.94, 1.02)));
        all.put("Yramrag the Warlock", hero(BLOND, man, Dress.MAGE_ROBE, Hat.NONE, Weapon.POWER, false,
                Look.of(0xE0B898, 0xF4F4F6, Hair.WILD).shirt(0x6E3E98, 0xD8C8FF).mark(Mark.EYE_PATCH, Mark.SCAR).power(0xA8B8FF)));
        all.put("Mystic X the Unknown", hero(BROWN, man, Dress.MAGE_ROBE, Hat.SHROUD, Weapon.POWER, false,
                Look.of(0x3A3E50, 0x1E1816, Hair.BALD).shirt(0x2F559E, GOLD).hat(0x2F559E).eyes(0x3CDCEC).cape(0x24427E).power(0x3CDCEC)));
        // chwała 40
        all.put("Aerie the Illusionist", hero(LIGHT_BROWN, man, Dress.MAGE_ROBE, Hat.NONE, Weapon.MASK, false,
                Look.of(0xF8DCC0, 0xF2D468, Hair.SHORT).shirt(0xF2B02E, 0xE0561E).cape(0xE8702A).power(0xFFC23A).size(0.82, 0.86)));
        all.put("Deth Stryke the Swordsman", hero(BLUE_GREY, man, Dress.PLATE, Hat.OPEN_PLUME, Weapon.GREATSWORD, false,
                Look.of(0xD8A888, 0x4A4240, Hair.SHORT).shirt(0x6A717E, 0x9AA3B0).legs(0x565C68, 0x474C56).metal(0x7C8492).hat(0x7C8492).beard(Beard.STUBBLE).mark(Mark.EYE_PATCH)));
        all.put("Elana the Priestess", hero(LIGHT_GREY, man, Dress.WHITE_ROBE, Hat.NONE, Weapon.HOLY, false,
                Look.of(0xFBE4D0, 0xF8ECB8, Hair.LONG).shirt(0xF2EFE8, 0x4A8AE0).mark(Mark.HEADBAND).hat(0x4A8AE0).size(0.86, 0.96)));
        all.put("Roland the Paladin", hero(LIGHT_GREY, man, Dress.MAIL, Hat.NONE, Weapon.SWORD, true,
                Look.of(0xE8B78E, 0x6A4528, Hair.SHORT).shirt(0xF0EDE6, GOLD).legs(0x9AA4B2, 0x59616E).beard(Beard.GOATEE).shield(0x2F62B5)));
        all.put("Mortu the Black Knight", hero(BLACK, man, Dress.PLATE, Hat.RAM, Weapon.SWORD, true,
                Look.of(0x3A3A44, 0x1E1816, Hair.BALD).shirt(0x34343E, 0x8A8A9A).legs(0x2C2C36, 0x24242C).metal(0x3E3E4A).hat(0x34343E).eyes(0xFF5A3A).cape(0x24202C).shield(0x6E3A98)));
        all.put("Ravashack the Necromancer", hero(new Color(0x201C26), man, Dress.MAGE_ROBE, Hat.NONE, Weapon.POWER, false,
                Look.of(0xC8C4A8, 0xF2F2F0, Hair.LONG).shirt(0x5A3480, 0x9CE08A).beard(Beard.LONG).eyes(0x8CFF6A).cape(0x3A2256).power(0x8CFF6A)));
        all.put("Alorra the Elven Archer", hero(LIGHT_BROWN, Race.HIGH_ELF, Dress.HIDE_ROBE, Hat.NONE, Weapon.LONGBOW, false,
                Look.of(0xF6DCC8, 0x9AD4F4, Hair.LONG).shirt(0xF08CB8, 0xFFE4F0).mark(Mark.BLACK_EYES)));
        all.put("Sir Harold the Knight", hero(BROWN, man, Dress.MAIL, Hat.STEEL_CAP, Weapon.SWORD, true,
                Look.of(0xE0AE8A, 0xA8A4A0, Hair.SHORT).shirt(0x98A2B0, GOLD).legs(0x7C8694, 0x59616E).beard(Beard.MUSTACHE).shield(0xC02E2A)));
        all.put("Warrax the Chaos Warrior", hero(BLACK, man, Dress.PLATE, Hat.CHAOS, Weapon.BLADE, true,
                Look.of(0x5A1E22, 0x1E1816, Hair.BALD).shirt(0xB02A2A, 0xFFB43A).legs(0x8E2226, 0x7A1C20).metal(0xC23430).hat(0xB02A2A).eyes(0xFFE060).cape(0x5E3488).shield(0x8E1E22).size(1.08, 1.04)));
        // tylko czar Incarnation
        all.put("Torin the Chosen", hero(DARK_GREY, man, Dress.PLATE, Hat.NONE, Weapon.BLADE, true,
                Look.of(0xE8B78E, 0x6A4528, Hair.LONG).shirt(0xC8D2DE, 0x4FB8FF).legs(0xA8B4C2, 0x8C98A8).metal(0xDCE4EC).eyes(0xFFFFFF).cape(0xF2EFE8).mark(Mark.THIRD_EYE).size(1.08, 1.05)));
        return Collections.unmodifiableMap(all);
    }
}
