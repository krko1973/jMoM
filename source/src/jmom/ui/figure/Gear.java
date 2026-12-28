package jmom.ui.figure;

import static jmom.ui.figure.Brush.*;

import java.awt.Color;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

/** Broń i tarcze. Punkt (0, 0) to miejsce chwytu, broń jest skierowana w górę. */
final class Gear {
    static final Color NATURE = new Color(0x58D66A), CHAOS = new Color(0xFF7A2A), DOOM = new Color(0xB05CFF), HOLY = new Color(0xFFE48A);

    private final Brush b;

    Gear(Brush b) {
        this.b = b;
    }

    void sword(double length, double width) {
        b.part(poly(-2.3 * width, -5, -2 * width, -length + 6, 0, -length, 2 * width, -length + 6, 2.3 * width, -5), STEEL);
        b.line(light(STEEL, 0.6), 0.9, 0, -8, 0, -length + 7);
        b.part(limb(-7.5 * width, -5, 1.8, 7.5 * width, -5, 1.8), GOLD);
        b.part(limb(0, -3, 1.7, 0, 6 * width, 1.7), LEATHER);
        b.part(oval(0, 8.5 * width, 2.6, 2.6), GOLD);
    }

    void dagger() {
        b.part(poly(-2, -4, -1.8, -17, 0, -22, 1.8, -17, 2, -4), new Color(0x9FD08A));
        b.part(limb(-4.5, -4, 1.4, 4.5, -4, 1.4), IRON);
        b.part(limb(0, -2, 1.5, 0, 5, 1.5), LEATHER);
    }

    void spear(double top, double bottom) {
        b.part(limb(0, bottom, 1.5, 0, -top + 16, 1.5), WOOD);
        b.part(poly(0, -top, 4.6, -top + 13, 1.8, -top + 19, -1.8, -top + 19, -4.6, -top + 13), STEEL);
    }

    void lance() {
        b.part(poly(-2.6, 26, 2.6, 26, 1, -74, -1, -74), b.banner);
        for (int i = 0; i < 5; i++) b.line(GOLD, 1.4, -2 + i * 0.2, -8 - i * 13, 2 - i * 0.2, -13 - i * 13);
        b.part(poly(-2, -72, 0, -84, 2, -72), STEEL);
        b.part(poly(-6, 2, 6, 2, 3, -8, -3, -8), STEEL);
    }

    void halberd() {
        b.part(limb(0, 34, 1.7, 0, -44, 1.7), WOOD);
        b.part(blob(1, -46, 9, -51, 15, -48, 16, -38, 13, -30, 8, -34, 1, -34), STEEL);
        b.part(poly(-1, -44, -10, -40, -1, -35), STEEL);
        b.part(poly(0, -66, 3.4, -52, 1.6, -43, -1.6, -43, -3.4, -52), STEEL);
    }

    void axe() {
        b.part(limb(0, 9, 1.5, 0, -20, 1.5), WOOD);
        b.part(blob(1, -20, 8, -25, 12, -17, 9, -9, 1, -12), STEEL);
    }

    void battleAxe() {
        b.part(limb(0, 14, 1.8, 0, -34, 1.8), WOOD);
        b.part(blob(1, -36, 12, -44, 19, -32, 17, -16, 11, -12, 1, -22), STEEL);
        b.part(blob(-1, -35, -9, -39, -12, -30, -9, -20, -1, -23), STEEL);
    }

    void scythe() {
        b.part(limb(0, 46, 1.7, 0, -58, 1.7), new Color(0x4A3A34));
        b.part(blob(-3, -60, 14, -64, 32, -56, 44, -38, 28, -50, 12, -54, -3, -52), STEEL);
    }

    void trident() {
        b.part(limb(0, 46, 1.6, 0, -48, 1.6), GOLD);
        b.rod(GOLD, 2.4, -8, -64, -8, -52, 0, -48, 8, -52, 8, -64);
        for (int i = -1; i < 2; i++) b.part(poly(i * 8 - 2.8, -62, i * 8, -72 - (i == 0 ? 6 : 0), i * 8 + 2.8, -62), GOLD);
        b.rod(GOLD, 2, 0, -48, 0, -64);
    }

    /** Przezroczysty miecz z błyskawicy. */
    void stormBlade() {
        Color c = new Color(0x9CE0FF);
        b.glow(0, -34, 26, c);
        Color before = b.ghost;
        b.ghost = c;
        b.part(poly(-4.4, -5, 4.4, -5, 4.6, -54, 0, -66, -4.6, -54), c);
        b.part(limb(-9, -4, 2, 9, -4, 2), c);
        b.part(limb(0, -2, 1.8, 0, 8, 1.8), c);
        b.ghost = before;
        b.line(Color.WHITE, 1.3, 0, -8, 2, -18, -2, -25, 2, -35, -2, -43, 1, -52, 0, -62);
    }

    void lute() {
        b.part(limb(0, -8, 2.2, 0, -36, 1.8), LEATHER);
        b.part(limb(-2, -36, 2, 5, -42, 1.8), LEATHER);
        b.part(blob(0, -12, 9, -4, 12, 8, 0, 17, -12, 8, -9, -4), new Color(0xC98A42));
        b.part(oval(0, 3, 3.6, 3.6), INK);
        for (int i = -1; i < 2; i++) b.line(BONE, 0.7, i * 1.3, 12, i * 0.9, -34);
    }

    /** Sztandar bohatera w kolorze gracza, drzewce od (0, 0) w górę. */
    void standard() {
        b.part(limb(0, 0, 1.5, 0, -84, 1.4), WOOD);
        b.part(oval(0, -87, 3, 3), GOLD);
        b.part(blob(-1, -83, -14, -80, -28, -84, -40, -80, -32, -70, -40, -60, -28, -62, -14, -58, -1, -61), b.banner);
        b.part(poly(-16, -76, -11, -70, -16, -64, -21, -70), GOLD);
    }

    void hammer() {
        b.part(limb(0, 16, 1.9, 0, -40, 1.9), WOOD);
        b.part(blob(-14, -52, 0, -50, 14, -53, 15, -37, 0, -39, -14, -36), IRON);
        b.part(box(-3.5, -52, 7, 16), GOLD);
    }

    void club() {
        b.part(blob(-2, 12, 2, 12, 6, -28, 8, -44, 0, -50, -8, -44, -6, -28), WOOD);
        b.part(poly(-7, -40, -13, -43, -7, -35), BONE);
        b.part(poly(7, -40, 13, -43, 7, -35), BONE);
        b.part(poly(5, -28, 11, -30, 5, -23), BONE);
    }

    void pick() {
        b.part(limb(0, 14, 1.8, 0, -36, 1.8), WOOD);
        b.part(blob(-20, -30, -8, -40, 0, -42, 8, -40, 20, -30, 8, -35, 0, -36, -8, -35), IRON);
    }

    void staff(Color power) {
        boolean holy = power == HOLY, nature = power == NATURE;
        b.part(limb(0, 46, 1.7, 0, -40, 1.9), holy ? GOLD : power == DOOM ? new Color(0x3A2C44) : WOOD);
        b.glow(0, -50, holy ? 17 : 15, power);
        if (holy) {
            b.rod(GOLD, 2.2, -8, -50, -5.6, -56, 0, -58, 5.6, -56, 8, -50, 5.6, -44, 0, -42, -5.6, -44, -8, -50);
            b.line(GOLD, 2.4, 0, -57, 0, -43);
            b.line(GOLD, 2.4, -7, -50, 7, -50);
        } else {
            Color claw = nature ? WOOD : power == DOOM ? new Color(0x4A3656) : GOLD;
            b.rod(claw, 2.2, 0, -40, -7, -46, -7, -54, -2, -59);
            b.rod(claw, 2.2, 0, -40, 7, -46, 7, -54);
            b.part(oval(0, -50, 4.6, 4.6), power);
            if (nature) {
                b.part(blob(4, -40, 10, -44, 14, -40, 9, -37), new Color(0x4E9A3E));
                b.part(blob(-4, -36, -10, -39, -13, -34, -8, -32), new Color(0x4E9A3E));
            }
        }
    }

    void flame(double k) {
        b.glow(0, -10, 20 * k, CHAOS);
        b.part(blob(0, 0, -7 * k, -7 * k, -5 * k, -16 * k, 0, -26 * k, 3 * k, -17 * k, 7 * k, -12 * k, 6 * k, -4 * k), new Color(0xF2612A));
        b.g.setColor(new Color(0xFFD75A));
        b.g.fill(blob(0, -1, -3.4 * k, -6 * k, 0, -15 * k, 3.4 * k, -6 * k));
    }

    /** Duża tarcza; kształt i godło zależą od rasy. */
    void shield(Race race) {
        switch (race) {
            case BARBARIAN, GNOLL, DWARF -> {
                b.part(oval(0, 0, 18, 18), race == Race.DWARF ? STEEL : WOOD);
                b.part(oval(0, 0, 14.4, 14.4), b.banner);
                for (int i = 0; i < 4; i++) b.turn(0, 0, 45 + i * 90, 1, () -> b.part(limb(0, -6, 1.4, 0, -12, 1.4), race == Race.DWARF ? GOLD : STEEL));
                b.part(oval(0, 0, 5.4, 5.4), race == Race.DWARF ? GOLD : STEEL);
            }
            case BEASTMAN, MINOTAUR, LIZARDMAN, KLACKON -> {
                Path2D s = blob(0, -23, 11, -15, 13, 0, 9, 15, 0, 23, -9, 15, -13, 0, -11, -15);
                b.part(s, race == Race.LIZARDMAN ? new Color(0x8A6A3A) : race == Race.KLACKON ? new Color(0x5A342C) : WOOD);
                b.part(AffineTransform.getScaleInstance(0.74, 0.8).createTransformedShape(s), b.banner);
                b.line(BONE, 2.2, 0, -16, 0, 16);
                b.line(BONE, 2.2, -8, -7, 0, -3, 8, -7);
                b.line(BONE, 2.2, -8, 3, 0, 7, 8, 3);
            }
            case ORC, TROLL, DRACONIAN, DARK_ELF -> {
                Path2D s = poly(-14, -20, -5, -16, 0, -22, 5, -16, 14, -20, 13, 4, 0, 23, -13, 4);
                b.part(s, IRON);
                b.part(AffineTransform.getScaleInstance(0.76, 0.76).createTransformedShape(s), b.banner);
                Color mark = race == Race.DARK_ELF ? DOOM : race == Race.DRACONIAN ? GOLD : BONE;
                b.part(blob(0, -9, 5, -3, 3, 4, 0, 10, -3, 4, -5, -3), mark);
            }
            default -> {
                Path2D s = new Path2D.Double();
                s.moveTo(-13, -17);
                s.quadTo(0, -22, 13, -17);
                s.curveTo(14, 3, 9, 14, 0, 21);
                s.curveTo(-9, 14, -14, 3, -13, -17);
                b.part(s, race == Race.HIGH_ELF ? new Color(0xCFE0C8) : STEEL);
                Shape in = AffineTransform.getScaleInstance(0.8, 0.8).createTransformedShape(s);
                b.part(in, b.banner);
                if (race == Race.HIGH_ELF) {
                    b.part(blob(0, -11, 5, -4, 0, 9, -5, -4), GOLD);
                } else if (race == Race.NOMAD) {
                    b.part(oval(0, -2, 6.4, 6.4), GOLD);
                    b.part(oval(2.6, -3, 4.8, 4.8), b.banner);
                } else if (race == Race.HALFLING) {
                    b.part(oval(-3, -5, 3.2, 3.2), GOLD);
                    b.part(oval(3, -5, 3.2, 3.2), GOLD);
                    b.part(oval(-3, 1, 3.2, 3.2), GOLD);
                    b.part(oval(3, 1, 3.2, 3.2), GOLD);
                } else {
                    Shape clip = b.g.getClip();
                    b.g.clip(in);
                    b.g.setColor(GOLD);
                    b.g.fill(box(-2.2, -30, 4.4, 60));
                    b.g.fill(box(-20, -7, 40, 4.4));
                    b.g.setClip(clip);
                }
            }
        }
    }

    /** Skrzydło błoniaste od (0, 0) w lewą górę. */
    void batWing(Color c) {
        Path2D s = new Path2D.Double();
        s.moveTo(0, 4);
        s.lineTo(-12, -36);
        s.lineTo(-24, -52);
        s.quadTo(-50, -54, -70, -34);
        s.quadTo(-56, -34, -52, -18);
        s.quadTo(-42, -26, -34, -6);
        s.quadTo(-24, -14, -14, 8);
        s.closePath();
        b.part(s, c);
        for (double[] p : new double[][] {{-70, -34}, {-52, -18}, {-34, -6}}) b.line(dark(c, 0.5), 1.4, -24, -51, p[0], p[1]);
        b.rod(dark(c, 0.15), 3, 0, 2, -12, -36, -24, -52);
        b.part(poly(-22, -51, -27, -62, -27, -50), BONE);
    }

    /** Skrzydło z piór od (0, 0) w lewą górę. */
    void birdWing(Color c) {
        for (int i = 0; i < 6; i++) {
            double a = -84 + i * 15, l = 66 - i * 6;
            b.turn(-8 - i, -14 + i * 3, a, 1, () -> b.part(blob(-4, 0, -5, -l * 0.7, 0, -l, 5, -l * 0.7, 4, 0), dark(c, 0.06)));
        }
        for (int i = 0; i < 5; i++) {
            double a = -78 + i * 18, l = 38 - i * 3;
            b.turn(-5, -12 + i * 2, a, 1, () -> b.part(blob(-4, 0, -5, -l * 0.7, 0, -l, 5, -l * 0.7, 4, 0), light(c, 0.15)));
        }
        b.part(blob(4, 4, -8, -4, -18, -20, -14, -28, -4, -22, 6, -8), c);
    }
}
