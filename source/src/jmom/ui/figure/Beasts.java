package jmom.ui.figure;

import static jmom.ui.figure.Brush.*;

import java.awt.Color;
import java.awt.geom.Path2D;

/** Wierzchowce i wielkie stwory zwykłych ras. Patrzą w prawo. */
final class Beasts {
    enum Wings { NONE, FEATHERS, MEMBRANE }

    private final Brush b;
    private final Gear gear;
    /** Dzikie zwierzę: bez siodła i okrycia w kolorze gracza. */
    boolean wild;

    Beasts(Brush b) {
        this.b = b;
        this.gear = new Gear(b);
    }

    void leg(double hx, double hy, double kx, double ky, double fx, double fy, Color c, Color hoof) {
        b.part(limb(hx, hy, 7.5, kx, ky, 3.7), c);
        b.part(limb(kx, ky, 3.7, fx, fy, 2.7), c);
        if (hoof != null) b.part(poly(fx - 3.5, fy - 1, fx + 4, fy - 1, fx + 6, fy + 4, fx - 4, fy + 4), hoof);
        else b.part(blob(fx - 4, fy - 2, fx + 3, fy - 3, fx + 8, fy + 2, fx + 6, fy + 4, fx - 4, fy + 4), c);
    }

    /** Koń; cover to kropierz (null: sam czaprak), mane w kolorze ognia daje płonącą grzywę. */
    void horse(Color c, Color mane, Color cover, Wings wings, boolean head) {
        boolean burning = mane.getRed() > 200 && mane.getBlue() < 90;
        if (wings == Wings.FEATHERS) b.at(4, -54, -0.7, 0.95, () -> gear.birdWing(dark(c, 0.15)));
        if (burning) b.part(blob(-34, -50, -46, -58, -58, -48, -52, -44, -62, -34, -52, -32, -56, -18, -44, -24, -38, -38), mane);
        else b.part(blob(-34, -50, -44, -47, -50, -30, -48, -14, -42, -24, -38, -38), mane);
        leg(-22, -36, -15, -20, -20, -4, dark(c, 0.35), INK);
        leg(24, -36, 34, -22, 29, -6, dark(c, 0.35), INK);
        b.part(blob(-38, -46, -32, -60, -12, -58, 8, -57, 26, -62, 36, -50, 32, -34, 14, -28, -8, -29, -28, -30), c);
        if (head) {
            b.part(blob(18, -58, 30, -74, 38, -88, 47, -90, 50, -82, 44, -68, 38, -48, 26, -42), c);
            b.part(blob(36, -88, 48, -93, 58, -84, 67, -73, 64, -66, 56, -68, 46, -74, 38, -78), c);
            b.part(poly(41, -91, 43, -101, 47, -91), c);
            b.dot(51, -84, 1.8, burning ? new Color(0xFFD34D) : INK);
            b.dot(63, -72, 1.1, INK);
            if (burning) b.part(blob(44, -94, 36, -104, 34, -94, 24, -96, 26, -84, 14, -82, 20, -72, 10, -62, 24, -62, 33, -74, 41, -86), mane);
            else b.part(blob(42, -94, 34, -88, 24, -74, 16, -60, 24, -62, 33, -74, 41, -86), mane);
            if (!wild) {
                b.line(GOLD, 1.5, 50, -90, 55, -72);
                b.line(LEATHER, 1.5, 57, -73, 30, -62, 12, -66);
            }
        }
        leg(-29, -38, -34, -20, -31, -3, c, INK);
        leg(22, -36, 24, -18, 20, -3, c, INK);
        if (cover != null) {
            b.part(blob(-37, -50, -30, -60, -8, -58, 4, -57, 8, -38, -2, -25, -16, -28, -30, -24, -39, -34), cover);
            b.line(GOLD, 1.6, -37, -35, -29, -27, -16, -31, -3, -28, 5, -38);
            b.part(blob(16, -58, 28, -62, 36, -50, 35, -32, 24, -27, 15, -36), cover);
        } else if (head && !wild) {
            b.part(blob(-14, -59, 12, -59, 13, -42, 0, -38, -14, -42), b.banner);
            b.line(GOLD, 1.5, -13, -43, 0, -39.5, 12, -43);
        }
        if (wings == Wings.FEATHERS) b.at(-8, -54, 0.95, 1, () -> gear.birdWing(c));
    }

    void saddle() {
        b.part(blob(-14, -60, 0, -57, 14, -62, 12, -54, -12, -54), LEATHER);
    }

    void wolf(Color c) {
        Color belly = light(c, 0.3);
        b.part(blob(-34, -40, -48, -44, -62, -34, -56, -26, -44, -30, -34, -30), c);
        leg(-20, -32, -12, -18, -18, -2, dark(c, 0.35), null);
        leg(22, -32, 34, -20, 32, -2, dark(c, 0.35), null);
        b.part(blob(-38, -38, -30, -50, -10, -46, 10, -50, 28, -54, 36, -42, 28, -26, 10, -24, -10, -30, -28, -24), c);
        b.part(blob(12, -30, 28, -30, 34, -38, 28, -24, 16, -22), belly);
        b.part(blob(14, -54, 20, -66, 32, -72, 44, -66, 44, -52, 36, -40, 26, -42, 16, -42), dark(c, 0.15));
        b.part(poly(34, -68, 32, -84, 42, -72), c);
        b.part(blob(32, -62, 38, -72, 50, -70, 56, -62, 50, -52, 38, -52), c);
        b.part(poly(42, -69, 45, -83, 50, -68), c);
        b.part(limb(52, -60, 5, 66, -56, 3), belly);
        b.part(oval(68, -58, 2.5, 2.1), INK);
        b.line(INK, 1.2, 67, -53.4, 54, -53);
        b.part(poly(60, -54, 62.4, -54, 61, -49), BONE);
        b.dot(50, -64, 1.8, new Color(0xFFD34D));
        leg(-28, -34, -34, -18, -30, -2, c, null);
        leg(20, -34, 22, -18, 20, -2, c, null);
        if (!wild) b.part(blob(-14, -49, 12, -50, 13, -34, 0, -30, -14, -34), b.banner);
    }

    void lionBody(Color c) {
        leg(-20, -34, -12, -18, -18, -2, dark(c, 0.35), null);
        leg(22, -34, 34, -20, 32, -2, dark(c, 0.35), null);
        b.part(blob(-38, -42, -30, -54, -8, -50, 12, -54, 30, -58, 38, -44, 30, -28, 10, -28, -10, -32, -28, -28), c);
        leg(-28, -38, -34, -19, -29, -2, c, null);
        leg(22, -38, 25, -19, 22, -2, c, null);
    }

    void manticore() {
        Color c = new Color(0xC58A4A), mane = new Color(0x7A2F22), skin = new Color(0xD9A070), sting = new Color(0x6A2A3A);
        b.at(6, -52, -0.72, 0.85, () -> gear.batWing(new Color(0x6A2A30)));
        double[][] tail = {{-34, -44, 6}, {-56, -40, 5.8}, {-76, -48, 5.4}, {-88, -66, 5}, {-86, -86, 4.6}, {-74, -98, 4.2}};
        for (int i = 0; i + 1 < tail.length; i++) b.part(limb(tail[i][0], tail[i][1], tail[i][2], tail[i + 1][0], tail[i + 1][1], tail[i + 1][2]), sting);
        b.part(blob(-78, -104, -66, -106, -48, -92, -62, -94, -74, -92), new Color(0x9FD08A));
        lionBody(c);
        b.part(blob(14, -58, 16, -76, 30, -88, 48, -84, 58, -70, 54, -52, 42, -40, 26, -42), mane);
        b.part(oval(43, -66, 11, 12.5), skin);
        b.dot(43, -68, 1.7, new Color(0xFFD34D));
        b.dot(50, -68, 1.6, new Color(0xFFD34D));
        b.line(INK, 1.7, 39, -73, 45, -71);
        b.line(INK, 1.7, 48, -71, 53, -73);
        b.line(dark(skin, 0.4), 1.2, 47, -67, 49, -62, 46, -61);
        b.part(blob(38, -57, 46, -58, 53, -58, 50, -46, 44, -44), mane);
        b.line(BONE, 2, 43, -56.5, 50, -56.5);
        b.at(-2, -50, 0.8, 0.95, () -> gear.batWing(new Color(0x8A3A3A)));
    }

    void griffin() {
        Color c = new Color(0xC9974F), feathers = new Color(0xE9E2D2), beak = new Color(0xE8A72E);
        b.at(6, -52, -0.72, 0.95, () -> gear.birdWing(new Color(0x9A7A50)));
        b.rod(c, 3.4, -36, -44, -50, -38, -58, -50, -54, -62);
        b.part(oval(-54, -64, 5, 6), dark(c, 0.4));
        lionBody(c);
        b.part(blob(16, -48, 20, -70, 34, -88, 48, -86, 52, -74, 46, -58, 40, -42, 26, -36), feathers);
        for (int i = 0; i < 4; i++) b.line(dark(feathers, 0.3), 1.2, 24 + i * 5, -50 - i * 2, 27 + i * 5, -44 - i * 2, 31 + i * 5, -50 - i * 2);
        b.part(blob(47, -84, 58, -83, 66, -74, 64, -66, 59, -73, 48, -72), beak);
        b.dot(47, -79, 2, new Color(0xB0301E));
        b.line(INK, 1.7, 42, -84, 50, -82);
        b.part(poly(34, -87, 28, -98, 40, -88), feathers);
        b.at(-10, -50, 0.95, 1, () -> gear.birdWing(new Color(0xB08A58)));
    }

    /** Smok wierzchowy: drake na czterech łapach albo wywerna na dwóch, z kolcem jadowym na ogonie. */
    void dragon(Color c, boolean wyvern) {
        Color belly = light(c, 0.4);
        b.at(8, -58, -0.85, 1.1, () -> gear.batWing(dark(c, 0.35)));
        double[][] tail = {{-26, -44, 12}, {-46, -34, 8}, {-64, -32, 5.4}, {-80, -42, 3.6}, {-86, -56, 2.4}};
        for (int i = 0; i + 1 < tail.length; i++) b.part(limb(tail[i][0], tail[i][1], tail[i][2], tail[i + 1][0], tail[i + 1][1], tail[i + 1][2]), c);
        b.part(poly(-90, -54, -90, -72, -81, -57), wyvern ? new Color(0x9FD08A) : BONE);
        leg(-14, -38, -6, -20, -14, -4, dark(c, 0.35), null);
        if (!wyvern) leg(22, -40, 32, -26, 30, -8, dark(c, 0.35), null);
        b.part(blob(-36, -46, -24, -62, 0, -62, 22, -66, 32, -52, 24, -34, 2, -28, -22, -28), c);
        b.part(blob(-14, -32, 6, -34, 26, -44, 32, -52, 28, -36, 8, -27, -12, -27), belly);
        b.part(limb(22, -56, 11, 38, -80, 7), c);
        for (int i = 0; i < 4; i++) b.part(poly(12 + i * 6, -66 - i * 8, 8 + i * 6, -76 - i * 8, 18 + i * 6, -72 - i * 8), BONE);
        b.part(blob(36, -90, 26, -98, 18, -110, 34, -102, 44, -90), BONE);
        b.part(blob(32, -84, 40, -93, 52, -90, 66, -84, 70, -77, 62, -74, 44, -72, 34, -74), c);
        b.part(blob(44, -73, 56, -74, 64, -71, 52, -66, 42, -68), belly);
        b.dot(48, -86, 2, new Color(0xFFD34D));
        b.dot(65, -80, 1, INK);
        for (int i = 0; i < 3; i++) b.tooth(53 + i * 4, -75, 56 + i * 4, -75, 54.6 + i * 4, -70.6);
        leg(-24, -42, -28, -22, -22, -4, c, null);
        if (!wyvern) leg(18, -42, 20, -26, 16, -8, c, null);
        b.at(-14, -58, 1, 1.1, () -> gear.batWing(c));
        if (!wild) b.part(blob(-10, -62, 14, -63, 14, -46, 2, -42, -10, -46), b.banner);
    }

    void mammoth() {
        Color c = new Color(0x7A5236), skin = new Color(0x8A6A52);
        for (double x : new double[] {-34, 30}) b.part(limb(x, -36, 13, x + 1, -6, 10), dark(c, 0.4));
        b.part(blob(-60, -52, -52, -86, -24, -98, 8, -96, 34, -104, 50, -86, 50, -52, 36, -32, 0, -26, -36, -26, -56, -34), c);
        for (int i = 0; i < 9; i++) b.part(poly(-54 + i * 11, -38, -42 + i * 11, -38, -50 + i * 11, -20), dark(c, 0.15));
        for (double x : new double[] {-44, 20}) {
            b.part(limb(x, -38, 14, x, -6, 11), c);
            for (int i = 0; i < 3; i++) b.part(oval(x - 6 + i * 6.5, -1, 3, 2.6), BONE);
        }
        b.part(blob(30, -96, 40, -114, 58, -114, 70, -98, 72, -78, 62, -62, 44, -62, 32, -76), c);
        b.part(blob(66, -84, 78, -74, 80, -50, 78, -28, 90, -18, 92, -26, 97, -22, 90, -8, 74, -12, 68, -32, 66, -54, 58, -66), skin);
        for (int i = 0; i < 4; i++) b.line(dark(skin, 0.4), 1.2, 67 + i * 0.6, -36 - i * 10, 78, -38 - i * 10);
        b.part(blob(58, -68, 66, -70, 70, -50, 86, -38, 104, -46, 106, -60, 111, -44, 98, -28, 78, -30, 62, -44), BONE);
        b.part(blob(34, -96, 24, -90, 20, -72, 30, -58, 42, -66, 44, -86), dark(c, 0.12));
        b.dot(61, -90, 2.3, INK);
        b.part(blob(-26, -98, 14, -98, 16, -70, -4, -62, -28, -70), b.banner);
        b.line(GOLD, 2, -26, -72, -4, -64.5, 14, -72);
    }

    void beetle() {
        Color c = new Color(0x33364A);
        for (double[] p : new double[][] {{-34, -56, -8}, {0, 8, -6}, {26, 46, -6}}) insectLeg(p[0], p[1] + 6, dark(c, 0.3), 0.92);
        b.part(blob(34, -52, 50, -66, 66, -66, 78, -52, 78, -34, 64, -24, 44, -26, 34, -36), dark(c, 0.1));
        b.part(blob(66, -58, 84, -66, 92, -84, 88, -96, 100, -88, 102, -70, 94, -58, 104, -56, 92, -48, 74, -46), new Color(0x4A3A34));
        b.part(blob(64, -40, 82, -40, 96, -48, 108, -42, 98, -36, 104, -28, 90, -30, 70, -30), new Color(0x4A3A34));
        b.dot(68, -52, 2.6, new Color(0xFFB43A));
        b.part(blob(-64, -36, -56, -66, -26, -84, 10, -84, 36, -68, 44, -44, 34, -26, -10, -20, -50, -22), c);
        b.line(light(c, 0.35), 2, -56, -46, -22, -56, 14, -54, 41, -44);
        b.line(dark(c, 0.5), 2, 18, -82, 26, -62, 22, -26);
        b.g.setColor(new Color(170, 190, 255, 60));
        b.g.fill(blob(-46, -62, -24, -78, 4, -79, -8, -68, -34, -62));
        for (double[] p : new double[][] {{-40, -64}, {-8, -2}, {28, 40}}) insectLeg(p[0], p[1], dark(c, 0.05), 1);
        b.part(blob(-20, -85, 12, -86, 14, -70, -4, -64, -22, -70), b.banner);
    }

    private void insectLeg(double x, double foot, Color c, double k) {
        double knee = (x + foot) / 2 + (foot > x ? 14 : -14);
        b.part(limb(x, -30, 5 * k, knee, -40 * k, 3.6), c);
        b.part(limb(knee, -40 * k, 3.6, foot + (foot > x ? 10 : -6), -1, 1.6), c);
    }

    void turtle() {
        Color skin = new Color(0x6E9A58), shell = new Color(0x7A5A34);
        b.part(poly(-58, -26, -84, -14, -56, -14), skin);
        b.part(blob(36, -30, 52, -26, 62, -8, 56, 0, 42, -4, 30, -16), dark(skin, 0.3));
        b.part(blob(-30, -24, -20, -16, -22, 0, -36, 0, -42, -14), dark(skin, 0.3));
        b.part(limb(46, -34, 13, 68, -52, 10), skin);
        b.part(blob(58, -58, 68, -70, 84, -68, 94, -56, 98, -44, 90, -48, 80, -42, 64, -44), skin);
        b.part(blob(84, -62, 96, -56, 101, -42, 92, -48, 82, -50), new Color(0xD8B45A));
        b.dot(77, -60, 2.3, new Color(0xFFC93A));
        b.line(INK, 1.8, 71, -66, 81, -63);
        b.part(poly(64, -68, 56, -80, 72, -70), BONE);
        b.part(blob(-64, -24, -20, -14, 30, -14, 56, -26, 44, -20, 20, -8, -30, -8), light(skin, 0.3));
        b.part(blob(-66, -24, -58, -54, -28, -80, 10, -82, 42, -62, 56, -28, 10, -18, -30, -18), shell);
        for (double[] p : new double[][] {{-40, -44}, {-12, -50}, {18, -46}}) {
            b.part(poly(p[0] - 13, p[1] + 4, p[0] - 7, p[1] - 13, p[0] + 8, p[1] - 13, p[0] + 14, p[1] + 4, p[0] + 6, p[1] + 18, p[0] - 7, p[1] + 18), light(shell, 0.12));
            b.part(poly(p[0] - 5, p[1] - 1, p[0] + 1, p[1] - 13, p[0] + 6, p[1] - 1), BONE);
        }
        b.part(blob(26, -26, 40, -22, 46, -4, 38, 3, 24, 0, 18, -14), skin);
        b.part(blob(-48, -22, -36, -16, -40, 2, -56, 3, -60, -10), skin);
        b.part(blob(-18, -83, 10, -84, 12, -70, -4, -64, -20, -70), b.banner);
    }

    void golem() {
        Color s = new Color(0x9AA0A8), d = new Color(0x767C86), core = new Color(0xFFC24D);
        b.part(poly(-22, -40, -5, -40, -6, -18, -3, 0, -28, 0, -26, -20), d);
        b.part(poly(5, -40, 22, -40, 26, -20, 30, 0, 4, 0, 6, -18), s);
        b.part(poly(-28, -90, -8, -98, 14, -98, 31, -88, 26, -58, 20, -36, -19, -36, -25, -60), s);
        b.part(poly(-14, -84, 16, -85, 12, -58, -9, -57), light(s, 0.1));
        b.part(poly(-22, -46, 22, -46, 20, -35, -19, -35), IRON);
        b.glow(1, -71, 14, new Color(0xFFA030));
        b.part(poly(1, -79, 7, -71, 1, -63, -5, -71), core);
        b.part(poly(-11, -98, -9, -114, 2, -119, 14, -114, 16, -98, 3, -93), s);
        b.line(dark(s, 0.7), 3.2, -3, -107, 13, -107);
        b.dot(1.5, -106.5, 2, core);
        b.dot(9.5, -106.5, 2, core);
        b.part(poly(-30, -92, -44, -84, -47, -60, -34, -58, -26, -70), s);
        b.part(poly(-47, -60, -34, -59, -33, -38, -50, -38), d);
        b.part(poly(-52, -40, -32, -40, -30, -23, -38, -17, -53, -22), s);
        b.part(poly(33, -90, 46, -82, 49, -60, 36, -58, 28, -70), s);
        b.part(poly(36, -59, 49, -60, 52, -38, 35, -38), d);
        b.part(poly(34, -40, 54, -40, 55, -22, 40, -17, 32, -23), s);
        for (double[] p : new double[][] {{-22, -86}, {25, -84}, {-20, -52}, {20, -52}, {-20, -8}, {20, -8}, {-41, -30}, {44, -30}}) b.dot(p[0], p[1], 1.5, dark(s, 0.6));
        b.part(blob(-34, -95, -20, -96, -18, -88, -34, -85), b.banner);
        b.part(blob(23, -95, 37, -92, 37, -83, 22, -86), b.banner);
    }

    // --- machiny, wozy i okręty ---

    void wheel(double x, double y, double r) {
        b.part(oval(x, y, r, r), WOOD);
        b.part(oval(x, y, r * 0.74, r * 0.74), dark(WOOD, 0.55));
        for (int i = 0; i < 4; i++) {
            double a = Math.PI * i / 4 + 0.3, dx = Math.cos(a) * r * 0.8, dy = Math.sin(a) * r * 0.8;
            b.line(light(WOOD, 0.1), 2, x - dx, y - dy, x + dx, y + dy);
        }
        b.part(oval(x, y, r * 0.24, r * 0.24), IRON);
    }

    void wagon() {
        b.rod(WOOD, 3, 8, -22, 46, -26);
        b.part(poly(-74, -40, 10, -40, 5, -20, -69, -20), WOOD);
        b.line(dark(WOOD, 0.4), 1.4, -72, -30, 7, -30);
        Path2D cloth = blob(-76, -40, -80, -66, -66, -86, -34, -90, -6, -86, 4, -68, -2, -40, -40, -38);
        b.part(cloth, new Color(0xEDE3CC));
        var clip = b.g.getClip();
        b.g.clip(cloth);
        b.part(poly(-48, -96, -30, -96, -30, -30, -48, -30), b.banner);
        b.g.setClip(clip);
        for (double x : new double[] {-64, -18}) b.line(new Color(0xB8AC90), 1.5, x, -84, x - 2, -42);
        wheel(-52, -13, 14);
        wheel(-8, -13, 14);
    }

    void catapult() {
        wheel(-36, -14, 13);
        wheel(34, -14, 13);
        b.part(poly(-58, -32, 54, -32, 54, -20, -58, -20), WOOD);
        b.part(limb(-6, -30, 4, 12, -70, 4), dark(WOOD, 0.2));
        b.part(limb(34, -30, 4, 14, -70, 4), WOOD);
        b.part(limb(24, -34, 3.6, -44, -74, 3), light(WOOD, 0.1));
        b.part(blob(-60, -80, -48, -70, -36, -74, -42, -62, -56, -64, -64, -72), WOOD);
        b.part(oval(-52, -82, 11, 10.5), new Color(0x8E8C88));
        b.rod(new Color(0xD8C79A), 1.6, -34, -68, -44, -32);
        b.part(limb(4, -70, 5, 22, -70, 5), LEATHER);
        b.part(oval(24, -34, 7, 7), IRON);
        b.rod(WOOD, 2.4, 50, -32, 50, -88);
        b.part(blob(51, -88, 66, -84, 82, -88, 78, -78, 82, -68, 66, -72, 51, -68), b.banner);
        wheel(-46, -12, 13);
        wheel(44, -12, 13);
    }

    void steamCannon() {
        Color brass = new Color(0xC08A3E);
        wheel(30, -14, 13);
        for (double[] p : new double[][] {{-52, -92, 9}, {-62, -106, 12}, {-50, -120, 14}}) {
            b.g.setColor(new Color(235, 238, 245, 170));
            b.g.fill(blob(p[0] - p[2], p[1], p[0] - p[2] / 2, p[1] - p[2], p[0] + p[2] / 2, p[1] - p[2] * 0.9, p[0] + p[2], p[1], p[0], p[1] + p[2] * 0.7));
        }
        b.part(poly(-62, -34, 46, -34, 52, -20, -62, -20), WOOD);
        b.part(limb(-46, -60, 3.6, -46, -84, 4.6), IRON);
        b.part(limb(-46, -46, 15, -30, -46, 15), brass);
        for (int i = 0; i < 4; i++) b.dot(-54 + i * 10, -58, 1.4, dark(brass, 0.6));
        b.rod(brass, 4, -24, -56, -12, -62, -4, -52);
        b.part(limb(-8, -44, 15, 60, -78, 11), IRON);
        b.part(limb(6, -51, 15.4, 10, -53, 15.2), brass);
        b.part(limb(34, -65, 13.4, 38, -67, 13.2), brass);
        b.turn(63, -80, -26.5, 1, () -> {
            b.part(oval(4, 0, 6, 13.5), brass);
            b.part(oval(5, 0, 4, 9.5), INK);
            b.part(oval(7, 0, 5.4, 7), new Color(0x8E8C88));
        });
        b.part(blob(-4, -36, 22, -36, 20, -20, 8, -14, -4, -20), b.banner);
        wheel(-40, -14, 15);
        wheel(18, -14, 15);
    }

    private void sail(double x, double top, double bottom, double width) {
        b.part(blob(x - width * 0.42, top, x + width * 0.42, top, x + width * 0.62, (top + bottom) / 2, x + width * 0.46, bottom, x - width * 0.38, bottom, x - width * 0.18, (top + bottom) / 2),
                new Color(0xEFE6D0));
        double y = (top + bottom) / 2, r = Math.min(width * 0.2, (bottom - top) * 0.28);
        b.part(poly(x + width * 0.2, y - r, x + width * 0.2 + r, y, x + width * 0.2, y + r, x + width * 0.2 - r, y), b.banner);
        b.rod(WOOD, 2.2, x - width * 0.46, top, x + width * 0.46, top);
    }

    private void pennant(double x, double y) {
        b.part(blob(x, y, x - 10, y + 1, x - 22, y - 2, x - 16, y + 4, x - 22, y + 9, x - 10, y + 8, x, y + 8), b.banner);
    }

    void waves(double from, double to) {
        for (double x = from; x < to; x += 22) {
            b.g.setColor(new Color(0x4F8FC4));
            b.g.fill(blob(x, -3, x + 8, -9, x + 20, -5, x + 28, 0, x + 14, 4, x, 3));
            b.line(new Color(0xD6ECFA), 1.6, x + 2, -4, x + 9, -8, x + 17, -5);
        }
    }

    void trireme() {
        b.rod(WOOD, 3.4, -4, -30, -4, -104);
        b.part(blob(-2, -100, 20, -72, 46, -42, 18, -40, -2, -40), new Color(0xEFE6D0));
        b.part(blob(4, -58, 16, -58, 26, -46, 4, -46), b.banner);
        pennant(-4, -106);
        hull(new double[] {-70, -34, -80, -58, -70, -60, -58, -40, 0, -34, 56, -38, 72, -46, 66, -26, 92, -14, 60, -6, -40, -4, -62, -14});
        b.dot(62, -30, 3, Color.WHITE);
        b.dot(63, -30, 1.4, INK);
        for (int i = 0; i < 8; i++) b.rod(light(WOOD, 0.25), 1.7, -44 + i * 12, -20, -58 + i * 12, 2);
        waves(-84, 70);
    }

    private void hull(double[] p) {
        Path2D s = blob(p);
        b.part(s, WOOD);
        var clip = b.g.getClip();
        b.g.clip(s);
        b.line(dark(WOOD, 0.45), 1.4, -110, -26, 110, -26);
        b.line(dark(WOOD, 0.45), 1.4, -110, -16, 110, -16);
        b.line(GOLD, 2.6, -110, -33, 110, -33);
        b.g.setClip(clip);
    }

    void galley() {
        b.rod(WOOD, 3.6, -26, -36, -26, -120);
        b.rod(WOOD, 3.2, 26, -36, 26, -102);
        sail(-26, -112, -54, 52);
        sail(26, -95, -52, 40);
        pennant(-26, -124);
        hull(new double[] {-78, -44, -84, -66, -66, -66, -56, -44, 0, -38, 54, -42, 86, -60, 78, -34, 62, -8, -10, -2, -62, -6, -76, -24});
        for (int i = 0; i < 6; i++) b.rod(light(WOOD, 0.25), 1.7, -40 + i * 15, -18, -52 + i * 15, 2);
        waves(-88, 66);
    }

    void warship() {
        for (double[] p : new double[][] {{-44, -112}, {2, -132}, {44, -108}}) b.rod(WOOD, 3.4, p[0], -36, p[0], p[1]);
        sail(-44, -106, -58, 40);
        sail(2, -124, -96, 34);
        sail(2, -92, -52, 48);
        sail(44, -101, -60, 36);
        pennant(2, -136);
        pennant(-44, -114);
        b.rod(WOOD, 3, 74, -46, 104, -64);
        hull(new double[] {-88, -48, -92, -74, -62, -72, -56, -48, 0, -42, 56, -46, 60, -58, 92, -58, 84, -30, 66, -6, -10, 0, -70, -4, -86, -26});
        for (int i = 0; i < 6; i++) b.part(box(-52 + i * 20, -24, 8, 7), INK);
        b.part(limb(66, -58, 2.4, 80, -74, 2.2), WOOD);
        b.part(oval(64, -76, 6, 6), new Color(0x8E8C88));
        b.part(limb(80, -74, 2.2, 66, -72, 2.2), WOOD);
        waves(-96, 74);
    }

    void airShip() {
        b.at(20, -50, -0.8, 0.6, () -> gear.batWing(new Color(0x9A7A50)));
        b.rod(WOOD, 3.8, 0, -36, 0, -128);
        sail(0, -120, -54, 78);
        pennant(0, -132);
        hull(new double[] {-72, -44, -80, -66, -60, -66, -50, -46, 0, -40, 50, -44, 60, -54, 84, -52, 74, -28, 48, -8, -8, -2, -50, -8, -68, -26});
        b.part(blob(74, -52, 84, -68, 98, -66, 104, -56, 92, -54, 82, -42), new Color(0x4E9A6A));
        b.dot(92, -61, 1.7, new Color(0xFFD34D));
        b.at(-14, -30, 0.86, 0.62, () -> gear.batWing(new Color(0xC29A62)));
        for (double[] p : new double[][] {{-46, 6, 13}, {2, 10, 16}, {42, 6, 12}}) {
            b.g.setColor(new Color(240, 244, 250, 175));
            b.g.fill(blob(p[0] - p[2] * 1.5, p[1], p[0] - p[2] * 0.6, p[1] - p[2] * 0.7, p[0] + p[2] * 0.6, p[1] - p[2] * 0.6, p[0] + p[2] * 1.5, p[1], p[0], p[1] + p[2] * 0.35));
        }
    }
}
