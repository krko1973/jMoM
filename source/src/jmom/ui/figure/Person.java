package jmom.ui.figure;

import static jmom.ui.figure.Brush.*;

import java.awt.Color;
import java.awt.geom.Path2D;

/** Postać dwunożna dowolnej rasy, pieszo albo w siodle. Patrzy w prawo, broń trzyma z przodu. */
final class Person {
    enum Weapon { SPEAR, SWORD, BOW, LONGBOW, HALBERD, PIKE, PICK, NATURE, HOLY, FIRE, DOOM, GREATSWORD, HAMMER, JAVELIN, SLING, DAGGERS, CLUB, LANCE, REINS, FISTS, AXE, BLADE, SCYTHE, STORM, TRIDENT, LUTE, POWER, MASK, FALCON, GRASP, CLAWS }

    enum Dress { CLOTH, LEATHER, MAIL, PLATE, APRON, HIDE_ROBE, WHITE_ROBE, MAGE_ROBE, DARK_LEATHER, GREEN_CLOTH }

    enum Hat { NONE, CAP, HELM, PLUMED, HORNED, HOOD, FEATHERS, MITRE, WIZARD, LEAVES, FEATHER_CAP, WINGED, RAM, CHAOS, ROMAN, WRAPPED, MASK, SHROUD, OPEN_PLUME, STEEL_CAP, BIRD, GREEK, HORNED_CAP, BANDS, BERET }

    private final Brush b;
    private final Gear gear;
    private final Race race;
    private final Dress dress;
    private final Hat hat;
    private final Weapon weapon;
    private final boolean shield;
    private final double w, h;
    private final Color shirt, sleeve, glove, skin, hair;
    private final Look look;

    Person(Brush b, Race race, Dress dress, Hat hat, Weapon weapon, boolean shield) {
        this(b, race, dress, hat, weapon, shield, new Look());
    }

    Person(Brush b, Race race, Dress dress, Hat hat, Weapon weapon, boolean shield, Look look) {
        this.look = look;
        skin = look.skin == null ? race.skin : look.skin;
        hair = look.hair == null ? race.hair : look.hair;
        this.b = b;
        this.gear = new Gear(b);
        this.race = race;
        this.dress = dress;
        this.hat = hat;
        this.weapon = weapon;
        this.shield = shield;
        w = look.w == 0 ? race.w : look.w;
        h = look.h == 0 ? race.h : look.h;
        boolean heavy = dress == Dress.MAIL || dress == Dress.PLATE;
        shirt = look.shirt != null ? look.shirt : switch (dress) {
            case CLOTH -> race.bare ? skin : light(race.trousers, 0.25);
            case LEATHER, APRON -> race.bare ? skin : new Color(0x8B6A3E);
            case MAIL -> race == Race.HIGH_ELF ? new Color(0x9DB59A) : race == Race.DARK_ELF ? new Color(0x5B5470) : race == Race.ORC ? IRON : MAIL;
            case PLATE -> race == Race.DARK_ELF ? new Color(0x655C80) : race == Race.ORC ? new Color(0x6A6A74) : STEEL;
            case HIDE_ROBE -> new Color(0x9A7448);
            case WHITE_ROBE -> new Color(0xE6DFCF);
            case MAGE_ROBE -> dark(b.banner, 0.3);
            case DARK_LEATHER -> new Color(0x7A2430);
            case GREEN_CLOTH -> new Color(0x6E8048);
        };
        sleeve = race.bare && !robe() || race == Race.GIANT && look.shirt == null ? skin : shirt;
        glove = heavy && !race.bare && race != Race.GIANT ? LEATHER : skin;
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
        else if (race == Race.DRACONIAN || race == Race.DEMON || race == Race.GARGOYLE || race == Race.SPRITE) hangingLegs();
        else legs();
        upper();
    }

    /** W siodle: jedna noga z przodu, miejsce siedzenia około (0, -32). */
    void ride() {
        if (heavy() && look.shirt == null || look.cape != null) b.part(blob(-8, -69, 4, -69, 2, -40, -12, -26, -30, -24, -22, -44), cape());
        if (race == Race.DRACONIAN) wings(0.6);
        Color cloth = robe() ? shirt : look.trousers != null ? look.trousers : race.bare || !heavy() ? race.trousers : MAIL, boot = boot();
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

    private Color cape() {
        return look.cape != null ? look.cape : dark(b.banner, 0.22);
    }

    private Color metal() {
        return look.metal != null ? look.metal : race == Race.TROLL || race == Race.ORC ? IRON : STEEL;
    }

    private Color boot() {
        if (look.boots != null) return look.boots;
        return race == Race.HALFLING || race.bare ? race == Race.BARBARIAN || race == Race.CENTAUR ? LEATHER : skin : heavy() ? IRON : LEATHER;
    }

    private void behind() {
        if (race == Race.DRACONIAN) wings(0.82);
        if (race.scaly()) {
            b.part(blob(-6, -36, -18, -26, -30, -18, -44, -20, -52, -30, -42, -10, -26, -6, -10, -18, 2, -30), skin);
        }
        if (race == Race.GNOLL || race == Race.BEASTMAN) b.part(blob(-9, -36, -20, -32, -27, -18, -23, -12, -16, -22, -8, -28), hair);
        if (race == Race.WEREWOLF) b.part(blob(-9, -40, -22, -40, -34, -28, -36, -14, -26, -20, -10, -28), hair);
        if (heavy() && !race.bare && race != Race.ORC && race != Race.DWARF && race != Race.GIANT) {
            b.at(0, 0, w, h, () -> b.part(blob(-10, -69, 10, -69, 12, -40, 11, -14, 0, -9, -14, -9, -23, -13, -18, -42), cape()));
        }
        if (weapon == Weapon.JAVELIN) for (int i = 0; i < 3; i++) {
            double shift = i * 4;
            b.turn(-14 + shift, -50, -14, 1, () -> gear.spear(48, 26));
        }
    }

    private void wings(double k) {
        Color c = dark(skin, 0.12);
        b.at(7 * w, -58 * h, -k * 0.72, k * 0.86, () -> gear.batWing(dark(c, 0.25)));
        b.at(-7 * w, -58 * h, k, k, () -> gear.batWing(c));
    }

    private void legs() {
        if (race == Race.SKELETON) {
            boneLegs();
            return;
        }
        Color cloth = look.trousers != null ? look.trousers : heavy() && !race.bare ? dark(MAIL, 0.1) : race.trousers, boot = boot();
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
            if (race.scaly() || race == Race.KLACKON || race == Race.TROLL || race == Race.WEREWOLF || race == Race.DEMON || race == Race.GARGOYLE || race == Race.GHOUL) for (int i = 0; i < 3; i++) {
                b.part(poly(9 + i * 4, -2, 13 + i * 4, 1, 9 + i * 4, 1), BONE);
            }
        });
    }

    private void boneLegs() {
        b.at(0, 0, w, h, () -> {
            for (int i = 0; i < 2; i++) {
                double x = i == 0 ? -7 : 7;
                Color c = i == 0 ? dark(skin, 0.2) : skin;
                b.part(limb(x * 0.7, -35, 3, x * 1.2, -19, 2.4), c);
                b.part(oval(x * 1.2, -18, 3.4, 3.4), c);
                b.part(limb(x * 1.2, -17, 2.4, x * 1.4, -4, 2), c);
                b.part(blob(x * 1.4 - 4, -4, x * 1.4 + 3, -5, x * 1.4 + 10, -1, x * 1.4 + 9, 1, x * 1.4 - 4, 1), c);
            }
        });
    }

    /** Nogi w locie: ugięte, palce w dół. */
    private void hangingLegs() {
        b.at(0, 0, w, h, () -> {
            for (int i = 0; i < 2; i++) {
                double x = i * 11;
                Color base = look.trousers != null ? look.trousers : skin, c = i == 0 ? dark(base, 0.2) : base;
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
            arm(9, -50, 20, -42, 24, -34, skin, 0.7);
            arm(-9, -50, -20, -42, -22, -34, skin, 0.7);
        }
        b.at(0, 0, w, h, this::torso);
        pose();
    }

    private void torso() {
        if (race == Race.SKELETON && !heavy() && !robe()) {
            ribs();
            return;
        }
        if (look.shirt != null) {
            ownTorso();
            return;
        }
        b.part(blob(-14, -66, -7, -72, 7, -72, 14, -66, 12, -50, 12, -34, 0, -30, -12, -34, -12, -50), shirt);
        if (race.bare && !robe()) {
            Color belly = race == Race.BARBARIAN || race == Race.CENTAUR ? skin : light(skin, 0.25);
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

    private void ribs() {
        b.part(limb(0, -70, 2.4, 0, -36, 2.4), skin);
        for (int i = 0; i < 4; i++) b.rod(skin, 2.2, -10 + i * 1.2, -63 + i * 6, 0, -66 + i * 6, 11 - i * 1.2, -63 + i * 6);
        b.part(limb(-12, -67, 2.2, 13, -67, 2.2), skin);
        b.part(blob(-9, -40, 0, -36, 9, -40, 7, -32, 0, -30, -7, -32), skin);
        b.part(poly(-11, -41, 11, -41, 12, -24, 7, -29, 3, -18, -2, -28, -6, -20, -12, -27), dark(b.banner, 0.15));
        b.part(blob(-15, -70, -4, -73, 6, -62, 12, -50, 4, -54, -6, -62, -14, -60), dark(b.banner, 0.3));
    }

    /** Strój konkretnej postaci: szata, koszula albo pancerz we własnych kolorach. */
    private void ownTorso() {
        Color trim = look.trim == null ? GOLD : look.trim;
        b.part(blob(-14, -66, -7, -72, 7, -72, 14, -66, 12, -50, 12, -34, 0, -29, -12, -34, -12, -50), shirt);
        if (shirt.equals(skin)) {
            b.line(dark(shirt, 0.35), 1.4, -8, -57, -2, -55, 1, -57, 4, -55, 10, -57);
            b.line(dark(shirt, 0.35), 1.2, 1, -55, 1, -45);
            b.part(poly(-12, -44, 12, -44, 13, -30, 0, -26, -12, -30), look.trousers == null ? trim : look.trousers);
        } else if (heavy()) {
            b.part(blob(-9, -68, 0, -64, 10, -68, 11, -54, 0, -48, -10, -54), light(shirt, 0.12));
            b.line(trim, 1.6, -9, -54, 0, -48.5, 10, -54);
            b.part(poly(-11, -42, 11, -42, 13, -28, 5, -30, 0, -25, -5, -30, -13, -28), shirt);
            b.line(trim, 1.4, -13, -28.5, -5, -30.5, 0, -25.5, 5, -30.5, 13, -28.5);
        } else {
            b.part(poly(-7, -72, 8, -72, 2, -56), dark(shirt, 0.35));
            b.line(trim, 1.8, -7, -71, 1.6, -55, 8, -71);
            b.line(trim, 1.4, 1.4, -54, 1, -32);
        }
        b.part(limb(-11, -43, 2.2, 11, -43, 2.2), LEATHER);
        b.part(box(-2.2, -46, 5, 6), trim);
        if (look.has(Look.Mark.NECKLACE)) for (int i = 0; i < 3; i++) b.rod(GOLD, 1.4, -6 + i, -71 + i * 2.4, 1, -67 + i * 2.8, 8 - i, -71 + i * 2.4);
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
        double t = k * (0.45 + 0.55 * w) * (race == Race.SKELETON && !robe() ? 0.55 : 1);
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
        if (heavy()) b.part(oval(x * w, -66 * h, 6.8 * w, 5.8 * h), metal());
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
            case GRASP, CLAWS -> {
                boolean claws = weapon == Weapon.CLAWS;
                leftArm(claws ? -25 : 4, claws ? -62 : -58, claws ? -28 : 26, claws ? -80 : -56);
                if (claws) talons(-28, -80, -20);
                head();
                rightArm(25, claws ? -56 : -66, claws ? 34 : 36, claws ? -70 : -66);
                talons(claws ? 34 : 36, claws ? -70 : -66, claws ? 40 : 90);
                if (!claws) talons(26, -56, 90);
            }
            case LUTE -> {
                rightArm(24, -52, 17, -45);
                head();
                b.turn(0, -46 * h, 58, 1, gear::lute);
                leftArm(-20, -48, -4, -43);
                fist(20, -57, 58);
            }
            case MASK -> {
                leftArm(-22, -52, -22, -44);
                hold(-22, -44, -6, k, () -> gear.staff(look.power));
                head();
                rightArm(24, -56, 26, -66);
                b.at(27 * w, -76 * h, 1, 1, () -> {
                    b.line(GOLD, 1.8, -11, -7, -17, -3, -15, 3);
                    b.line(GOLD, 1.8, 13, -7, 18, -2, 15, 3);
                    b.part(blob(-12, -10, -5, -10, 1, -8, 7, -10, 14, -10, 12, -2, 5, 1, 1, -3, -3, 1, -10, -2), new Color(0xF6F3EC));
                    b.part(blob(-8, -6, -4, -7, -2, -4, -6, -3), INK);
                    b.part(blob(10, -6, 6, -7, 4, -4, 8, -3), INK);
                });
                fist(26, -66, 0);
            }
            case FALCON -> {
                leftArm(-22, -50, -20, -38);
                b.turn(-20 * w, -38 * h, 200, 1, () -> gear.sword(38, 1));
                head();
                rightArm(24, -52, 31, -62);
                b.at(32 * w, -64 * h, 1, 1, this::falcon);
            }
            default -> {
                shieldOrFist();
                head();
                rightArm(21, -50, 27, -52);
                switch (weapon) {
                    case SWORD -> hold(27, -52, 24, k, () -> gear.sword(46, 1.1));
                    case AXE -> hold(27, -52, 20, k, gear::battleAxe);
                    case BLADE -> hold(27, -52, 26, k, () -> gear.sword(54, 0.8));
                    case SCYTHE -> hold(27, -52, 4, k, gear::scythe);
                    case STORM -> hold(27, -52, 12, k, gear::stormBlade);
                    case TRIDENT -> hold(27, -52, 9, k, gear::trident);
                    case POWER -> hold(27, -52, 6, k, () -> gear.staff(look.power));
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

    private void talons(double hx, double hy, double degrees) {
        b.turn(hx * w, hy * h, degrees, 0.45 + 0.55 * w, () -> {
            for (int i = -1; i < 2; i++) {
                b.part(limb(i * 2.4, -1, 1.7, i * 4, -7, 1.3), skin);
                b.tooth(i * 4 - 1.2, -8, i * 4 + 1.2, -8, i * 4.8, -13);
            }
        });
    }

    private void falcon() {
        Color c = new Color(0x8A5E38);
        b.part(blob(-14, 4, -9, -6, -4, -14, 4, -17, 6, -8, 2, 0, -5, 2), c);
        b.part(blob(-1, -13, 5, -13, 5, -4, 1, -1, -3, -5), BONE);
        b.part(oval(4, -18, 4.6, 4.4), c);
        b.part(poly(7.6, -20, 12, -17, 8, -15.6), GOLD);
        b.dot(5.4, -19, 1, INK);
        b.line(GOLD, 1.6, 1, 0, 1, 3);
        b.line(GOLD, 1.6, -2, 0, -2, 3);
    }

    private void shieldOrFist() {
        leftArm(-22, -51, -21, -39);
        if (shield) b.at(-15 * w, -45 * h, 0.35 + 0.7 * w, 0.35 + 0.7 * w, () -> new Gear(look.shield == null ? b : new Brush(b.g, look.shield)).shield(race));
        else if (race == Race.DARK_ELF && !robe() && dress != Dress.DARK_LEATHER && weapon != Weapon.REINS) b.glow(-21 * w, -35 * h, 11, Gear.DOOM);
    }

    // --- głowa: (0, 0) to szyja ---

    private void head() {
        double x = race == Race.TROLL || race == Race.MINOTAUR ? 5 * w : 0;
        b.at(x, -70 * h, race.head, race.head, () -> {
            b.part(limb(0, 3, 5, 1, -4, 5), dark(skin, 0.15));
            switch (race) {
                case BEASTMAN, MINOTAUR -> bull();
                case GNOLL, WEREWOLF -> jackal();
                case SKELETON -> skull();
                case DEMON, GARGOYLE -> demon();
                case LIZARDMAN, DRACONIAN -> reptile();
                case KLACKON -> insect();
                case TROLL -> troll();
                default -> human();
            }
            b.at(0, race == Race.TROLL ? -4.5 : 0, 1, 1, this::hat);
        });
    }

    private void human() {
        boolean elf = race == Race.DARK_ELF || race == Race.HIGH_ELF, beard = race == Race.BARBARIAN || race == Race.DWARF || race == Race.CENTAUR || look.beard == Look.Beard.FULL || look.beard == Look.Beard.LONG;
        boolean longHair = elf || race == Race.BARBARIAN || race == Race.CENTAUR || race == Race.ANGEL || race == Race.SPRITE || look.style == Look.Hair.LONG;
        if (longHair) b.part(blob(-9, -16, -2, -22, 6, -20, 2, -8, -3, 6, -12, 8, -14, -2), hair);
        if (look.style == Look.Hair.WILD) b.part(blob(4, -23, -8, -27, -16, -36, -17, -26, -30, -27, -22, -17, -33, -8, -19, -6, -22, 6, -8, 0, 0, -8), hair);
        if (look.style == Look.Hair.PONYTAIL) b.part(blob(-3, -20, -4, -27, -14, -30, -22, -20, -22, -4, -16, -12, -12, -20), hair);
        if (look.has(Look.Mark.HALO)) {
            b.glow(1, -27, 20, Gear.HOLY);
            b.g.setColor(GOLD);
            b.g.setStroke(new java.awt.BasicStroke(2.6f));
            b.g.draw(oval(1, -27, 11, 3.6));
        }
        b.part(oval(1, -11, 8.8, 9.8), skin);
        if (race == Race.ORC) {
            b.part(blob(-6, -6, 8, -8, 13, -4, 9, 3, 0, 3), skin);
            b.part(poly(-6, -12, -16, -19, -7, -6), skin);
            Color eye = look.eyes == null ? new Color(0xFFD34D) : look.eyes;
            b.dot(3, -12, 1.6, eye);
            b.dot(8, -12, 1.5, eye);
            if (look.has(Look.Mark.SNOUT)) {
                b.part(blob(3.4, -9.6, 7, -12, 12, -10.4, 13.4, -6.4, 9, -4.2, 4.2, -5.4), light(skin, 0.15));
                b.dot(7, -7.4, 1.1, INK);
                b.dot(11, -7.8, 1.1, INK);
            }
            b.line(dark(skin, 0.6), 1.8, 0, -15, 4.5, -13.6);
            b.line(dark(skin, 0.6), 1.8, 7, -13.6, 10, -15);
            b.line(dark(skin, 0.6), 1.2, 1, -2.6, 6, -1.8, 12, -3);
            b.tooth(1.6, -2, 5, -2, 2.8, -8);
            b.tooth(8.6, -2, 11.8, -2.6, 11, -8);
        } else {
            eyes();
            b.line(dark(skin, 0.35), 1.1, 5.4, -10, 6.6, -7.4, 5, -7);
            if (!beard) b.line(dark(skin, 0.45), 1, 3, -4.4, 5, -4, 7, -4.6);
        }
        if (elf) b.part(poly(-4, -13, -19, -22, -6, -7), skin);
        if (beard) {
            double l = race == Race.DWARF ? 18 : look.beard == Look.Beard.LONG ? 22 : 7;
            b.part(blob(-7, -8, 0, -5, 4, -7, 10, -8, 10, 0, 5, l, -3, l * 0.8, -8, 0), hair);
            b.line(dark(hair, 0.4), 1, 1, -1, 2, l * 0.7);
            b.part(blob(0, -6, 4, -7.6, 9, -6, 5, -4), light(hair, 0.12));
        }
        if (race == Race.NOMAD) b.part(blob(-1, -5, 4, -6, 9, -5, 8, 0, 4, 3, 0, 0), hair);
        switch (look.beard) {
            case GOATEE -> b.part(blob(1, -3.6, 5, -4.4, 8.4, -3.6, 7, 3, 4.6, 5, 2, 2), hair);
            case MUSTACHE -> b.rod(hair, 1.6, -1, -4, 2, -6, 5, -6.6, 8, -6, 11, -4.4);
            case STUBBLE -> b.part(blob(-6, -5, 3, -2, 10, -5, 7, 1, 1, 1.6, -4, -1), light(hair, 0.15));
            default -> { }
        }
        marks();
        if ((hat == Hat.NONE || hat == Hat.CAP && race == Race.HALFLING || hat == Hat.LEAVES || hat == Hat.BERET) && look.style != Look.Hair.BALD && look.style != Look.Hair.PONYTAIL) hair();
        if (look.has(Look.Mark.HEADBAND)) b.part(limb(-8, -15, 1.5, 10, -16.4, 1.5), look.hat == null ? b.banner : look.hat);
        if (look.has(Look.Mark.JEWEL)) {
            b.part(blob(4, -13, 0, -18, -6, -22, 2, -21, 4, -25, 6, -21, 13, -22, 8, -17), GOLD);
            b.dot(4, -18.4, 1.7, new Color(0x4FC3FF));
        }
    }

    private void eyes() {
        if (look.has(Look.Mark.BLACK_EYES)) {
            b.part(oval(2.4, -11.5, 2.2, 2.8), INK);
            b.part(oval(7.6, -11.5, 2, 2.7), INK);
            return;
        }
        if (look.eyes != null) {
            b.glow(3, -11.5, 4.4, look.eyes);
            b.glow(7.6, -11.5, 4.2, look.eyes);
        }
        b.dot(3, -11.5, look.eyes == null ? 1.3 : 1.7, look.eyes == null ? INK : light(look.eyes, 0.3));
        b.dot(7.4, -11.5, look.eyes == null ? 1.2 : 1.6, look.eyes == null ? INK : light(look.eyes, 0.3));
    }

    private void marks() {
        if (look.has(Look.Mark.SCAR)) b.line(new Color(0xB03A34), 1.4, 9, -17, 6, -11, 7, -5);
        if (look.has(Look.Mark.EYE_PATCH)) {
            b.line(INK, 1.3, -7, -14, 2, -12, 9, -17);
            b.part(blob(0.6, -14, 5, -14, 5, -10, 3, -8.6, 0.8, -10), INK);
        }
        if (look.has(Look.Mark.TATTOO)) b.line(new Color(0x2F6ED0), 2, 8, -18, 7, -14, 9, -10, 7, -6);
        if (look.has(Look.Mark.THIRD_EYE)) {
            b.glow(4.6, -16.6, 7, new Color(0x4FB8FF));
            b.dot(4.6, -16.6, 1.8, new Color(0xD8F2FF));
        }
        if (look.has(Look.Mark.EARRING)) {
            b.g.setColor(GOLD);
            b.g.setStroke(new java.awt.BasicStroke(1.5f));
            b.g.draw(oval(-7, -4, 2.8, 3.4));
        }
    }

    private void skull() {
        Color socket = look.eyes == null ? INK : look.eyes;
        b.part(blob(-9, -12, -6, -21, 3, -23, 11, -17, 11, -9, 8, -5, 8, 0, 0, 1, -2, -5, -8, -6), skin);
        b.part(oval(2, -12, 2.8, 3.2), INK);
        b.part(oval(8.4, -12, 2.4, 3), INK);
        if (look.eyes != null) {
            b.glow(2, -12, 5, socket);
            b.glow(8.4, -12, 5, socket);
        }
        b.part(poly(5.6, -9, 7.4, -5.6, 4.6, -5.6), INK);
        b.line(INK, 1, 0, -2.6, 8, -3);
        for (int i = 0; i < 4; i++) b.line(INK, 0.9, 1 + i * 2, -4.4, 1 + i * 2, -1);
    }

    private void demon() {
        b.part(blob(-3, -19, -10, -26, -9, -38, -3, -28, 2, -20), BONE);
        b.part(blob(4, -20, 10, -27, 17, -36, 14, -24, 9, -17), BONE);
        b.part(poly(-6, -13, -19, -20, -16, -9, -6, -6), skin);
        b.part(blob(-9, -10, -7, -20, 2, -23, 11, -18, 12, -8, 9, 0, 2, 3, -6, -1), skin);
        b.part(blob(4, -9, 10, -10, 14, -6, 12, -3, 5, -3), light(skin, 0.15));
        Color glow = look.eyes == null ? new Color(0xFFD34D) : look.eyes;
        b.dot(2.6, -13, 2, glow);
        b.dot(9, -13.6, 1.8, glow);
        b.line(dark(skin, 0.6), 2, -2, -18, 5, -15);
        b.line(dark(skin, 0.6), 2, 7.6, -15.4, 12, -18);
        b.line(INK, 1.3, 1, -1.6, 10, -2);
        b.tooth(1.6, -1.6, 4, -1.6, 2.8, 2.6);
        b.tooth(7, -1.9, 9.4, -2, 8.4, 2);
    }

    private void hair() {
        if (race == Race.HALFLING) {
            for (double[] p : new double[][] {{-8, -9}, {-8, -15}, {-4, -20}, {2, -22}, {7, -19}}) b.part(oval(p[0], p[1], 4.6, 4.4), hair);
        } else {
            b.part(blob(-9, -7, -10, -17, -3, -23, 6, -22, 11, -15, 5, -17, -2, -16, -5, -8), hair);
        }
    }

    private void bull() {
        b.part(poly(-6, -15, -17, -13, -7, -9), skin);
        for (int s : new int[] {-1, 1}) {
            double big = race == Race.MINOTAUR ? 1.25 : 1;
            b.at(s < 0 ? -5 : 7, -18, s * big, big, () -> b.part(blob(-2, 2, 6, 1, 11, -5, 10, -14, 15, -6, 11, 4, 4, 7, -1, 6), BONE));
        }
        b.part(blob(-9, -14, -4, -22, 6, -22, 11, -14, 10, -5, 0, 0, -8, -4), skin);
        b.part(blob(-6, -20, 1, -25, 8, -20, 4, -15, 0, -17, -3, -15), hair);
        b.part(blob(3, -10, 12, -11, 17, -5, 14, 1, 5, 1, 1, -4), light(skin, 0.3));
        b.dot(14, -5, 1.3, INK);
        b.dot(9, -4.6, 1.2, INK);
        b.line(dark(skin, 0.5), 1.1, 7, -1, 13, -1.4);
        b.dot(1, -12.5, 1.6, new Color(0xFFD34D));
        b.dot(8.4, -13, 1.5, new Color(0xFFD34D));
        if (race == Race.MINOTAUR) b.rod(GOLD, 1.3, 10, -3, 11, 1, 14, 1, 14, -3);
    }

    private void jackal() {
        b.part(blob(-4, -20, -14, -18, -13, -10, -17, -4, -11, 0, -12, 6, 0, 4), hair);
        b.part(poly(-6, -16, -10, -33, 1, -20), skin);
        b.part(blob(-9, -12, -4, -21, 5, -20, 10, -13, 7, -3, -2, 0, -8, -4), skin);
        b.part(poly(2, -18, 3, -33, 9, -17), skin);
        b.part(limb(6, -8, 5.4, 19, -6, 3), light(skin, 0.2));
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
            for (int i = 0; i < 4; i++) b.part(poly(-2 - i * 3, -20 + i * 5, -12 - i * 2, -26 + i * 7, -7 - i * 2, -13 + i * 5), hair);
        }
        b.part(blob(-9, -10, -5, -20, 4, -21, 12, -15, 22, -12, 23, -7, 14, -3, 2, 0, -7, -2), skin);
        b.line(dark(skin, 0.6), 1.2, 22, -7.4, 13, -6.4, 7, -7);
        for (int i = 0; i < 3; i++) b.tooth(12 + i * 3.4, -6.8, 14.4 + i * 3.4, -7, 13.2 + i * 3.4, -3.4);
        b.dot(20, -11, 0.9, INK);
        b.dot(6, -14.5, 2.2, new Color(0xFFC93A));
        b.line(INK, 1, 6.2, -16.2, 6.2, -12.8);
        b.line(dark(skin, 0.5), 1.6, 2, -18.4, 9.4, -17);
    }

    private void insect() {
        b.rod(hair, 1.4, 1, -18, -3, -30, -13, -34);
        b.rod(hair, 1.4, 6, -18, 10, -31, 19, -33);
        b.part(blob(-9, -11, -4, -20, 6, -20, 12, -12, 9, -2, 1, 1, -7, -3), skin);
        b.part(blob(8, -5, 15, -5, 16, 2, 11, 5, 12, 0, 7, -1), BONE);
        b.part(blob(1, -3, 5, -2, 7, 5, 3, 8, 3, 2, -1, 0), BONE);
        b.part(oval(9, -12, 3.8, 5), new Color(0xE0A020));
        b.part(oval(-1, -12, 4, 5), new Color(0xE0A020));
        b.dot(-2, -14, 1.1, Color.WHITE);
        b.dot(8, -14, 1, Color.WHITE);
    }

    private void troll() {
        b.part(poly(-6, -12, -20, -23, -17, -11, -6, -5), skin);
        b.part(blob(-9, -7, -8, -18, 0, -25, 9, -21, 11, -10, 8, 1, -1, 4, -8, 0), skin);
        if (hat == Hat.NONE || hat == Hat.CAP) b.part(blob(-9, -14, -7, -24, 1, -29, 8, -25, 9, -20, 1, -20, -5, -13), hair);
        b.line(dark(skin, 0.6), 1.4, -2, -1, 4, 0, 9, -1.4);
        b.tooth(-1.6, -0.6, 1.6, 0, -0.4, -6);
        b.tooth(5, 0, 8.2, -1, 7.4, -6);
        b.part(blob(5, -13, 9, -13.6, 14, -9, 20, -5, 14, -4, 7, -7), light(skin, 0.15));
        b.dot(2.4, -13.4, 2, new Color(0xFFD34D));
        b.dot(9.6, -14.4, 1.8, new Color(0xFFD34D));
        b.dot(3, -13.2, 0.8, INK);
        b.dot(10.2, -14.2, 0.8, INK);
        b.line(dark(skin, 0.6), 1.8, -2, -17.4, 5, -15.6);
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
            default -> heroHat(top);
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

    /** Nakrycia głowy bohaterów i stworów. */
    private void heroHat(double top) {
        Color c = look.hat == null ? STEEL : look.hat;
        Path2D dome = blob(-9.5, -10, -8, -20, 1, -25, 10, -19, 11, -13, 5, -15, -3, -13);
        Path2D closed = blob(-10, 0, -10, -16, -4, -24, 5, -24, 12, -17, 12, -3, 5, 4, -5, 3);
        switch (hat) {
            case LEAVES -> {
                for (int i = 0; i < 7; i++) b.turn(-8 + i * 3, -15.4 - Math.sin(i / 6.0 * Math.PI) * 1.5, -50 + i * 18, 1, () -> b.part(blob(-2.4, 0, -2.8, -5, 0, -9, 2.8, -5, 2.4, 0), new Color(0x5DA03E)));
            }
            case FEATHER_CAP -> {
                b.part(blob(-2, -22, -10, -30, -24, -34, -20, -26, -8, -18), look.trim == null ? BONE : look.trim);
                b.part(blob(-10, -14, -8, -22, 0, -26, 9, -22, 17, -14, 8, -15, -2, -14), c);
                b.line(dark(c, 0.4), 1.4, -9, -15, 0, -17, 14, -15);
            }
            case WINGED -> {
                b.part(dome, c);
                for (int s : new int[] {-1, 1}) b.at(s < 0 ? -7 : 8, -17, s, 1, () -> {
                    for (int i = 0; i < 3; i++) b.part(blob(0, 2 - i * 3, 8, -3 - i * 5, 15, -13 - i * 4, 9, -9 - i * 5, 0, -5 - i * 3), new Color(0xF6F3EC));
                });
                b.line(GOLD, 1.8, -9, -13.4, 1, -16, 10.5, -14.4);
            }
            case RAM, CHAOS, GREEK -> {
                if (hat == Hat.GREEK) b.part(blob(6, -27, -4, -33, -18, -28, -20, -8, -13, -4, -12, -18, -6, -25, 4, -24), look.trim == null ? new Color(0xC8372F) : look.trim);
                b.part(closed, c);
                if (hat == Hat.GREEK) {
                    b.part(poly(0, -14, 11, -14, 11, -10, 6.4, -10, 6, 2, 3.6, 2, 3.6, -10, 0, -10), INK);
                    if (look.eyes != null) b.dot(8.4, -12, 1.2, look.eyes);
                    return;
                }
                b.part(poly(0, -14, 5, -12.4, 5, -10, 0, -11.4), INK);
                b.part(poly(7, -12.4, 11.6, -14, 11.6, -11.4, 7, -10), INK);
                if (look.eyes != null) {
                    b.glow(3, -12, 5, look.eyes);
                    b.glow(9, -12, 5, look.eyes);
                }
                for (int i = 0; i < 3; i++) b.line(INK, 1.1, 2.6 + i * 2.4, -6, 2.6 + i * 2.4, 0);
                if (hat == Hat.RAM) {
                    for (int s : new int[] {-1, 1}) b.at(s < 0 ? -8 : 10, -17, s, 1, () -> {
                        b.part(blob(0, 3, 0, -5, 8, -9, 16, -4, 16, 6, 9, 10, 5, 6, 10, 5, 11, 0, 7, -3, 3, -1), BONE);
                    });
                } else {
                    b.part(blob(-6, -20, -16, -24, -20, -38, -13, -30, -2, -24), BONE);
                    b.part(blob(8, -21, 18, -25, 23, -39, 15, -31, 4, -24), BONE);
                    b.part(poly(-1, -23, 2, -40, 5, -23), BONE);
                    b.part(poly(-9, -10, -20, -8, -9, -4), BONE);
                    b.part(poly(11, -10, 22, -9, 11, -4), BONE);
                }
            }
            case ROMAN -> {
                b.part(blob(8, -25, 2, -35, -12, -35, -22, -22, -20, -8, -13, -10, -13, -20, -6, -26, 2, -27), new Color(0xC8372F));
                b.part(dome, STEEL);
                b.part(blob(-10, -14, -4, -13, -5, -2, -10, 0, -13, -3), STEEL);
                b.line(GOLD, 1.8, -9, -13.4, 1, -16, 10.5, -14.4);
            }
            case BERET -> {
                b.part(blob(-9, -15, -15, -21, -9, -28, 3, -29, 12, -24, 12, -17, 2, -19), c);
                b.part(limb(-9, -15.5, 1.3, 11, -17.4, 1.3), dark(c, 0.3));
                b.dot(1, -29.4, 1.4, dark(c, 0.3));
            }
            case WRAPPED -> {
                b.part(blob(-9, -9, -14, -2, -13, 7, -7, 1, -5, -10), c);
                b.part(blob(-11, -12, -12, -21, -2, -29, 11, -24, 13, -14, 1, -16), c);
                Color second = look.trim == null ? dark(c, 0.25) : look.trim;
                b.line(second, 2, -10, -15, 0, -24, 10, -24);
                b.line(second, 2, -4, -14, 5, -20, 12, -18);
                if (look.metal != null) b.part(poly(-3, -26, 1, -37, 5, -26), look.metal);
            }
            case MASK -> {
                b.part(closed, c);
                b.part(blob(-1, -14, 11, -14.6, 11.6, -9.4, -1, -9), skin);
                b.dot(3, -11.8, 1.3, INK);
                b.dot(8, -11.8, 1.2, INK);
                b.line(GOLD, 1.6, 3, -21, 7, -17);
                b.line(GOLD, 1.6, 7, -21, 3, -17);
            }
            case SHROUD -> {
                b.part(blob(-13, 6, -13, -14, -5, -27, 6, -26, 14, -15, 13, 2, 6, 8, -6, 9), c);
                b.part(blob(-3, -3, -2, -15, 5, -20, 11, -14, 11, -4, 5, 2), INK);
                Color glow = look.eyes == null ? new Color(0x58D66A) : look.eyes;
                for (double x : new double[] {3, 8.4}) {
                    b.glow(x, -10.5, 6, glow);
                    b.dot(x, -10.5, 1.8, light(glow, 0.4));
                }
            }
            case OPEN_PLUME -> {
                b.part(blob(-2, -24, -10, -34, -24, -30, -26, -14, -20, -6, -15, -18, -7, -21), look.trim == null ? b.banner : look.trim);
                b.part(dome, c);
                b.part(blob(-10, -14, -5, -13, -4, -4, -7, 0, -11, -4), c);
            }
            case STEEL_CAP -> {
                b.part(dome, c);
                b.part(limb(-9, -13.4, 1.8, 11, -14.6, 1.8), dark(c, 0.2));
            }
            case BIRD -> {
                b.part(blob(-11, -4, -11, -18, -2, -27, 9, -23, 12, -14, 4, -16, -4, -13, -6, -3), c);
                b.part(blob(4, -11, 1, -17, -6, -23, 2, -21, 4.4, -27, 7, -21, 13, -22, 8, -16), new Color(0xF6F3EC));
                b.dot(4.4, -17.6, 2, new Color(0xD02A3A));
            }
            case HORNED_CAP -> {
                b.part(dome, c);
                b.part(poly(-7, -18, -12, -30, -1, -23), BONE);
                b.part(poly(5, -23, 13, -30, 10, -18), BONE);
                b.line(GOLD, 1.8, -9, -13.4, 1, -16, 10.5, -14.4);
            }
            case BANDS -> {
                b.part(limb(-8, -16.6, 1.6, 10, -18, 1.6), new Color(0xD0483A));
                b.part(limb(-8, -13.8, 1.5, 10, -15.2, 1.5), GOLD);
                b.part(blob(1, -20, 8, -20.6, 7, -13, 2, -13), STEEL);
            }
            default -> { }
        }
    }
}
