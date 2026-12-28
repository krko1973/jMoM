package jmom.ui.figure;

import java.awt.Color;

/** Wygląd rasy: skóra, włosy albo grzywa, spodnie, sylwetka. bare: bez koszuli, w przepasce. */
enum Race {
    BARBARIAN("Barbarian", 0xE2A878, 0xA8481F, 0x6B4A2E, 1.12, 1.04, 1, true, 0x7A5233),
    BEASTMAN("Beastmen", 0x8A5E3C, 0x5A3A24, 0x8A5E3C, 1.14, 1.04, 1.08, true, 0x6B4A30),
    DARK_ELF("Dark Elf", 0x9A83BE, 0xEDEAF4, 0x3A3348, 0.92, 1.06, 1, false, 0x33303E),
    DRACONIAN("Draconian", 0x4E9A6A, 0x2F6B4A, 0x4E9A6A, 1, 1.02, 1.05, true, 0x55606B),
    DWARF("Dwarf", 0xE8B78E, 0xB4602A, 0x5C4A3A, 1.26, 0.76, 1.12, false, 0x7A5A3A),
    GNOLL("Gnoll", 0xB98F56, 0x5E4226, 0x5A4630, 1.02, 1.02, 1.08, false, 0x6B4A30),
    HALFLING("Halfling", 0xE8B78E, 0x7A4A24, 0x8A6B45, 0.86, 0.68, 1.12, false, 0x9A6B3C),
    HIGH_ELF("High Elf", 0xF2CFAE, 0xEBCB6A, 0x6E7A58, 0.92, 1.08, 1, false, 0xD9D2C2),
    HIGH_MAN("High Men", 0xE8B78E, 0x6A4528, 0x7C6A4C, 1, 1, 1, false, 0x8D5B34),
    KLACKON("Klackon", 0x7A4A3A, 0x4A2A24, 0x7A4A3A, 0.98, 1.02, 1.1, true, 0x6B4A30),
    LIZARDMAN("Lizardmen", 0x86A544, 0xC8803A, 0x86A544, 1.06, 1, 1.05, true, 0x6B5A40),
    NOMAD("Nomad", 0xC98F5F, 0x2E2420, 0xB9A47C, 0.98, 1, 1, false, 0x5A3A28),
    ORC("Orc", 0xB4573F, 0x2C2230, 0x4A4038, 1.16, 0.94, 1.1, false, 0x4A3C36),
    TROLL("Troll", 0x7F9F5E, 0x3B2A3C, 0x6B5A44, 1.38, 1.16, 1.3, true, 0x4A3C36),
    CENTAUR("", 0xD9A070, 0x5A3420, 0x7A4E30, 1.05, 1, 1, true, 0x7A4E30),
    MINOTAUR("", 0xA8663E, 0x4A2E1E, 0x4A2E1E, 1.5, 1.22, 1.35, true, 0x7A4E30),
    // Stwory
    SKELETON("", 0xE6DDC4, 0xE6DDC4, 0xE6DDC4, 0.86, 1.02, 1.05, true, 0x2B2830),
    ZOMBIE("", 0x8FA07A, 0x4A4438, 0x5E5648, 1.02, 1, 1.08, true, 0),
    GHOUL("", 0x6FA04E, 0x3E5A30, 0x5A4A38, 0.96, 0.92, 1.2, true, 0),
    WEREWOLF("", 0x7A6A5E, 0x4A3E38, 0x7A6A5E, 1.2, 1.08, 1.2, true, 0),
    DEMON("", 0xC0506E, 0x5A2238, 0xC0506E, 1.2, 1.1, 1.15, true, 0),
    GARGOYLE("", 0x8E959C, 0x6A7078, 0x8E959C, 1.16, 1, 1.15, true, 0),
    ANGEL("", 0xF4D6B8, 0xF2D272, 0xE9E4D8, 1, 1.08, 1, false, 0),
    GIANT("", 0xD9A47C, 0x5A3A24, 0x8A5A38, 1.42, 1.2, 1.05, false, 0),
    GENIE("", 0x4F8FD0, 0x1E2A44, 0x4F8FD0, 1.4, 1.12, 1.15, true, 0),
    SPRITE("", 0xF2CFAE, 0x3E7AE0, 0xF2CFAE, 0.74, 0.8, 1.3, false, 0);

    final String prefix;
    final Color skin, hair, trousers, horse;
    final double w, h, head;
    final boolean bare;

    Race(String prefix, int skin, int hair, int trousers, double w, double h, double head, boolean bare, int horse) {
        this.prefix = prefix;
        this.skin = new Color(skin);
        this.hair = new Color(hair);
        this.trousers = new Color(trousers);
        this.w = w;
        this.h = h;
        this.head = head;
        this.bare = bare;
        this.horse = new Color(horse);
    }

    /** Pysk zwierzęcia zamiast ludzkiej twarzy: hełm nie zakrywa wtedy całej głowy. */
    boolean beastHead() {
        return switch (this) {
            case BEASTMAN, MINOTAUR, DRACONIAN, GNOLL, KLACKON, LIZARDMAN, WEREWOLF, DEMON, GARGOYLE -> true;
            default -> false;
        };
    }

    boolean scaly() {
        return this == DRACONIAN || this == LIZARDMAN;
    }
}
