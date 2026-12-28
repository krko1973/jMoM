package jmom.ui.figure;

import static jmom.ui.figure.Brush.*;

import java.awt.Color;
import java.awt.Shape;
import java.util.function.Consumer;
import jmom.ui.figure.Beasts.Wings;
import jmom.ui.figure.Look.Hair;
import jmom.ui.figure.Look.Mark;
import jmom.ui.figure.Person.Dress;
import jmom.ui.figure.Person.Hat;
import jmom.ui.figure.Person.Weapon;

/** Stwory pięciu magii i Magic Spirit, według opisów z wiki Fandom. */
final class Monsters {
    private static final Color FIRE = new Color(0xF2612A), YELLOW = new Color(0xFFD75A), RED = new Color(0xFF3A2A);

    private final Brush b;
    private final Gear gear;
    private final Beasts beasts;

    private Monsters(Brush b) {
        this.b = b;
        gear = new Gear(b);
        beasts = new Beasts(b);
        beasts.wild = true;
    }

    /** Rysunek stwora albo null. */
    static Consumer<Brush> drawing(String name) {
        Consumer<Monsters> what = switch (name) {
            case "Magic Spirit" -> Monsters::magicSpirit;
            case "Guardian Spirit" -> Monsters::guardianSpirit;
            case "Angel" -> m -> m.angel(false);
            case "Arch Angel" -> m -> m.angel(true);
            case "Unicorns" -> Monsters::unicorn;
            case "Death Knights" -> Monsters::deathKnight;
            case "Demon" -> Monsters::demon;
            case "Demon Lord" -> Monsters::demonLord;
            case "Ghouls" -> Monsters::ghoul;
            case "Night Stalker" -> Monsters::nightStalker;
            case "Shadow Demons" -> Monsters::shadowDemon;
            case "Skeletons" -> m -> m.person(Race.SKELETON, Dress.CLOTH, Hat.NONE, Weapon.SWORD, true, new Look()).walk();
            case "Werewolves" -> m -> m.person(Race.WEREWOLF, Dress.CLOTH, Hat.NONE, Weapon.CLAWS, false, new Look()).walk();
            case "Wraiths" -> Monsters::wraith;
            case "Zombies" -> Monsters::zombie;
            case "Chaos Spawn" -> Monsters::chaosSpawn;
            case "Chimeras" -> Monsters::chimera;
            case "Doom Bat" -> Monsters::doomBat;
            case "Efreet" -> m -> m.genie(Look.of(0xC8452E, 0x2E1A1A, Hair.SHORT).beard(Look.Beard.GOATEE).hat(0x5A2A2A).eyes(0xFFD34D).size(1.6, 1.1), Hat.HORNED_CAP, FIRE, true);
            case "Djinn" -> m -> m.genie(Look.of(0x4F8FD0, 0x1E2A44, Hair.SHORT).beard(Look.Beard.GOATEE).hat(0xF2EFE8), Hat.WRAPPED, new Color(0x7FC4F4), false);
            case "Fire Elemental" -> Monsters::fireElemental;
            case "Fire Giant" -> m -> m.person(Race.GIANT, Dress.PLATE, Hat.GREEK, Weapon.SWORD, true, armor(0xE0AE3E, 0xC8372F, 0xFFB43A)).walk();
            case "Storm Giant" -> m -> m.person(Race.GIANT, Dress.PLATE, Hat.GREEK, Weapon.STORM, false, armor(0x4A78B8, 0xE8F0FA, 0x9CE0FF)).walk();
            case "Colossus" -> Monsters::colossus;
            case "Stone Giant" -> Monsters::stoneGiant;
            case "Gargoyles" -> Monsters::gargoyle;
            case "Great Drake" -> m -> m.drake(new Color(0xC0342A), false);
            case "Sky Drake" -> m -> m.drake(new Color(0x3E78CC), true);
            case "Hell Hounds" -> Monsters::hellHound;
            case "Hydra" -> m -> m.hydra(9);
            case "Basilisk" -> Monsters::basilisk;
            case "Behemoth" -> Monsters::behemoth;
            case "Cockatrices" -> Monsters::cockatrice;
            case "Earth Elemental" -> Monsters::earthElemental;
            case "Giant Spiders" -> Monsters::spider;
            case "Gorgons" -> Monsters::gorgon;
            case "Great Wyrm" -> Monsters::wyrm;
            case "Sprites" -> Monsters::sprite;
            case "War Bears" -> Monsters::bear;
            case "Air Elemental" -> Monsters::airElemental;
            case "Floating Island" -> Monsters::island;
            case "Nagas" -> Monsters::naga;
            case "Phantom Beast" -> Monsters::phantomBeast;
            case "Phantom Warriors" -> Monsters::phantomWarrior;
            default -> null;
        };
        return what == null ? null : b -> what.accept(new Monsters(b));
    }

    /** Hydra z tyloma głowami, ile figur jeszcze żyje. */
    static Consumer<Brush> hydraWith(int heads) {
        return b -> new Monsters(b).hydra(heads);
    }

    private Person person(Race race, Dress dress, Hat hat, Weapon weapon, boolean shield, Look look) {
        return new Person(b, race, dress, hat, weapon, shield, look);
    }

    private static Look armor(int metal, int plume, int eyes) {
        Look l = new Look().shirt(metal, plume).metal(metal).hat(metal).eyes(eyes).legs(0xD9A47C, metal);
        l.skin = new Color(0xD9A47C);
        return l;
    }

    private Shape star(double x, double y, double r) {
        return poly(x, y - r, x + r * 0.25, y - r * 0.25, x + r, y, x + r * 0.25, y + r * 0.25, x, y + r, x - r * 0.25, y + r * 0.25, x - r, y, x - r * 0.25, y - r * 0.25);
    }

    // --- duchy i widma ---

    /** Zarys złożony z kilku kształtów, bez linii w środku. */
    private static java.awt.geom.Area union(Shape... shapes) {
        var all = new java.awt.geom.Area();
        for (Shape s : shapes) all.add(new java.awt.geom.Area(s));
        return all;
    }

    private void outline(Shape s, Color c, int fill, int edge, double width) {
        b.g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), fill));
        b.g.fill(s);
        b.g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), edge));
        b.g.setStroke(new java.awt.BasicStroke((float) width, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
        b.g.draw(s);
    }

    /** Prosty, przezroczysty duszek. */
    private void magicSpirit() {
        Color c = new Color(0xA8D8FF), eye = new Color(0x24406C);
        b.glow(0, -56, 60, new Color(0x8CC8FF));
        Shape ghost = union(
                blob(-24, -40, -25, -74, -15, -96, 2, -103, 19, -96, 28, -74, 27, -42, 22, -16, 17, -4, 9, -15, 1, -3, -8, -15, -18, -2, -27, -12, -38, -8, -29, -22),
                limb(-20, -62, 7, -38, -50, 4.6), limb(22, -62, 7, 41, -66, 4.6));
        outline(ghost, c, 95, 70, 5);
        outline(ghost, new Color(0xF0FAFF), 30, 230, 1.5);
        b.g.setColor(eye);
        b.g.fill(oval(1, -76, 3.6, 5.4));
        b.g.fill(oval(15, -76, 3.6, 5.4));
        b.g.fill(oval(8.4, -62, 3, 3.8));
        b.dot(2.2, -78, 1.2, Color.WHITE);
        b.dot(16.2, -78, 1.2, Color.WHITE);
    }

    private void guardianSpirit() {
        Color c = new Color(0xFFE08A);
        b.glow(2, -58, 62, c);
        b.ghost = c;
        b.at(0, -8, 1, 1, () -> {
            b.part(blob(-12, -44, 12, -44, 18, -24, 12, -8, 18, 6, 6, -2, 0, 8, -7, -2, -18, 6, -13, -10, -17, -26), c);
            Look l = Look.of(0xFFFFFF, 0xFFFFFF, Hair.LONG);
            person(Race.HIGH_MAN, Dress.WHITE_ROBE, Hat.NONE, Weapon.SWORD, true, l).bust();
        });
        b.ghost = null;
        for (double[] p : new double[][] {{-34, -84, 5}, {36, -24, 4}, {-28, -20, 4}, {30, -100, 5}}) {
            b.g.setColor(light(c, 0.6));
            b.g.fill(star(p[0], p[1], p[2]));
        }
    }

    private void phantomWarrior() {
        b.ghost = new Color(0x6FB8FF);
        person(Race.HIGH_MAN, Dress.CLOTH, Hat.HELM, Weapon.PIKE, false, new Look()).walk();
    }

    private void phantomBeast() {
        b.glow(0, -60, 70, new Color(0x4F8CFF));
        b.ghost = new Color(0x5FA4FF);
        person(Race.WEREWOLF, Dress.CLOTH, Hat.NONE, Weapon.CLAWS, false, new Look().size(1.6, 1.25)).walk();
        b.ghost = null;
        b.glow(11, -103, 7, new Color(0xBFE4FF));
    }

    /** Niewidzialny, więc tylko ledwie widoczny obrys. */
    private void nightStalker() {
        Color c = new Color(0xC8C0E8);
        Shape stalker = union(
                blob(-24, 0, -20, -50, -14, -86, 0, -96, 16, -86, 22, -50, 28, 0, 16, -7, 9, 1, 1, -7, -7, 1, -15, -7),
                blob(-12, -82, -13, -104, 0, -118, 13, -106, 15, -90, 6, -80), limb(14, -78, 6, 32, -62, 4.6), limb(32, -62, 4.6, 42, -76, 3.4),
                limb(-12, -76, 6, -30, -58, 4.6), limb(-30, -58, 4.6, -36, -40, 3.4),
                poly(-39, -41, -36, -39, -44, -26), poly(-37.6, -40, -34.4, -39, -37, -23), poly(-35, -40, -32.6, -41, -30, -26),
                poly(38, -76, 41, -78, 40, -93), poly(40, -77, 43.4, -78, 46, -92), poly(42, -75, 45, -75, 52, -87));
        outline(stalker, c, 22, 34, 4);
        outline(stalker, c, 0, 150, 1.1);
        outline(blob(-4, -88, -4, -101, 5, -107, 12, -99, 11, -88, 4, -84), c, 0, 80, 1);
        for (double x : new double[] {2, 8.6}) b.dot(x, -97, 1.3, new Color(255, 90, 80, 150));
    }

    private void shadowDemon() {
        Color c = new Color(0x3A2456), flame = new Color(0x9A4CFF);
        for (double[] p : new double[][] {{-18, -30, 30}, {0, -60, 40}, {14, -90, 30}, {2, -20, 26}}) b.glow(p[0], p[1], p[2], new Color(0x7A34D8));
        b.part(blob(-3, 4, -12, -14, -8, -26, -20, -34, -13, -50, -24, -66, -13, -76, -16, -98, -4, -90, 2, -112, 9, -94, 20, -102, 17, -80, 28, -70, 17, -56, 22, -36, 9, -26, 8, -10), flame);
        b.part(blob(-1, -4, -7, -26, -10, -52, -9, -74, 1, -80, 11, -74, 12, -52, 7, -28), c);
        b.part(limb(-7, -70, 4.4, -24, -54, 3), c);
        b.part(limb(-24, -54, 3, -30, -34, 2), c);
        b.part(limb(10, -70, 4.4, 26, -62, 3), c);
        b.part(limb(26, -62, 3, 36, -78, 2), c);
        for (int i = -1; i < 2; i++) {
            b.part(poly(-31 + i * 3, -35, -29 + i * 3, -35, -31 + i * 5, -23), c);
            b.part(poly(35 + i * 3, -78, 37 + i * 3, -78, 37 + i * 5, -90), c);
        }
        b.part(blob(-9, -78, -11, -92, -18, -104, -5, -97, 3, -99, 12, -97, 22, -106, 15, -90, 10, -78, 1, -73), c);
        b.glow(-1, -87, 6, new Color(0xFF7AF0));
        b.glow(7.4, -87, 6, new Color(0xFF7AF0));
    }

    private void wraith() {
        Color c = new Color(0x34303E);
        b.part(blob(-8, -66, 12, -66, 18, -36, 14, -16, 22, 4, 9, -6, 2, 8, -5, -6, -14, 6, -13, -12, -26, -6, -18, -28, -17, -48), c);
        b.line(dark(c, 0.5), 1.4, -4, -56, -8, -14);
        b.line(dark(c, 0.5), 1.4, 6, -56, 9, -14);
        b.part(limb(10, -62, 6, 26, -58, 7), c);
        b.part(limb(-10, -62, 6, -22, -48, 7), c);
        Color bone = new Color(0xDCD8B8);
        for (int i = -1; i < 2; i++) {
            b.rod(bone, 1.5, 30, -58 + i * 2.4, 38, -60 + i * 4, 44, -56 + i * 5);
            b.rod(bone, 1.5, -24 + i * 2, -42, -27 + i * 4, -33, -25 + i * 5, -26);
        }
        b.part(blob(-13, -62, -14, -84, -4, -99, 8, -97, 17, -84, 16, -68, 8, -60), c);
        b.at(0, -70, 0.95, 0.95, () -> {
            b.part(blob(-6, -10, -4, -19, 3, -21, 11, -16, 11, -8, 8, 0, 1, 1, -3, -5), bone);
            for (double x : new double[] {2, 8.2}) {
                b.part(oval(x, -11.5, 2.5, 3), INK);
                b.glow(x, -11.5, 6, new Color(0x6CFF7A));
            }
            b.line(INK, 1, 2, -3, 8, -3.4);
        });
        b.part(limb(-12, -64, 3, 14, -64, 3), dark(b.banner, 0.2));
    }

    // --- dwunożne ---

    private void angel(boolean arch) {
        Color wing = new Color(0xF6F4EE);
        if (arch) b.glow(0, -66, 74, Gear.HOLY);
        if (arch) {
            b.at(6, -52, -0.62, -0.62, () -> gear.birdWing(wing));
            b.at(-6, -52, 0.7, -0.62, () -> gear.birdWing(wing));
        }
        b.at(7, -58, -0.8, 1.05, () -> gear.birdWing(dark(wing, 0.1)));
        b.at(-7, -58, 0.95, 1.05, () -> gear.birdWing(wing));
        Look l = new Look().shirt(arch ? 0xE8BC4E : 0xF4F1EA, arch ? 0xFFF4C8 : 0xDDB04A).mark(Mark.HALO).metal(0xF0CC66);
        if (arch) {
            b.part(blob(-11, -42, 11, -42, 15, -22, 17, -4, 8, -1, -4, -3, -15, -1, -17, -6, -14, -24), new Color(0xF4F1EA));
            b.line(GOLD, 2, -16, -6, -4, -4.5, 8, -2.6, 16, -5);
            person(Race.ANGEL, Dress.PLATE, Hat.NONE, Weapon.GREATSWORD, false, l).bust();
        } else {
            person(Race.ANGEL, Dress.WHITE_ROBE, Hat.NONE, Weapon.BLADE, false, l).walk();
        }
    }

    private void demon() {
        b.at(8, -62, -0.9, 1, () -> gear.batWing(new Color(0x6A2238)));
        b.at(-8, -62, 1, 1, () -> gear.batWing(new Color(0x8E2E48)));
        b.part(blob(-6, -36, -22, -24, -38, -30, -44, -46, -36, -16, -18, -12, -2, -28), new Color(0xC0506E));
        b.part(poly(-49, -44, -44, -58, -38, -45), new Color(0x5A2238));
        person(Race.DEMON, Dress.CLOTH, Hat.NONE, Weapon.CLAWS, false, new Look()).walk();
    }

    private void demonLord() {
        Color c = new Color(0xB8486A), belly = light(c, 0.22);
        b.at(18, -78, -1.1, 1.05, () -> gear.batWing(new Color(0x5A1E36)));
        b.at(-18, -78, 1.15, 1.05, () -> gear.batWing(new Color(0x7E2844)));
        for (int s : new int[] {-1, 1}) {
            b.part(limb(s * 18, -26, 13, s * 21, -8, 9), s < 0 ? dark(c, 0.2) : c);
            for (int i = 0; i < 3; i++) b.tooth(s * 21 - 7 + i * 6, -3, s * 21 - 2 + i * 6, -3, s * 21 - 3 + i * 7, 5);
        }
        b.part(blob(-40, -40, -36, -72, -18, -90, 10, -92, 32, -76, 42, -44, 28, -16, 0, -10, -28, -16), c);
        b.part(blob(-26, -40, -20, -62, 4, -70, 28, -60, 32, -38, 18, -20, 0, -17, -18, -22), belly);
        for (int i = 0; i < 3; i++) b.line(dark(belly, 0.35), 1.5, -18, -50 + i * 11, 4, -45 + i * 11, 26, -50 + i * 11);
        b.part(limb(-32, -72, 11, -48, -50, 9), c);
        b.part(limb(-48, -50, 9, -42, -32, 6.4), c);
        b.part(limb(32, -72, 11, 52, -62, 9), c);
        b.part(limb(52, -62, 9, 58, -84, 6.4), c);
        for (int i = -1; i < 2; i++) {
            b.tooth(-44 + i * 5, -27, -40 + i * 5, -27, -42 + i * 6, -17);
            b.tooth(56 + i * 5, -89, 60 + i * 5, -89, 58 + i * 6, -100);
        }
        // Głowa: świński ryj, owadzie oczy i żuwaczki.
        b.part(blob(-8, -108, -22, -120, -26, -138, -14, -126, -2, -116), BONE);
        b.part(blob(12, -114, 24, -124, 32, -140, 28, -120, 18, -106), BONE);
        b.part(blob(-15, -88, -14, -108, 4, -118, 22, -110, 25, -92, 12, -80, -6, -80), c);
        b.part(blob(6, -101, 18, -102, 24, -94, 18, -88, 7, -89), light(c, 0.2));
        b.dot(12, -95, 1.8, INK);
        b.dot(18, -95, 1.8, INK);
        b.part(oval(-1, -105, 5.4, 6), new Color(0xE0A020));
        b.part(oval(17, -108, 5, 5.4), new Color(0xE0A020));
        b.dot(-2.6, -107, 1.5, Color.WHITE);
        b.dot(15.6, -110, 1.4, Color.WHITE);
        b.part(blob(-4, -88, 4, -86, 8, -76, 2, -70, 3, -78, -3, -83), BONE);
        b.part(blob(24, -88, 16, -86, 13, -76, 19, -70, 18, -78, 23, -82), BONE);
        b.glow(58, -110, 17, Gear.DOOM);
    }

    private void ghoul() {
        person(Race.GHOUL, Dress.CLOTH, Hat.NONE, Weapon.CLAWS, false, Look.of(0x6FA04E, 0x3E5A30, Hair.BALD).eyes(0xFFE24A)).walk();
        Color boil = new Color(0xB8CC5A);
        for (double[] p : new double[][] {{-7, -58, 2.4}, {6, -50, 2}, {-3, -46, 1.7}, {9, -61, 1.6}, {-10, -20, 2}, {8, -26, 2.2}, {-5, -84, 1.8}}) b.part(oval(p[0], p[1], p[2], p[2]), boil);
        for (int i = 0; i < 4; i++) b.tooth(1 + i * 2.2, -68, 3 + i * 2.2, -68, 2 + i * 2.2, -64.6);
    }

    private void zombie() {
        Look l = Look.of(0x8FA07A, 0x4A4438, Hair.SHORT).shirt(0x6E6656, 0x4A4438).legs(0x5E5648, 0x8FA07A);
        l.eyes = new Color(0xE8F0B0);
        person(Race.ZOMBIE, Dress.CLOTH, Hat.NONE, Weapon.GRASP, false, l).walk();
        b.part(blob(-9, -52, -3, -54, 0, -47, -6, -43), new Color(0x7E3A36));
        b.line(BONE, 1.4, -7, -50, -2, -51);
        b.line(BONE, 1.4, -6, -47, -2, -48);
        b.part(poly(-12, -30, -5, -32, -4, -20, -9, -25, -12, -16), new Color(0x6E6656));
        b.part(poly(4, -31, 12, -31, 13, -18, 9, -24, 5, -17), new Color(0x6E6656));
        b.line(INK, 1.2, 2, -74, 9, -74.6);
        for (int i = 0; i < 3; i++) b.line(INK, 0.9, 3 + i * 2.4, -75.6, 3 + i * 2.4, -72.8);
    }

    private void deathKnight() {
        beasts.horse(new Color(0x24212C), new Color(0x4A4460), null, Wings.NONE, true);
        b.glow(51, -84, 7, RED);
        b.part(blob(-14, -60, 0, -57, 14, -62, 13, -46, 0, -42, -14, -46), dark(b.banner, 0.2));
        b.at(0, -32, 0.9, 0.9, () -> {
            Look l = new Look().shirt(0x3A3846, 0x8A8A9A).metal(0x4A4858).cape(0x1E1A26).eyes(0xFF3A2A).legs(0x2C2A36, 0x24222C).size(1, 1);
            person(Race.SKELETON, Dress.PLATE, Hat.NONE, Weapon.SCYTHE, false, l).ride();
            b.g.setColor(new Color(0x1E1A26));
            b.part(blob(-9, -66, -13, -86, -5, -100, 7, -99, 13, -91, 3, -93, -5, -86, -5, -72), new Color(0x2A2634));
        });
    }

    private void gargoyle() {
        Color wing = new Color(0x7A828A);
        b.at(8, -60, -0.8, 0.95, () -> gear.batWing(dark(wing, 0.2)));
        b.at(-8, -60, 0.95, 0.95, () -> gear.batWing(wing));
        person(Race.GARGOYLE, Dress.CLOTH, Hat.NONE, Weapon.CLAWS, false, new Look().eyes(0xFF8A3A)).walk();
        Color crack = dark(wing, 0.55);
        b.line(crack, 1.1, -8, -62, -4, -56, -7, -50);
        b.line(crack, 1.1, 8, -48, 5, -43);
        b.line(crack, 1.1, 9, -28, 12, -22, 10, -17);
    }

    private void colossus() {
        Look l = new Look().shirt(0xE8B840, 0xFFF0B8).metal(0xF0C850).hat(0xE8B840).legs(0xD8A430, 0xC8942A).eyes(0xFFFFFF).size(1.62, 1.3);
        l.skin = new Color(0xE0B040);
        person(Race.GIANT, Dress.PLATE, Hat.GREEK, Weapon.FISTS, false, l).walk();
        b.part(blob(26, -100, 34, -116, 50, -120, 62, -110, 60, -96, 46, -88, 32, -90), new Color(0x8E8C88));
        for (double[] p : new double[][] {{-10, -84, 6}, {14, -62, 5}, {-20, -24, 5}}) {
            b.g.setColor(new Color(255, 255, 255, 200));
            b.g.fill(star(p[0], p[1], p[2]));
        }
    }

    private void stoneGiant() {
        Look l = Look.of(0xB8947A, 0x6A4A30, Hair.WILD).shirt(0x8A6038, 0x5A3E24).legs(0x6E4C2E, 0xB8947A).beard(Look.Beard.FULL);
        person(Race.GIANT, Dress.LEATHER, Hat.NONE, Weapon.CLUB, false, l).walk();
        for (double[] p : new double[][] {{-12, -74}, {3, -58}, {12, -76}, {-8, -44}}) {
            for (int i = 0; i < 5; i++) b.dot(p[0] + 2.6 * Math.cos(i * 1.257), p[1] + 2.6 * Math.sin(i * 1.257), 1.8, p[0] < 0 ? new Color(0xF6F0FF) : new Color(0xF2A0C0));
            b.dot(p[0], p[1], 1.5, YELLOW);
        }
    }

    private void sprite() {
        Color wing = new Color(0x8AD4F8);
        for (double[] p : new double[][] {{-30, -14, 5}, {-40, -24, 4}, {-24, -4, 4}, {-48, -36, 3}, {-36, -8, 3}}) {
            b.glow(p[0], p[1], p[2] * 2.2, new Color(0x5FB4FF));
            b.g.setColor(Color.WHITE);
            b.g.fill(star(p[0], p[1], p[2]));
        }
        for (int s : new int[] {1, -1}) b.at(-3 * s, -46, s, 1, () -> {
            b.part(blob(0, 0, -14, -30, -38, -42, -46, -26, -36, -6, -14, 2), s < 0 ? dark(wing, 0.15) : wing);
            b.part(blob(0, 2, -16, 4, -32, 16, -26, 30, -12, 24, -2, 10), s < 0 ? new Color(0x9A8AE8) : new Color(0xB4A4F8));
            b.part(oval(-32, -26, 5, 6), new Color(0xFFD9F0));
            b.part(oval(-20, 16, 3.6, 4), new Color(0xFFD9F0));
        });
        Look l = Look.of(0xF6D8C0, 0x3E7AE0, Hair.LONG).shirt(0x6DB84A, 0xC8F09A).legs(0xF6D8C0, 0x6DB84A).power(0x7FD0FF);
        person(Race.SPRITE, Dress.CLOTH, Hat.NONE, Weapon.FISTS, false, l).walk();
        b.part(poly(-10, -30, 10, -30, 12, -18, 7, -22, 3, -15, -2, -22, -6, -15, -11, -20), new Color(0x5DA03E));
        b.glow(21, -64, 13, new Color(0x7FD0FF));
    }

    private void genie(Look look, Hat hat, Color vortex, boolean fire) {
        look.power = vortex;
        for (int i = 0; i < 6; i++) {
            double y = 2 - i * 8, r = 5 + i * 4.4, x = Math.sin(i * 1.3) * 5;
            Color c = i % 2 == 0 ? vortex : light(vortex, 0.3);
            b.part(blob(x - r, y - 4, x, y - 9, x + r, y - 5, x + r * 0.8, y + 2, x, y + 4, x - r * 0.8, y + 1), c);
        }
        if (fire) for (int i = 0; i < 5; i++) {
            int s = i;
            b.at(-24 + s * 12, -30 - (s % 2) * 6, 1, 1, () -> gear.flame(0.5));
        }
        b.at(0, -10, 1, 1, () -> {
            look.trousers = GOLD;
            look.shirt = look.skin;
            look.trim = GOLD;
            person(Race.GENIE, Dress.CLOTH, hat, Weapon.FISTS, false, look).bust();
            if (!fire) {
                b.part(limb(30, -66, 7, 32, -69, 7), GOLD);
                b.part(limb(-30, -56, 7, -30, -53, 7), GOLD);
            }
        });
        b.glow(38, -100, 17, vortex);
    }

    private void naga() {
        Color tail = new Color(0x4E9A6A);
        double[][] t = {{-2, -44, 13}, {12, -26, 13}, {4, -11, 12}, {-20, -8, 10}, {-40, -14, 8}, {-52, -28, 5.4}, {-50, -42, 3}};
        for (int i = t.length - 2; i >= 0; i--) b.part(limb(t[i][0], t[i][1], t[i][2], t[i + 1][0], t[i + 1][1], t[i + 1][2]), i % 2 == 0 ? tail : dark(tail, 0.08));
        b.part(poly(-53, -40, -66, -56, -50, -50, -40, -60, -46, -40), light(tail, 0.2));
        for (int i = 0; i < 3; i++) b.line(light(tail, 0.4), 1.6, 4 + i * 3, -36 + i * 9, 14 + i * 2, -34 + i * 9);
        Look l = Look.of(0x6FA8D8, 0x3E9A5A, Hair.WILD).shirt(0x2E8A7A, 0xB8F0C8).eyes(0xF4F06A).size(0.98, 1);
        b.at(0, -18, 1, 1, () -> {
            person(Race.HIGH_MAN, Dress.LEATHER, Hat.NONE, Weapon.TRIDENT, false, l).bust();
            for (int s = 0; s < 3; s++) b.part(poly(-8 - s * 1.4, -84 + s * 5, -19 - s, -88 + s * 6, -8 - s * 0.6, -78 + s * 5), new Color(0x8CD0E8));
        });
    }

    // --- czworonogi ---

    private void unicorn() {
        beasts.horse(new Color(0xF2F0EC), new Color(0xE8BC4E), null, Wings.NONE, true);
        b.part(poly(46, -93, 66, -119, 51, -90), GOLD);
        for (int i = 0; i < 3; i++) b.line(light(GOLD, 0.6), 1.1, 50 + i * 4, -97 - i * 6, 53.4 + i * 4, -95 - i * 6);
        b.glow(66, -119, 9, Gear.HOLY);
    }

    private void hellHound() {
        Color c = new Color(0x4A2426);
        for (int i = 0; i < 6; i++) {
            int s = i;
            b.at(-34 + s * 11, -40 - s * 3.6, 1, 1, () -> b.turn(0, 0, -28, 1, () -> gear.flame(0.7)));
        }
        beasts.wolf(c);
        b.glow(50, -64, 8, YELLOW);
        b.turn(68, -55, 82, 1, () -> gear.flame(1.1));
        for (int i = 0; i < 3; i++) b.line(FIRE, 1.6, -20 + i * 14, -44, -16 + i * 14, -37, -20 + i * 14, -31);
    }

    private void bear() {
        Color c = new Color(0x7A5232);
        for (double[] p : new double[][] {{-24, -16}, {26, 32}}) paw(p[0], p[1], dark(c, 0.35));
        b.part(oval(-48, -52, 6, 5.4), c);
        b.part(blob(-48, -44, -42, -68, -18, -76, 6, -72, 28, -82, 46, -70, 46, -48, 32, -30, 0, -24, -34, -26), c);
        for (double[] p : new double[][] {{-36, -36}, {18, 20}}) paw(p[0], p[1], c);
        b.part(limb(34, -72, 10, 46, -46, 9), b.banner);
        b.dot(44, -48, 3, GOLD);
        b.part(oval(38, -94, 6.4, 6), c);
        b.part(blob(30, -74, 34, -92, 50, -97, 66, -88, 68, -72, 56, -62, 40, -62), c);
        b.part(oval(56, -96, 6, 5.6), c);
        b.part(blob(58, -80, 70, -82, 80, -74, 76, -66, 62, -64), light(c, 0.3));
        b.part(oval(78, -76, 4, 3), INK);
        b.line(INK, 1.4, 76, -68, 64, -67);
        b.tooth(69, -67.6, 72, -67.8, 71, -62.6);
        b.dot(59, -82, 2, INK);
        b.line(dark(c, 0.6), 1.8, 53, -87, 61, -86);
    }

    private void paw(double x, double foot, Color c) {
        b.part(limb(x, -40, 14, foot, -10, 9.4), c);
        b.part(blob(foot - 10, -8, foot + 4, -10, foot + 15, -3, foot + 13, 2, foot - 9, 2), c);
        for (int i = 0; i < 3; i++) b.tooth(foot + 5 + i * 3.6, -3, foot + 8.6 + i * 3.6, -2, foot + 10 + i * 4, 3);
    }

    private void gorgon() {
        Color c = new Color(0xC08A3A);
        b.at(8, -58, -0.75, 0.95, () -> gear.birdWing(dark(c, 0.25)));
        b.rod(c, 3, -44, -56, -56, -40, -54, -22);
        b.part(oval(-54, -18, 4, 7), dark(c, 0.4));
        beasts.leg(-24, -34, -16, -18, -20, -4, dark(c, 0.35), INK);
        beasts.leg(24, -34, 34, -20, 30, -5, dark(c, 0.35), INK);
        b.part(blob(-44, -48, -36, -64, -10, -62, 14, -72, 36, -70, 46, -52, 36, -32, 8, -26, -20, -30, -38, -30), c);
        beasts.leg(-32, -38, -36, -20, -33, -3, c, INK);
        beasts.leg(22, -38, 24, -19, 21, -3, c, INK);
        b.part(blob(38, -80, 28, -90, 26, -106, 38, -94, 50, -86), BONE);
        b.part(blob(54, -84, 64, -92, 76, -104, 72, -88, 60, -76), BONE);
        b.part(blob(32, -64, 38, -82, 54, -86, 66, -76, 72, -56, 62, -46, 48, -50, 38, -54), c);
        b.part(blob(58, -62, 70, -62, 75, -53, 66, -46, 57, -50), light(c, 0.25));
        b.dot(70, -55, 1.6, INK);
        b.rod(IRON, 1.5, 66, -50, 69, -44, 73, -47, 72, -52);
        b.glow(56, -72, 7, new Color(0x6CFF7A));
        for (int i = 0; i < 4; i++) for (int j = 0; j < 2; j++) b.line(dark(c, 0.4), 1.1, -26 + i * 13, -48 + j * 9, -20 + i * 13, -44 + j * 9, -14 + i * 13, -48 + j * 9);
        b.at(-8, -58, 0.95, 1, () -> gear.birdWing(c));
    }

    private void chimera() {
        Color c = new Color(0xC58A4A), goat = new Color(0xD8D0C4), snake = new Color(0x4E9A4A);
        b.at(4, -52, -0.72, 0.9, () -> gear.batWing(new Color(0x5A2A2A)));
        b.rod(c, 3.4, -36, -44, -52, -40, -60, -54);
        b.part(oval(-61, -58, 5, 6), dark(c, 0.4));
        // Wąż z tyłu, koza pośrodku, lew z przodu.
        for (double[] p : new double[][] {{4, -54, 7, -6, -80, 6}, {-6, -80, 6, 2, -102, 5.4}}) b.part(limb(p[0], p[1], p[2], p[3], p[4], p[5]), snake);
        b.part(blob(-5, -104, -1, -114, 11, -115, 23, -107, 21, -101, 7, -98), snake);
        b.dot(10, -109, 1.8, YELLOW);
        b.line(RED, 1.4, 22, -104, 29, -104, 32, -107);
        b.line(RED, 1.4, 29, -104, 32, -101);
        beasts.lionBody(c);
        b.part(limb(26, -54, 9, 36, -76, 7), goat);
        b.part(blob(32, -90, 22, -96, 16, -108, 28, -101, 38, -92), BONE);
        b.part(blob(30, -80, 34, -92, 46, -93, 58, -82, 58, -75, 46, -73, 36, -72), goat);
        b.part(poly(50, -74, 56, -75, 52, -64), goat);
        b.dot(45, -86, 1.7, YELLOW);
        b.dot(56, -80, 1, INK);
        b.part(blob(18, -56, 24, -70, 40, -74, 56, -68, 62, -52, 54, -36, 38, -32, 24, -40), new Color(0x8A4A24));
        b.part(blob(34, -56, 40, -66, 54, -65, 64, -56, 62, -47, 50, -42, 38, -46), c);
        b.part(oval(64, -55, 2.6, 2), INK);
        b.dot(51, -59, 1.8, YELLOW);
        b.line(INK, 1.3, 63, -49.6, 51, -48);
        b.tooth(56, -49, 59, -49.4, 58, -44.6);
        b.turn(67, -50, 86, 1, () -> gear.flame(0.7));
        b.at(-8, -50, 0.9, 0.95, () -> gear.batWing(new Color(0x7A3A34)));
    }

    // --- gady ---

    private void drake(Color c, boolean storm) {
        b.at(8, -58, -1.15, 1.45, () -> gear.batWing(dark(c, 0.35)));
        beasts.dragon(c, false);
        b.at(-10, -58, 1.3, 1.45, () -> gear.batWing(c));
        if (storm) {
            for (double[] p : new double[][] {{0, 0}, {4, 9}}) {
                b.rod(new Color(0xBFE8FF), 2.4, 68, -74 + p[1] * 0.4, 82, -78 + p[1], 80, -68 + p[1], 96, -72 + p[1] * 1.6, 93, -62 + p[1], 108, -64 + p[1] * 2);
            }
            b.glow(72, -74, 14, new Color(0x7FC8FF));
        } else {
            b.turn(66, -72, 88, 1, () -> gear.flame(1.7));
        }
    }

    private void reptileHead(double x, double y, double k, Color c, boolean flame) {
        b.at(x, y, k, k, () -> {
            b.part(poly(-2, -8, -12, -14, -5, -3), BONE);
            b.part(blob(-8, 3, -6, -8, 4, -11, 14, -7, 24, -3, 25, 2, 14, 5, 2, 8), c);
            b.line(INK, 1.4, 24, 1.4, 12, 1.4, 6, 0.4);
            for (int i = 0; i < 3; i++) b.tooth(12 + i * 4, 1.4, 15 + i * 4, 1.4, 13.6 + i * 4, 5.6);
            b.dot(6, -5, 2.2, YELLOW);
            b.dot(6.6, -5, 1, INK);
            if (flame) b.turn(26, 1, 88, 1, () -> gear.flame(0.6));
        });
    }

    private void hydra(int heads) {
        Color c = new Color(0x4E9A4A);
        double[][] tail = {{-34, -34, 15}, {-58, -22, 10}, {-80, -20, 6}, {-98, -32, 3}};
        for (int i = 0; i < 3; i++) b.part(limb(tail[i][0], tail[i][1], tail[i][2], tail[i + 1][0], tail[i + 1][1], tail[i + 1][2]), c);
        b.part(limb(-14, -26, 11, -8, -6, 8), dark(c, 0.35));
        b.part(limb(26, -26, 11, 32, -6, 8), dark(c, 0.35));
        // Dalsze szyje najpierw; głowa z numerem i znika, gdy zginie i-ta figura.
        double[][] h = {{30, -58}, {-28, -92}, {50, -78}, {-10, -112}, {58, -100}, {14, -96}, {36, -118}, {8, -128}, {28, -88}};
        for (int i = h.length - 1; i >= 0; i--) {
            double bx = 2 + h[i][0] * 0.3, mx = (bx + h[i][0]) / 2 - 7, my = (-50 + h[i][1]) / 2 - 2;
            Color n = i % 2 == 0 ? c : dark(c, 0.14);
            if (i < heads) {
                b.part(limb(bx, -46, 7.4, mx, my, 5.6), n);
                b.part(limb(mx, my, 5.6, h[i][0], h[i][1], 4.6), n);
                reptileHead(h[i][0] + 2, h[i][1] - 1, 0.86, n, i % 4 == 2);
            } else {
                b.part(limb(bx, -46, 7, mx * 0.7 + bx * 0.3, my * 0.6 - 18, 5), n);
                b.part(oval(mx * 0.7 + bx * 0.3, my * 0.6 - 21, 4.4, 2.6), new Color(0x9A2E2E));
            }
        }
        b.part(blob(-46, -32, -36, -54, -8, -62, 22, -60, 42, -44, 42, -26, 20, -14, -20, -14), c);
        b.part(blob(-20, -20, 14, -24, 40, -38, 42, -26, 20, -13, -14, -13), light(c, 0.35));
        for (double x : new double[] {-30, 20}) {
            b.part(limb(x, -28, 12.5, x - 1, -7, 9), c);
            for (int i = 0; i < 3; i++) b.tooth(x - 4 + i * 5, -2, x + i * 5, -2, x - 1 + i * 5.4, 4);
        }
    }

    private void basilisk() {
        Color c = new Color(0x5E9A4E);
        for (double x : new double[] {-26, 4, 32}) b.part(limb(x + 6, -22, 7.5, x + 12, -4, 5.6), dark(c, 0.35));
        double[][] tail = {{-40, -28, 14}, {-64, -20, 9}, {-86, -12, 5}, {-104, -12, 2.4}};
        for (int i = 0; i < 3; i++) b.part(limb(tail[i][0], tail[i][1], tail[i][2], tail[i + 1][0], tail[i + 1][1], tail[i + 1][2]), c);
        b.part(blob(-52, -28, -38, -44, -4, -50, 32, -48, 48, -34, 40, -18, 0, -12, -40, -15), c);
        b.part(blob(-38, -16, 0, -15, 40, -22, 36, -14, 0, -9, -36, -11), light(c, 0.4));
        for (int i = 0; i < 9; i++) b.part(poly(-60 + i * 12, -36 - Math.sin(i / 8.0 * Math.PI) * 12, -56 + i * 12, -48 - Math.sin(i / 8.0 * Math.PI) * 13, -49 + i * 12, -37 - Math.sin(i / 8.0 * Math.PI) * 12), dark(c, 0.2));
        for (double x : new double[] {-34, -4, 26}) {
            b.part(limb(x, -24, 9, x - 1, -5, 6.4), c);
            for (int i = 0; i < 3; i++) b.tooth(x - 1 + i * 4, -2, x + 2.6 + i * 4, -2, x + 2 + i * 4.4, 3);
        }
        b.part(blob(38, -30, 56, -32, 84, -27, 100, -20, 96, -14, 60, -14, 40, -18), dark(c, 0.1));
        b.part(blob(34, -30, 40, -50, 56, -53, 70, -44, 92, -42, 105, -36, 103, -28, 78, -28, 50, -28), c);
        for (int i = 0; i < 7; i++) {
            b.tooth(62 + i * 6, -28.6, 65.6 + i * 6, -28.8, 64 + i * 6, -22.6);
            if (i < 6) b.tooth(65 + i * 5.4, -18.4, 68 + i * 5.4, -18.4, 66.6 + i * 5.4, -24);
        }
        b.dot(100, -38, 1.4, INK);
        b.glow(58, -46, 13, new Color(0x4FF0D0));
        b.dot(58, -46, 2.6, new Color(0xE0FFF8));
        b.dot(58.6, -46, 1.1, INK);
    }

    private void behemoth() {
        Color c = new Color(0xB03E32), plate = new Color(0xE09A4A);
        for (double x : new double[] {-24, 32}) b.part(limb(x, -36, 12, x + 5, -7, 9), dark(c, 0.35));
        double[][] tail = {{-46, -48, 16}, {-74, -36, 10}, {-98, -36, 6}, {-116, -48, 3}};
        for (int i = 0; i < 3; i++) b.part(limb(tail[i][0], tail[i][1], tail[i][2], tail[i + 1][0], tail[i + 1][1], tail[i + 1][2]), c);
        for (double[] p : new double[][] {{-104, -42, -30}, {-112, -46, -10}}) b.turn(p[0], p[1], p[2], 1, () -> b.part(poly(-3, 0, 0, -17, 3, 0), BONE));
        double[][] ridge = {{-88, -44, 9}, {-72, -48, 12}, {-54, -62, 17}, {-34, -78, 22}, {-10, -88, 26}, {14, -86, 23}, {34, -74, 17}, {48, -62, 11}};
        for (double[] p : ridge) b.turn(p[0], p[1] + 4, (p[0] + 6) * 0.35, 1, () -> b.part(poly(-p[2] * 0.42, 0, -p[2] * 0.55, -p[2] * 0.6, 0, -p[2] * 1.25, p[2] * 0.55, -p[2] * 0.6, p[2] * 0.42, 0), plate));
        b.part(blob(-62, -46, -44, -72, -10, -86, 26, -78, 50, -56, 46, -34, 10, -24, -40, -26), c);
        b.part(blob(-40, -29, 6, -28, 46, -40, 42, -30, 10, -21, -36, -23), light(c, 0.35));
        for (double x : new double[] {-36, 22}) {
            b.part(limb(x, -38, 14, x - 1, -8, 10.5), c);
            for (int i = 0; i < 3; i++) b.tooth(x - 5 + i * 6, -2, x + i * 6, -2, x - 1 + i * 6.4, 4);
        }
        b.part(limb(44, -52, 13, 64, -44, 9), c);
        b.part(blob(54, -48, 62, -60, 78, -59, 94, -46, 94, -36, 76, -32, 60, -34), c);
        b.part(poly(66, -58, 62, -74, 74, -59), BONE);
        b.part(poly(82, -54, 88, -67, 89, -50), BONE);
        b.dot(75, -50, 2.2, YELLOW);
        b.dot(75.6, -50, 1, INK);
        b.dot(91, -44, 1.3, INK);
        b.line(INK, 1.5, 93, -38, 76, -37);
        for (int i = 0; i < 3; i++) b.tooth(80 + i * 4, -37.6, 83 + i * 4, -37.8, 81.6 + i * 4, -33);
        for (int i = 0; i < 4; i++) for (int j = 0; j < 2; j++) b.line(dark(c, 0.4), 1.2, -34 + i * 18, -62 + j * 13, -27 + i * 18, -57 + j * 13, -20 + i * 18, -62 + j * 13);
    }

    private void cockatrice() {
        Color c = new Color(0x6E9A4E), feathers = new Color(0xE8E2D4), comb = new Color(0xD03A32);
        b.at(4, -52, -0.7, 0.9, () -> gear.batWing(new Color(0x3E6A3A)));
        double[][] tail = {{-20, -36, 10}, {-38, -24, 6.4}, {-56, -24, 4}, {-68, -38, 2.2}};
        for (int i = 0; i < 3; i++) b.part(limb(tail[i][0], tail[i][1], tail[i][2], tail[i + 1][0], tail[i + 1][1], tail[i + 1][2]), c);
        b.part(poly(-73, -36, -72, -53, -63, -40), comb);
        b.part(limb(6, -30, 7, 14, -14, 4), dark(c, 0.3));
        b.rod(GOLD, 2.6, 14, -12, 12, -2, 21, 0);
        b.rod(GOLD, 2.6, 12, -2, 6, 1);
        b.part(blob(-28, -40, -14, -56, 10, -60, 24, -50, 20, -32, 2, -22, -18, -26), c);
        b.part(limb(-6, -32, 8, -8, -14, 4.4), c);
        b.rod(GOLD, 2.8, -8, -12, -10, 0, 0, 2);
        b.rod(GOLD, 2.8, -10, 0, -17, 2);
        b.part(blob(6, -48, 8, -70, 18, -84, 32, -84, 36, -72, 30, -56, 26, -44, 14, -40), feathers);
        for (int i = 0; i < 4; i++) b.part(poly(8 + i * 5, -46 - i, 14 + i * 5, -47 - i, 12 + i * 5, -37 - i), feathers);
        b.part(blob(14, -82, 12, -92, 18, -90, 20, -99, 25, -91, 31, -97, 32, -88, 36, -86, 30, -80), comb);
        b.part(blob(33, -80, 44, -78, 50, -71, 44, -72, 34, -70), GOLD);
        b.part(blob(31, -69, 36, -68, 37, -58, 32, -56), comb);
        b.glow(28, -77, 6, new Color(0x6CFF7A));
        b.dot(28, -77, 1.8, INK);
        b.at(-8, -52, 0.86, 0.95, () -> gear.batWing(new Color(0x5E8A4A)));
    }

    private void wyrm() {
        Color c = new Color(0x4E8A44), belly = new Color(0xC8C07A), earth = new Color(0x7A5A3A);
        b.part(blob(-58, 2, -46, -14, -20, -20, 14, -20, 44, -14, 58, 2, 0, 8), dark(earth, 0.3));
        double[][] n = {{-8, -16, 21}, {-22, -46, 21}, {-14, -86, 18}, {10, -112, 15}};
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 2; j++) {
                double t = j * 0.5, x = n[i][0] + (n[i + 1][0] - n[i][0]) * t, y = n[i][1] + (n[i + 1][1] - n[i][1]) * t;
                b.part(poly(x - n[i][2] + 4, y - 4, x - n[i][2] - 13, y - 14, x - n[i][2] + 7, y - 17), BONE);
            }
        }
        for (int i = 0; i < 3; i++) b.part(limb(n[i][0], n[i][1], n[i][2], n[i + 1][0], n[i + 1][1], n[i + 1][2]), c);
        for (int i = 0; i < 8; i++) {
            double t = i / 8.0 * 3, f = t - Math.floor(t);
            int k = (int) t;
            double x = n[k][0] + (n[k + 1][0] - n[k][0]) * f, y = n[k][1] + (n[k + 1][1] - n[k][1]) * f, r = n[k][2] + (n[k + 1][2] - n[k][2]) * f;
            b.part(blob(x + r * 0.25, y - 7, x + r * 0.95, y - 5, x + r * 0.95, y + 5, x + r * 0.2, y + 7), belly);
        }
        b.part(blob(-4, -126, -20, -136, -30, -152, -10, -142, 8, -128), BONE);
        b.part(blob(-8, -106, 0, -100, 28, -96, 50, -92, 44, -84, 14, -86, -4, -92), dark(c, 0.15));
        b.part(blob(-10, -104, -4, -128, 16, -136, 38, -126, 62, -116, 64, -106, 44, -102, 16, -100), c);
        for (int i = 0; i < 6; i++) {
            b.tooth(24 + i * 6, -102.6 - i * 0.6, 28.6 + i * 6, -102.8 - i * 0.6, 26 + i * 6, -94);
            if (i < 4) b.tooth(24 + i * 6, -92.6, 28 + i * 6, -92.4, 26.6 + i * 6, -99);
        }
        b.dot(20, -120, 3.4, YELLOW);
        b.dot(21, -120, 1.5, INK);
        b.line(dark(c, 0.6), 2.4, 11, -127, 27, -122);
        b.dot(58, -113, 1.6, INK);
        b.part(blob(-50, 2, -40, -10, -24, -7, -10, -12, 6, -7, 22, -12, 38, -6, 52, 2, 0, 9), earth);
        for (double[] p : new double[][] {{-44, -12, 5}, {34, -14, 6}, {48, -5, 4}, {-28, -1, 5}, {18, 1, 4}}) b.part(blob(p[0] - p[2], p[1], p[0], p[1] - p[2], p[0] + p[2], p[1], p[0], p[1] + p[2] * 0.7), light(earth, 0.15));
    }

    // --- żywioły i dziwadła ---

    private void fireElemental() {
        b.glow(0, -56, 74, FIRE);
        b.part(blob(0, 0, -26, -10, -40, -34, -34, -58, -44, -78, -28, -76, -26, -100, -12, -88, 0, -122, 12, -90, 26, -104, 28, -78, 44, -84, 36, -58, 42, -32, 28, -10), new Color(0xE04A22));
        b.part(blob(0, -4, -20, -14, -28, -36, -20, -56, -22, -72, -10, -68, 0, -92, 10, -68, 22, -76, 20, -54, 29, -34, 20, -12), new Color(0xF88A2A));
        b.part(blob(0, -8, -13, -18, -16, -34, -8, -46, 0, -62, 9, -46, 17, -34, 13, -18), YELLOW);
        b.part(blob(-14, -48, -4, -44, -5, -38, -13, -40), INK);
        b.part(blob(20, -48, 9, -44, 10, -38, 18, -40), INK);
        b.part(blob(-9, -28, 2, -24, 14, -28, 9, -18, 2, -21, -4, -18), INK);
        for (double[] p : new double[][] {{-46, -20}, {48, -56}, {-40, -98}, {34, -114}}) b.at(p[0], p[1], 1, 1, () -> gear.flame(0.34));
    }

    /** Niewidzialne tornado: tylko lekki, przezroczysty obrys wiru. */
    private void airElemental() {
        Color c = new Color(0xD4ECFA);
        for (int i = 0; i < 9; i++) {
            double y = 4 - i * 13, r = 6 + i * 4.8, x = Math.sin(i * 0.9) * 7;
            outline(blob(x - r, y - 6, x, y - 14, x + r, y - 7, x + r * 0.86, y + 2, x, y + 6, x - r * 0.86, y + 2), c, 20, 105, 1.1);
            b.line(new Color(255, 255, 255, 85), 1.4, x - r * 0.8, y - 3, x - r * 0.3, y + 1, x + r * 0.4, y, x + r * 0.85, y - 5);
        }
    }

    /** Wysoki słup ciemnej ziemi z ramionami. */
    private void earthElemental() {
        Color c = new Color(0x5E432B);
        b.part(limb(-13, -34, 14, -16, -9, 13), dark(c, 0.2));
        b.part(limb(14, -34, 14, 18, -9, 13), c);
        b.part(limb(-24, -96, 11, -42, -66, 10), dark(c, 0.12));
        b.part(limb(-42, -66, 10, -42, -36, 13), dark(c, 0.12));
        b.part(blob(-30, -56, -31, -92, -23, -122, -9, -137, 7, -139, 23, -126, 32, -98, 31, -60, 23, -30, 0, -23, -22, -31), c);
        b.part(limb(26, -96, 11, 44, -74, 10), c);
        b.part(limb(44, -74, 10, 50, -104, 13), c);
        Color crack = dark(c, 0.5), clod = light(c, 0.16);
        double[][] cracks = {{-20, -92, -12, -84, -15, -74, -8, -66}, {16, -88, 10, -78, 15, -68}, {-12, -48, -3, -42, 6, -46}, {18, -54, 12, -46, 15, -38}, {-17, -26, -12, -17}, {20, -24, 16, -15}, {-46, -58, -40, -50}, {49, -96, 53, -106}};
        for (double[] p : cracks) b.line(crack, 1.7, p);
        for (double[] p : new double[][] {{-19, -62}, {3, -80}, {21, -74}, {-2, -56}, {-17, -108}, {-44, -38}, {46, -82}, {-19, -10}, {15, -8}}) b.line(clod, 2.2, p[0] - 4, p[1] + 1, p[0], p[1] - 2, p[0] + 4, p[1]);
        for (double x : new double[] {0, 16}) {
            b.part(oval(x, -114, 5, 4), INK);
            b.glow(x, -114, 8, RED);
        }
        b.line(dark(c, 0.7), 2.6, 0, -99, 8, -101, 17, -98);
    }

    private void chaosSpawn() {
        Color c = new Color(0xA04A5E), white = new Color(0xF2EEDC);
        double[][] stalks = {{-44, -92}, {-26, -116}, {2, -124}, {30, -116}, {50, -94}, {-52, -64}, {56, -64}};
        for (double[] p : stalks) {
            double mx = p[0] * 0.75, my = (p[1] - 56) / 2 - 8;
            b.part(limb(p[0] * 0.4, -62, 5.4, mx, my, 4), dark(c, 0.12));
            b.part(limb(mx, my, 4, p[0], p[1], 3.2), dark(c, 0.12));
            b.part(oval(p[0], p[1], 8.4, 8), white);
            b.part(oval(p[0] + 2.4, p[1], 4, 4.2), new Color(0x4FA04A));
            b.dot(p[0] + 3, p[1], 1.9, INK);
        }
        for (int i = 0; i < 4; i++) b.part(blob(-20 + i * 12, -20, -12 + i * 12, -20, -15 + i * 13, -4, -20 + i * 14, 4, -20 + i * 12, -6), dark(c, 0.2));
        b.part(oval(2, -50, 38, 36), c);
        b.part(oval(8, -60, 18, 16), white);
        b.part(oval(13, -60, 9.4, 10), new Color(0xE0A020));
        b.part(oval(14.4, -60, 4, 6.4), INK);
        b.dot(10.4, -64.6, 2, Color.WHITE);
        b.part(blob(-14, -82, 8, -88, 30, -78, 25, -71, 8, -77, -8, -72), dark(c, 0.15));
        b.part(blob(-20, -38, 4, -32, 32, -38, 24, -22, 6, -18, -12, -22), INK);
        for (int i = 0; i < 7; i++) {
            b.tooth(-15 + i * 6.4, -36.6 + Math.sin(i / 6.0 * Math.PI) * 3.6, -9.6 + i * 6.4, -36.4 + Math.sin(i / 6.0 * Math.PI) * 3.6, -12 + i * 6.4, -28);
            if (i < 5) b.tooth(-9 + i * 6.4, -21.4, -4 + i * 6.4, -21, -6.4 + i * 6.4, -27);
        }
        for (double[] p : new double[][] {{-24, -56, 3}, {-28, -42, 2}, {-18, -70, 2.4}, {-24, -28, 2.4}}) b.part(oval(p[0], p[1], p[2], p[2]), dark(c, 0.2));
    }

    private void doomBat() {
        Color c = new Color(0x4A2E3A), wing = new Color(0x7A2E38);
        for (int s : new int[] {-1, 1}) b.at(s * 10, -54, -s * 1.25, 1.15, () -> gear.batWing(s < 0 ? wing : dark(wing, 0.12)));
        for (int s : new int[] {-1, 1}) {
            b.part(limb(s * 6, -24, 3.4, s * 8, -10, 2.4), c);
            for (int i = -1; i < 2; i++) b.tooth(s * 8 + i * 3 - 1.4, -9, s * 8 + i * 3 + 1.4, -9, s * 8 + i * 4, -2);
        }
        b.part(blob(-16, -48, -10, -68, 10, -68, 17, -48, 10, -26, 0, -19, -10, -26), c);
        b.part(blob(-9, -50, 0, -60, 10, -50, 6, -32, 0, -27, -6, -32), light(c, 0.2));
        b.part(poly(-13, -74, -20, -102, -2, -85), c);
        b.part(poly(14, -74, 22, -102, 3, -85), c);
        b.part(blob(-14, -70, -10, -84, 1, -88, 12, -84, 16, -70, 8, -59, 1, -57, -6, -59), c);
        for (double x : new double[] {-5, 7.4}) {
            b.glow(x, -75, 8, new Color(0xFF7A2A));
            b.dot(x, -75, 2.2, YELLOW);
        }
        b.part(blob(-2, -70, 4, -70, 5, -65, 1, -63, -3, -65), light(c, 0.3));
        b.line(INK, 1.4, -6, -62.4, 1, -61, 8, -62.4);
        b.tooth(-4.6, -62, -1.4, -61.4, -2.8, -55);
        b.tooth(3.6, -61.4, 6.8, -62, 5.4, -55);
    }

    private void spider() {
        Color body = new Color(0x5B4438), leg = new Color(0x4A372F), mark = new Color(0xC8462F);
        for (double[] q : new double[][] {{8, -34, 28, -66, 52, -8}, {4, -34, 14, -70, 24, -12}, {-2, -34, -14, -72, -22, -10}, {-6, -34, -34, -68, -54, -8}}) spiderLeg(q, dark(leg, 0.35));
        b.part(blob(-8, -44, -18, -62, -38, -66, -56, -52, -58, -34, -42, -20, -20, -22, -8, -32), body);
        b.part(poly(-34, -60, -28, -50, -34, -42, -40, -50), mark);
        b.part(poly(-34, -42, -30, -35, -34, -28, -38, -35), mark);
        for (int i = 0; i < 7; i++) b.line(light(body, 0.25), 1, -54 + i * 6, -46 + (i % 2) * 14, -56 + i * 6, -50 + (i % 2) * 14);
        b.part(blob(-10, -36, -2, -47, 14, -48, 26, -38, 24, -24, 8, -19, -6, -24), body);
        for (double[] q : new double[][] {{14, -28, 42, -56, 64, 0}, {8, -26, 24, -54, 38, 2}, {0, -26, -12, -54, -14, 3}, {-6, -28, -34, -52, -44, 1}}) spiderLeg(q, leg);
        b.part(blob(18, -24, 26, -22, 27, -10, 22, -14, 17, -18), new Color(0x2C1E1A));
        b.part(blob(24, -25, 31, -23, 33, -12, 28, -15, 23, -20), new Color(0x2C1E1A));
        for (double[] e : new double[][] {{14, -40, 2.6}, {21, -38, 2.8}, {12, -34, 1.6}, {18, -32, 1.7}, {25, -32, 1.7}}) {
            b.dot(e[0], e[1], e[2], new Color(0xF0483A));
            b.dot(e[0] - 0.7, e[1] - 0.8, e[2] * 0.35, Color.WHITE);
        }
    }

    private void spiderLeg(double[] q, Color c) {
        b.part(limb(q[0], q[1], 4.6, q[2], q[3], 3.4), c);
        b.part(limb(q[2], q[3], 3.5, q[4], q[5], 1.4), c);
    }

    private void island() {
        Color rock = new Color(0x7A6A58), grass = new Color(0x6FA04A);
        beasts.waves(-88, 66);
        b.g.setColor(new Color(20, 40, 70, 80));
        b.g.fill(oval(0, -6, 60, 6));
        b.part(blob(-76, -58, -52, -46, -36, -30, -18, -34, -4, -14, 12, -30, 30, -28, 50, -44, 78, -58, 0, -66), rock);
        for (double[] p : new double[][] {{-44, -50, -34, -36}, {-14, -52, -8, -28}, {18, -52, 16, -34}, {44, -54, 38, -40}}) b.line(dark(rock, 0.4), 1.6, p[0], p[1], p[2], p[3]);
        b.part(blob(-80, -60, -50, -70, 0, -75, 52, -70, 80, -60, 50, -52, 0, -49, -52, -52), grass);
        b.part(blob(-14, -66, -4, -92, 8, -104, 18, -90, 32, -66, 8, -62), new Color(0x8E8C88));
        b.part(blob(1, -94, 8, -104, 15, -94, 11, -89, 7, -92, 4, -88), Color.WHITE);
        for (double[] p : new double[][] {{-54, -61}, {-40, -66}, {-28, -60}, {42, -64}, {56, -60}}) {
            b.part(box(p[0] - 1.6, p[1] - 4, 3.2, 7), WOOD);
            b.part(poly(p[0] - 9, p[1] - 3, p[0], p[1] - 24, p[0] + 9, p[1] - 3), new Color(0x3E7A3E));
        }
        b.part(limb(-10, -58, 2, -10, -46, 2.4), new Color(0x7FC4F4));
        b.rod(new Color(0xBFE4FF), 2.2, -10, -50, -10, -18);
    }
}
