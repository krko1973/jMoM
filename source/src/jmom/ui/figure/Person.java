package jmom.ui.figure;

import static jmom.ui.figure.Brush.*;

import java.awt.Color;

/** Postać dwunożna dowolnej rasy, pieszo albo w siodle. Patrzy w prawo, broń trzyma z przodu. */
final class Person {
    enum Weapon { SPEAR, SWORD, BOW, LONGBOW, HALBERD, PIKE, PICK, NATURE, HOLY, FIRE, DOOM, GREATSWORD, HAMMER, JAVELIN, SLING, DAGGERS, CLUB, LANCE, REINS, FISTS }

    enum Dress { CLOTH, LEATHER, MAIL, PLATE, APRON, HIDE_ROBE, WHITE_ROBE, MAGE_ROBE, DARK_LEATHER, GREEN_CLOTH }

    enum Hat { NONE, CAP, HELM, PLUMED, HORNED, HOOD, FEATHERS, MITRE, WIZARD }

    private final Brush b;
    private final Gear gear;
    private final Race race;
    private final Dress dress;
    private final Hat hat;
    private final Weapon weapon;
    private final boolean shield;
    private final double w, h;
    private final Color shirt, sleeve, glove;

    Person(Brush b, Race race, Dress dress, Hat hat, Weapon weapon, boolean shield) {
        this.b = b;
        this.gear = new Gear(b);
        this.race = race;
        this.dress = dress;
        this.hat = hat;
        this.weapon = weapon;
        this.shield = shield;
        w = race.w;
        h = race.h;
        boolean heavy = dress == Dress.MAIL || dress == Dress.PLATE;
        shirt = switch (dress) {
            case CLOTH -> race.bare ? race.skin : light(race.trousers, 0.25);
            case LEATHER, APRON -> race.bare ? race.skin : new Color(0x8B6A3E);
            case MAIL -> race == Race.HIGH_ELF ? new Color(0x9DB59A) : race == Race.DARK_ELF ? new Color(0x5B5470) : race == Race.ORC ? IRON : MAIL;
            case PLATE -> race == Race.DARK_ELF ? new Color(0x655C80) : race == Race.ORC ? new Color(0x6A6A74) : STEEL;
            case HIDE_ROBE -> new Color(0x9A7448);
            case WHITE_ROBE -> new Color(0xE6DFCF);
            case MAGE_ROBE -> dark(b.banner, 0.3);
            case DARK_LEATHER -> new Color(0x7A2430);
            case GREEN_CLOTH -> new Color(0x6E8048);
        };
        sleeve = race.bare && !robe() ? race.skin : shirt;
        glove = heavy && !race.bare ? LEATHER : race.skin;
    }

    private boolean robe() {
        return dress == Dress.HIDE_ROBE || dress == Dress.WHITE_ROBE || dress == Dress.MAGE_ROBE;
    }

    private boolean heavy() {
        return dress == Dress.MAIL || dress == Dress.PLATE;
    }

    void walk() {
        behind();
        if (robe()) robeSkirt();
        else if (race == Race.DRACONIAN) hangingLegs();
        else legs();
        upper();
    }

    /** W siodle: jedna noga z przodu, miejsce siedzenia około (0, -32). */
    void ride() {
        if (heavy()) b.part(blob(-8, -69, 4, -69, 2, -40, -12, -26, -30, -24, -22, -44), dark(b.banner, 0.22));
        if (race == Race.DRACONIAN) wings(0.6);
        Color cloth = race.bare || !heavy() ? race.trousers : MAIL, boot = boot();
        b.at(0, -4 + 34 * (1 - h) * 0.4, 1, 1, () -> {
            b.part(limb(2, -32, 7.4, 14, -20, 5.6), cloth);
            b.part(limb(14, -20, 5.6, 10, -4, 4.4), boot);
            b.part(blob(5, -6, 14, -7, 21, -2, 19, 1, 5, 1), boot);
        });
        b.at(0, 34 * (h - 1) * 0.9, 1, 1, this::upper);
    }

    /** Sam tułów z rękami i głową, dla centaurów. */
    void bust() {
        upper();
    }

    private Color boot() {
        return race == Race.HALFLING || race.bare ? race == Race.BARBARIAN || race == Race.CENTAUR ? LEATHER : race.skin : heavy() ? IRON : LEATHER;
    }

    private void behind() {
        if (race == Race.DRACONIAN) wings(0.82);
        if (race.scaly()) {
            b.part(blob(-6, -36, -18, -26, -30, -18, -44, -20, -52, -30, -42, -10, -26, -6, -10, -18, 2, -30), race.skin);
        }
        if (race == Race.GNOLL || race == Race.BEASTMAN) b.part(blob(-9, -36, -20, -32, -27, -18, -23, -12, -16, -22, -8, -28), race.hair);
        if (heavy() && !race.bare && race != Race.ORC && race != Race.DWARF) {
            b.at(0, 0, w, h, () -> b.part(blob(-10, -69, 10, -69, 12, -40, 11, -14, 0, -9, -14, -9, -23, -13, -18, -42), dark(b.banner, 0.22)));
        }
        if (weapon == Weapon.JAVELIN) for (int i = 0; i < 3; i++) {
            double shift = i * 4;
            b.turn(-14 + shift, -50, -14, 1, () -> gear.spear(48, 26));
        }
    }

    private void wings(double k) {
        Color c = dark(race.skin, 0.12);
        b.at(7 * w, -58 * h, -k * 0.72, k * 0.86, () -> gear.batWing(dark(c, 0.25)));
        b.at(-7 * w, -58 * h, k, k, () -> gear.batWing(c));
    }

    private void legs() {
        Color cloth = heavy() && !race.bare ? dark(MAIL, 0.1) : race.trousers, boot = boot();
        boolean hooves = race == Race.BEASTMAN || race == Race.MINOTAUR;
        b.at(0, 0, w, h, () -> {
            b.part(limb(-6, -37, 7, -10, -17, 5), dark(cloth, 0.18));
            b.part(limb(-10, -17, 5.4, -11, -5, 4.4), dark(boot, 0.15));
            b.part(limb(6, -37, 7.4, 9, -18, 5.4), cloth);
            b.part(limb(9, -18, 5.8, 10, -5, 4.6), boot);
            if (hooves) {
                b.part(poly(-16, -6, -7, -6, -5, 1, -17, 1), INK);
                b.part(poly(5, -6, 15, -6, 17, 1, 4, 1), INK);
            } else {
                b.part(blob(-16, -6, -8, -8, -3, -3, -4, 1, -16, 1), dark(boot, 0.15));
                b.part(blob(5, -7, 13, -8, 20, -3, 19, 1, 5, 1), boot);
            }
            if (race.scaly() || race == Race.KLACKON || race == Race.TROLL) for (int i = 0; i < 3; i++) {
                b.part(poly(9 + i * 4, -2, 13 + i * 4, 1, 9 + i * 4, 1), BONE);
            }
        });
    }

    /** Nogi w locie: ugięte, palce w dół. */
    private void hangingLegs() {
        b.at(0, 0, w, h, () -> {
            for (int i = 0; i < 2; i++) {
                double x = i * 11;
                Color c = i == 0 ? dark(race.skin, 0.2) : race.skin;
                b.part(limb(-5 + x, -37, 7, -6 + x * 1.2, -19, 5), c);
                b.part(limb(-6 + x * 1.2, -19, 5, -15 + x * 1.2, -7, 3.8), c);
                b.part(blob(-18 + x * 1.2, -9, -12 + x * 1.2, -8, -10 + x * 1.2, 2, -15 + x * 1.2, 5, -19 + x * 1.2, 0), c);
            }
        });
    }

    private void robeSkirt() {
        b.at(0, 0, w, h, () -> {
            b.part(blob(3, -5, 12, -6, 19, -2, 17, 1, 3, 1), boot());
            b.part(blob(-11, -44, 11, -44, 15, -24, 18, -4, 8, -1, -4, -3, -16, -1, -19, -5, -15, -24), shirt);
            b.line(dark(shirt, 0.35), 1.2, -6, -36, -9, -6);
            b.line(dark(shirt, 0.35), 1.2, 5, -36, 9, -5);
            b.line(dress == Dress.HIDE_ROBE ? LEATHER : GOLD, 2, -18, -6, -4, -4.5, 8, -2.6, 17, -5);
        });
    }

    private void upper() {
        if (weapon == Weapon.BOW || weapon == Weapon.LONGBOW) quiver();
        if (race == Race.KLACKON) {
            arm(9, -50, 20, -42, 24, -34, race.skin, 0.7);
            arm(-9, -50, -20, -42, -22, -34, race.skin, 0.7);
        }
        b.at(0, 0, w, h, this::torso);
        pose();
    }

    private void torso() {
        b.part(blob(-14, -66, -7, -72, 7, -72, 14, -66, 12, -50, 12, -34, 0, -30, -12, -34, -12, -50), shirt);
        if (race.bare && !robe()) {
            Color belly = race == Race.BARBARIAN || race == Race.CENTAUR ? race.skin : light(race.skin, 0.25);
            if (race == Race.KLACKON || race.scaly()) {
                b.part(blob(-7, -68, 8, -68, 9, -50, 8, -34, 0, -32, -7, -34, -8, -50), belly);
                for (int i = 0; i < 4; i++) b.line(dark(belly, 0.35), 1.1, -6, -62 + i * 7, 1, -60 + i * 7, 8, -62 + i * 7);
            } else {
                b.line(dark(belly, 0.35), 1.4, -8, -57, -2, -55, 1, -57, 4, -55, 10, -57);
                b.line(dark(belly, 0.35), 1.2, 1, -55, 1, -44);
            }
            if (race != Race.CENTAUR) {
                b.part(poly(-12, -44, 12, -44, 14, -26, 6, -29, 1, -21, -5, -29, -13, -25), race == Race.BARBARIAN ? new Color(0x8A6A48) : b.banner);
            }
            if (heavy() || race == Race.TROLL) b.part(limb(-11, -66, 2, 10, -46, 2), LEATHER);
            if (heavy() && race != Race.TROLL) b.part(blob(-9, -68, 0, -64, 10, -68, 11, -54, 0, -48, -10, -54), dress == Dress.PLATE ? STEEL : MAIL);
            if (race == Race.BARBARIAN || race == Race.CENTAUR) b.part(limb(-11, -66, 2.4, 10, -46, 2.4), b.banner);
        } else if (dress == Dress.APRON) {
            b.part(blob(-7, -66, 8, -66, 10, -48, 11, -24, 0, -21, -10, -24, -9, -48), LEATHER);
            b.part(blob(-9, -70, 0, -66, 9, -70, 10, -64, 3, -60, 0, -52, -3, -60, -10, -64), b.banner);
        } else if (dress == Dress.WHITE_ROBE) {
            b.part(poly(-8, -71, -2, -71, 0, -26, -7, -26), b.banner);
            b.part(poly(5, -71, 10, -70, 11, -26, 4, -26), b.banner);
        } else if (dress == Dress.HIDE_ROBE) {
            b.part(blob(-13, -68, 0, -72, 13, -68, 12, -60, 0, -55, -13, -59), race.beastHead() ? b.banner : new Color(0x6B4A2E));
            b.part(poly(-3, -44, 5, -44, 7, -20, 1, -24, -5, -19), b.banner);
        } else if (dress == Dress.MAGE_ROBE) {
            b.part(poly(-4, -71, 6, -71, 4, -30, -2, -30), light(b.banner, 0.12));
            b.line(GOLD, 1.5, -4, -70, -2, -31);
            b.line(GOLD, 1.5, 6, -70, 4, -31);
        } else {
            b.part(blob(-8, -70, 8, -70, 9, -50, 10, -28, 0, -25, -10, -28, -9, -50),
                    dress == Dress.DARK_LEATHER || dress == Dress.GREEN_CLOTH ? shirt : b.banner);
            if (dress == Dress.DARK_LEATHER || dress == Dress.GREEN_CLOTH) b.part(poly(-9, -70, 9, -70, 6, -62, 0, -59, -6, -62), b.banner);
        }
        b.part(limb(-11, -44, 2.2, 11, -44, 2.2), dress == Dress.WHITE_ROBE ? GOLD : LEATHER);
        b.part(box(-2.2, -47, 5, 6), GOLD);
    }

    private void quiver() {
        b.at(0, 0, w, h, () -> {
            for (int i = 0; i < 3; i++) {
                b.line(WOOD, 1.3, -14 + i * 2.8, -72, -17 + i * 2.8, -84);
                b.part(poly(-19 + i * 2.8, -89, -15.5 + i * 2.8, -89, -15 + i * 2.8, -82, -18 + i * 2.8, -82), BONE);
            }
            b.part(limb(-14, -72, 4.2, -7, -46, 3.6), LEATHER);
        });
    }

    // --- ręce i broń ---

    /** Ręka od barku przez łokieć do dłoni; punkty w proporcjach zwykłego człowieka. */
    private void arm(double sx, double sy, double ex, double ey, double hx, double hy, Color c, double k) {
        double t = k * (0.45 + 0.55 * w);
        b.part(limb(sx * w, sy * h, 5.4 * t, ex * w, ey * h, 4.4 * t), c);
        b.part(limb(ex * w, ey * h, 4.5 * t, hx * w, hy * h, 3.4 * t), heavy() && !race.bare ? dark(c, 0.08) : c);
        b.part(oval(hx * w, hy * h, 3.7 * t, 3.7 * t), glove);
    }

    private void rightArm(double ex, double ey, double hx, double hy) {
        arm(13, -64, ex, ey, hx, hy, sleeve, 1);
        pad(13);
    }

    private void leftArm(double ex, double ey, double hx, double hy) {
        arm(-13, -64, ex, ey, hx, hy, sleeve, 1);
        pad(-13);
    }

    private void pad(double x) {
        if (heavy()) b.part(oval(x * w, -66 * h, 6.8 * w, 5.8 * h), race == Race.TROLL || race == Race.ORC ? IRON : STEEL);
    }

    /** Broń przed dłonią, a na rękojeści zaciśnięte palce. */
    private void hold(double hx, double hy, double degrees, double k, Runnable what) {
        b.turn(hx * w, hy * h, degrees, k, what);
        fist(hx, hy, degrees);
    }

    private void fist(double hx, double hy, double degrees) {
        double t = 0.45 + 0.55 * w;
        b.turn(hx * w, hy * h, degrees, t, () -> {
            for (int i = 0; i < 3; i++) b.part(limb(-2.6, -2.6 + i * 2.6, 1.5, 2.8, -2.6 + i * 2.6, 1.5), glove);
        });
    }

    private void pose() {
        double k = 0.4 + 0.3 * (w + h);
        switch (weapon) {
            case BOW, LONGBOW -> {
                head();
                double s = weapon == Weapon.LONGBOW ? 1.3 : 1;
                rightArm(22, -62, 33, -62);
                double hx = 33 * w, hy = -62 * h, tip = 34 * k * s, tx = hx - 13 * k;
                double[] limbs = {tx, hy - tip, hx - 1, hy - tip * 0.62, hx + 2, hy - tip * 0.25, hx + 1, hy, hx + 2, hy + tip * 0.25, hx - 1, hy + tip * 0.62, tx, hy + tip};
                b.rod(race == Race.HIGH_ELF ? GOLD : WOOD, 2.6, limbs);
                double sx = -1 * w, sy = -61 * h;
                b.line(new Color(0xE9E2CF), 0.9, tx, hy - tip, sx, sy, tx, hy + tip);
                b.rod(new Color(0xC9A56B), 1, sx, sy, hx + 9, hy);
                b.part(poly(hx + 8, hy - 3.4, hx + 16, hy, hx + 8, hy + 3.4), STEEL);
                fist(33, -62, 0);
                leftArm(-20, -56, -1, -61);
                fist(-1, -61, 0);
            }
            case HALBERD, PIKE, GREATSWORD, HAMMER -> {
                head();
                rightArm(23, -54, 20, -46);
                leftArm(-15, -46, 7, -32);
                double lx = 20 * w, ly = -46 * h, rx = 7 * w, ry = -32 * h, angle = Math.toDegrees(Math.atan2(lx - rx, ry - ly)) * (weapon == Weapon.PIKE ? 1 : 0.8);
                Runnable what = switch (weapon) {
                    case HALBERD -> gear::halberd;
                    case PIKE -> () -> gear.spear(86, 38);
                    case HAMMER -> gear::hammer;
                    default -> () -> gear.sword(62, 1.5);
                };
                b.turn(lx, ly, angle, k, what);
                fist(20, -46, angle);
                fist(7 + (weapon == Weapon.PIKE ? 0 : 2), -32, angle);
            }
            case JAVELIN -> {
                rightArm(24, -58, 33, -66);
                head();
                leftArm(-24, -78, -17, -100);
                hold(-17, -100, 80, k, () -> gear.spear(52, 40));
            }
            case SLING -> {
                leftArm(-21, -52, -18, -40);
                b.part(blob(-24 * w, -40 * h, -12 * w, -40 * h, -11 * w, -28 * h, -24 * w, -28 * h), LEATHER);
                head();
                rightArm(24, -72, 22, -92);
                b.line(LEATHER, 1.8, 22 * w, -92 * h, 33 * w, -108 * h, 42 * w, -112 * h);
                b.line(LEATHER, 1.8, 22 * w, -92 * h, 38 * w, -100 * h, 45 * w, -108 * h);
                b.part(oval(44 * w, -111 * h, 4.4, 4.4), new Color(0x9A968E));
                fist(22, -92, 30);
            }
            case DAGGERS -> {
                leftArm(-23, -54, -24, -44);
                hold(-24, -44, -30, 1.1, gear::dagger);
                head();
                rightArm(22, -54, 27, -54);
                hold(27, -54, 35, 1.1, gear::dagger);
            }
            case FIRE -> {
                leftArm(-22, -54, -24, -48);
                hold(-24, -48, -5, k, () -> gear.staff(Gear.CHAOS));
                head();
                rightArm(24, -54, 30, -64);
                b.at(30 * w, -66 * h, 1, 1, () -> gear.flame(0.9));
            }
            case FISTS -> {
                shieldOrFist();
                head();
                rightArm(28, -54, 27, -72);
                fist(27, -72, 10);
            }
            default -> {
                shieldOrFist();
                head();
                rightArm(21, -50, 27, -52);
                switch (weapon) {
                    case SWORD -> hold(27, -52, 24, k, () -> gear.sword(46, 1.1));
                    case PICK -> hold(27, -52, 16, k, gear::pick);
                    case CLUB -> hold(27, -52, 22, k, gear::club);
                    case LANCE -> hold(27, -52, 68, 1, gear::lance);
                    case NATURE -> hold(27, -52, 4, k, () -> gear.staff(Gear.NATURE));
                    case HOLY -> hold(27, -52, 4, k, () -> gear.staff(Gear.HOLY));
                    case DOOM -> hold(27, -52, 4, k, () -> gear.staff(Gear.DOOM));
                    case REINS -> fist(27, -52, 60);
                    default -> hold(27, -52, 9, k, () -> gear.spear(72, 46));
                }
            }
        }
    }

    private void shieldOrFist() {
        leftArm(-22, -51, -21, -39);
        if (shield) b.at(-15 * w, -45 * h, 0.35 + 0.7 * w, 0.35 + 0.7 * w, () -> gear.shield(race));
        else if (race == Race.DARK_ELF && !robe() && dress != Dress.DARK_LEATHER && weapon != Weapon.REINS) b.glow(-21 * w, -35 * h, 11, Gear.DOOM);
    }

    // --- głowa: (0, 0) to szyja ---

    private void head() {
        double x = race == Race.TROLL || race == Race.MINOTAUR ? 5 * w : 0;
        b.at(x, -70 * h, race.head, race.head, () -> {
            b.part(limb(0, 3, 5, 1, -4, 5), dark(race.skin, 0.15));
            switch (race) {
                case BEASTMAN, MINOTAUR -> bull();
                case GNOLL -> jackal();
                case LIZARDMAN, DRACONIAN -> reptile();
                case KLACKON -> insect();
                case TROLL -> troll();
                default -> human();
            }
            b.at(0, race == Race.TROLL ? -4.5 : 0, 1, 1, this::hat);
        });
    }

    private void human() {
        boolean elf = race == Race.DARK_ELF || race == Race.HIGH_ELF, beard = race == Race.BARBARIAN || race == Race.DWARF || race == Race.CENTAUR;
        boolean longHair = elf || race == Race.BARBARIAN || race == Race.CENTAUR;
        if (longHair) b.part(blob(-9, -16, -2, -22, 6, -20, 2, -8, -3, 6, -12, 8, -14, -2), race.hair);
        b.part(oval(1, -11, 8.8, 9.8), race.skin);
        if (race == Race.ORC) {
            b.part(blob(-6, -6, 8, -8, 13, -4, 9, 3, 0, 3), race.skin);
            b.part(poly(-6, -12, -16, -19, -7, -6), race.skin);
            b.dot(3, -12, 1.6, new Color(0xFFD34D));
            b.dot(8, -12, 1.5, new Color(0xFFD34D));
            b.line(dark(race.skin, 0.6), 1.8, 0, -15, 4.5, -13.6);
            b.line(dark(race.skin, 0.6), 1.8, 7, -13.6, 10, -15);
            b.line(dark(race.skin, 0.6), 1.2, 1, -2.6, 6, -1.8, 12, -3);
            b.tooth(1.6, -2, 5, -2, 2.8, -8);
            b.tooth(8.6, -2, 11.8, -2.6, 11, -8);
        } else {
            b.dot(3, -11.5, 1.3, INK);
            b.dot(7.4, -11.5, 1.2, INK);
            b.line(dark(race.skin, 0.35), 1.1, 5.4, -10, 6.6, -7.4, 5, -7);
            if (!beard) b.line(dark(race.skin, 0.45), 1, 3, -4.4, 5, -4, 7, -4.6);
        }
        if (elf) b.part(poly(-4, -13, -19, -22, -6, -7), race.skin);
        if (beard) {
            double l = race == Race.DWARF ? 18 : 7;
            b.part(blob(-7, -8, 0, -5, 4, -7, 10, -8, 10, 0, 5, l, -3, l * 0.8, -8, 0), race.hair);
            b.line(dark(race.hair, 0.4), 1, 1, -1, 2, l * 0.7);
            b.part(blob(0, -6, 4, -7.6, 9, -6, 5, -4), light(race.hair, 0.12));
        }
        if (race == Race.NOMAD) b.part(blob(-1, -5, 4, -6, 9, -5, 8, 0, 4, 3, 0, 0), race.hair);
        if (hat == Hat.NONE || hat == Hat.CAP && race == Race.HALFLING) hair();
    }

    private void hair() {
        if (race == Race.HALFLING) {
            for (double[] p : new double[][] {{-8, -9}, {-8, -15}, {-4, -20}, {2, -22}, {7, -19}}) b.part(oval(p[0], p[1], 4.6, 4.4), race.hair);
        } else {
            b.part(blob(-9, -7, -10, -17, -3, -23, 6, -22, 11, -15, 5, -17, -2, -16, -5, -8), race.hair);
        }
    }

    private void bull() {
        b.part(poly(-6, -15, -17, -13, -7, -9), race.skin);
        for (int s : new int[] {-1, 1}) {
            double big = race == Race.MINOTAUR ? 1.25 : 1;
            b.at(s < 0 ? -5 : 7, -18, s * big, big, () -> b.part(blob(-2, 2, 6, 1, 11, -5, 10, -14, 15, -6, 11, 4, 4, 7, -1, 6), BONE));
        }
        b.part(blob(-9, -14, -4, -22, 6, -22, 11, -14, 10, -5, 0, 0, -8, -4), race.skin);
        b.part(blob(-6, -20, 1, -25, 8, -20, 4, -15, 0, -17, -3, -15), race.hair);
        b.part(blob(3, -10, 12, -11, 17, -5, 14, 1, 5, 1, 1, -4), light(race.skin, 0.3));
        b.dot(14, -5, 1.3, INK);
        b.dot(9, -4.6, 1.2, INK);
        b.line(dark(race.skin, 0.5), 1.1, 7, -1, 13, -1.4);
        b.dot(1, -12.5, 1.6, new Color(0xFFD34D));
        b.dot(8.4, -13, 1.5, new Color(0xFFD34D));
        if (race == Race.MINOTAUR) b.rod(GOLD, 1.3, 10, -3, 11, 1, 14, 1, 14, -3);
    }

    private void jackal() {
        b.part(blob(-4, -20, -14, -18, -13, -10, -17, -4, -11, 0, -12, 6, 0, 4), race.hair);
        b.part(poly(-6, -16, -10, -33, 1, -20), race.skin);
        b.part(blob(-9, -12, -4, -21, 5, -20, 10, -13, 7, -3, -2, 0, -8, -4), race.skin);
        b.part(poly(2, -18, 3, -33, 9, -17), race.skin);
        b.part(limb(6, -8, 5.4, 19, -6, 3), light(race.skin, 0.2));
        b.part(oval(21, -8, 2.4, 2), INK);
        b.line(INK, 1.1, 20, -3.6, 9, -3.4);
        b.tooth(16, -4, 18.2, -4, 17, 0.4);
        b.dot(5, -13, 1.7, new Color(0xFFD34D));
        b.dot(5.4, -13, 0.8, INK);
    }

    private void reptile() {
        boolean dragon = race == Race.DRACONIAN;
        if (dragon) {
            b.part(blob(-3, -19, -12, -26, -24, -26, -14, -20, -6, -12), BONE);
            b.part(blob(3, -20, -4, -30, -15, -33, -7, -25, -1, -16), BONE);
        } else {
            for (int i = 0; i < 4; i++) b.part(poly(-2 - i * 3, -20 + i * 5, -12 - i * 2, -26 + i * 7, -7 - i * 2, -13 + i * 5), race.hair);
        }
        b.part(blob(-9, -10, -5, -20, 4, -21, 12, -15, 22, -12, 23, -7, 14, -3, 2, 0, -7, -2), race.skin);
        b.line(dark(race.skin, 0.6), 1.2, 22, -7.4, 13, -6.4, 7, -7);
        for (int i = 0; i < 3; i++) b.tooth(12 + i * 3.4, -6.8, 14.4 + i * 3.4, -7, 13.2 + i * 3.4, -3.4);
        b.dot(20, -11, 0.9, INK);
        b.dot(6, -14.5, 2.2, new Color(0xFFC93A));
        b.line(INK, 1, 6.2, -16.2, 6.2, -12.8);
        b.line(dark(race.skin, 0.5), 1.6, 2, -18.4, 9.4, -17);
    }

    private void insect() {
        b.rod(race.hair, 1.4, 1, -18, -3, -30, -13, -34);
        b.rod(race.hair, 1.4, 6, -18, 10, -31, 19, -33);
        b.part(blob(-9, -11, -4, -20, 6, -20, 12, -12, 9, -2, 1, 1, -7, -3), race.skin);
        b.part(blob(8, -5, 15, -5, 16, 2, 11, 5, 12, 0, 7, -1), BONE);
        b.part(blob(1, -3, 5, -2, 7, 5, 3, 8, 3, 2, -1, 0), BONE);
        b.part(oval(9, -12, 3.8, 5), new Color(0xE0A020));
        b.part(oval(-1, -12, 4, 5), new Color(0xE0A020));
        b.dot(-2, -14, 1.1, Color.WHITE);
        b.dot(8, -14, 1, Color.WHITE);
    }

    private void troll() {
        b.part(poly(-6, -12, -20, -23, -17, -11, -6, -5), race.skin);
        b.part(blob(-9, -7, -8, -18, 0, -25, 9, -21, 11, -10, 8, 1, -1, 4, -8, 0), race.skin);
        if (hat == Hat.NONE || hat == Hat.CAP) b.part(blob(-9, -14, -7, -24, 1, -29, 8, -25, 9, -20, 1, -20, -5, -13), race.hair);
        b.line(dark(race.skin, 0.6), 1.4, -2, -1, 4, 0, 9, -1.4);
        b.tooth(-1.6, -0.6, 1.6, 0, -0.4, -6);
        b.tooth(5, 0, 8.2, -1, 7.4, -6);
        b.part(blob(5, -13, 9, -13.6, 14, -9, 20, -5, 14, -4, 7, -7), light(race.skin, 0.15));
        b.dot(2.4, -13.4, 2, new Color(0xFFD34D));
        b.dot(9.6, -14.4, 1.8, new Color(0xFFD34D));
        b.dot(3, -13.2, 0.8, INK);
        b.dot(10.2, -14.2, 0.8, INK);
        b.line(dark(race.skin, 0.6), 1.8, -2, -17.4, 5, -15.6);
    }

    private void hat() {
        double top = race.beastHead() ? -20 : -19;
        switch (hat) {
            case CAP -> {
                if (race.beastHead() || race == Race.HALFLING || race == Race.TROLL) return;
                if (race == Race.NOMAD) turban();
                else b.part(blob(-9.5, -13, -7, -21, 1, -24, 9, -20, 11, -14, 1, -15), race == Race.DARK_ELF ? new Color(0x4A3A5C) : LEATHER);
            }
            case HELM, PLUMED, HORNED -> helm();
            case HOOD -> {
                if (race.beastHead() || race == Race.TROLL) {
                    b.part(limb(-6, top + 2, 2, 8, top + 1, 2), b.banner);
                    return;
                }
                if (race == Race.NOMAD && dress != Dress.GREEN_CLOTH) {
                    turban();
                    return;
                }
                Color c = dress == Dress.DARK_LEATHER ? new Color(0x2E2838) : race == Race.HIGH_ELF ? new Color(0x8A4A32) : dress == Dress.GREEN_CLOTH ? new Color(0x55683A) : new Color(0x5E7044);
                b.part(blob(-10, 2, -11, -14, -4, -25, 6, -23, 11, -15, 5, -18, -1, -16, -4, -4, -3, 4), c);
            }
            case FEATHERS -> {
                for (int i = 0; i < 5; i++) {
                    Color c = i % 2 == 0 ? b.banner : BONE;
                    b.turn(-1 + i * 1.6, top, -42 + i * 18, 1, () -> b.part(blob(-2.6, 0, -3.4, -11, 0, -18, 3.4, -11, 2.6, 0), c));
                }
                b.part(limb(-7, top + 3, 2.2, 9, top + 2, 2.2), LEATHER);
                b.dot(2, top + 2.4, 1.6, Gear.NATURE);
            }
            case MITRE -> {
                b.part(blob(-8, top + 5, -8, top - 5, 1, top - 17, 10, top - 5, 10, top + 5, 1, top + 3), new Color(0xEFE8D8));
                b.line(GOLD, 2.2, 1, top - 12, 1, top + 2);
                b.line(GOLD, 2.2, -7, top + 3.4, 1, top + 1.6, 9, top + 3.4);
            }
            case WIZARD -> {
                b.part(blob(-8, top + 3, -8, top - 6, -9, top - 20, -17, top - 28, -3, top - 25, 7, top - 8, 10, top + 2), dark(b.banner, 0.2));
                b.part(blob(-16, top + 5, 0, top, 17, top + 3, 15, top + 6, 1, top + 5, -13, top + 8), dark(b.banner, 0.2));
                b.dot(-1, top - 8, 1.8, GOLD);
                b.dot(-6, top - 16, 1.4, GOLD);
                b.dot(4, top - 3, 1.3, GOLD);
            }
            default -> { }
        }
    }

    private void turban() {
        Color c = new Color(0xEDE3CC);
        b.part(blob(-9, -9, -14, -2, -13, 5, -7, 0, -5, -10), c);
        b.part(blob(-10, -12, -10, -21, 0, -27, 10, -22, 12, -14, 1, -16), c);
        b.line(dark(c, 0.3), 1.2, -9, -15, 0, -23, 9, -23);
        b.line(dark(c, 0.3), 1.2, -4, -14, 5, -20, 11, -18);
        b.part(oval(5, -19, 2.4, 2.8), b.banner);
    }

    private void helm() {
        if (race.beastHead()) {
            // Blacha na czole: rogi, uszy i czułki zostają odkryte.
            b.part(blob(-6, -17, 1, -23, 9, -18, 7, -14, 1, -17, -4, -13), race == Race.KLACKON ? GOLD : STEEL);
            return;
        }
        if (race == Race.NOMAD) {
            turban();
            b.part(poly(-1, -26, 1, -35, 3, -26), GOLD);
            return;
        }
        Color c = switch (race) {
            case DARK_ELF -> new Color(0x5B5478);
            case HIGH_ELF -> new Color(0xD8E2D0);
            case ORC, TROLL -> IRON;
            default -> STEEL;
        };
        if (hat == Hat.PLUMED) b.part(blob(0, -24, -8, -35, -20, -33, -24, -20, -18, -14, -13, -24, -5, -21), new Color(0xC8372F));
        b.part(blob(-9.5, -10, -8, -20, 1, -25, 10, -19, 11, -13, 5, -15, -3, -13), c);
        switch (race) {
            case BARBARIAN, DWARF, TROLL -> {
                b.part(blob(-7, -18, -17, -20, -19, -31, -12, -25, -4, -22), BONE);
                b.part(blob(8, -19, 17, -21, 20, -32, 13, -26, 5, -23), BONE);
                b.line(GOLD, 1.8, -9, -13.4, 1, -16, 10.5, -14.4);
            }
            case DARK_ELF -> {
                b.part(poly(-3, -21, -10, -38, 3, -25), c);
                b.part(poly(3, -23, 3, -39, 8, -20), c);
            }
            case HIGH_ELF -> {
                b.part(blob(-6, -14, -12, -24, -19, -31, -9, -29, -2, -19), light(c, 0.3));
                b.line(GOLD, 1.8, -8.5, -13, 1, -15.6, 10.5, -14);
            }
            case ORC -> {
                b.part(poly(-1, -23, 1, -34, 4, -23), IRON);
                b.part(poly(-8, -18, -15, -27, -3, -22), IRON);
            }
            case HALFLING -> b.part(limb(-10, -13, 1.8, 12, -14, 1.8), c);
            default -> {
                b.part(poly(4, -16, 6.4, -16, 6.2, -7, 4.6, -7), c);
                b.part(blob(-9.5, -13, -4, -12, -3, -4, -6, -1, -10, -5), c);
                if (hat != Hat.PLUMED) b.part(limb(1, -24, 1.6, 1, -28, 1), GOLD);
            }
        }
    }
}
