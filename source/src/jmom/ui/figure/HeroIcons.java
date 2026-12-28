package jmom.ui.figure;

import static jmom.ui.figure.Brush.GOLD;
import static jmom.ui.figure.Brush.LEATHER;
import static jmom.ui.figure.Brush.STEEL;
import static jmom.ui.figure.Brush.WOOD;
import static jmom.ui.figure.Brush.blob;
import static jmom.ui.figure.Brush.box;
import static jmom.ui.figure.Brush.oval;
import static jmom.ui.figure.Brush.poly;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Map;
import java.util.function.Consumer;

/** Małe ikony w oknie bohatera: wartości, miejsca na przedmioty i umiejętności. Każda mieści się w kole o promieniu 15. */
public final class HeroIcons {
    private static final Color RED = new Color(0xC23A34), BLUE = new Color(0x6FB4E8), FLAME = new Color(0xFF9A3A), VIOLET = new Color(0xB878FF);
    private static final Color LEAF = new Color(0x5F9A4A), PALE = new Color(0xF4F1EA), DARK = new Color(0x3A2A20);

    private static final Map<String, Consumer<Brush>> ALL = Map.ofEntries(
            // wartości
            Map.entry("sword", b -> sword(b, 45, 0.36)),
            Map.entry("bow", HeroIcons::bow),
            Map.entry("magic", b -> {
                b.glow(0, 0, 10, FLAME);
                b.part(oval(0, 0, 4.6, 4.6), new Color(0xFFC04A));
            }),
            Map.entry("shield", b -> b.part(blob(-7, -7, 0, -9, 7, -7, 7, 1, 0, 10, -7, 1), RED)),
            Map.entry("resist", b -> b.part(poly(0, -10, 8, 0, 3.4, 0, 3.4, 9, -3.4, 9, -3.4, 0, -8, 0), BLUE)),
            Map.entry("heart", b -> b.part(blob(0, -4, 4, -8, 9, -5, 8, 1, 0, 9, -8, 1, -9, -5, -4, -8), new Color(0xE04848))),
            Map.entry("boot", b -> b.part(poly(-5, -9, 2, -9, 2, 2, 9, 5, 9, 9, -5, 9), new Color(0x9A6A3C))),
            Map.entry("coin", b -> {
                b.part(oval(0, 0, 7.5, 7.5), new Color(0xE3B757));
                b.line(new Color(0x8A6420), 1.4, 0, -4, 0, 4);
            }),
            // dziesiątki i zasoby miasta: nazwa z 10 to jedna ikona za dziesięć sztuk
            Map.entry("coin10", b -> {
                for (double[] p : new double[][] {{-9, 6}, {0, 7}, {9, 6}, {-4.5, 1}, {4.5, 1}, {0, -5}}) b.part(oval(p[0], p[1], 6.4, 4), new Color(0xE3B757));
            }),
            Map.entry("food", b -> b.part(blob(-8, 3, -5, -5, 4, -7, 8, -2, 5, 5, -5, 7), new Color(0xC98A4A))),
            Map.entry("food10", b -> {
                Color straw = new Color(0xE8C04A);
                for (int i = -3; i <= 3; i++) {
                    b.rod(straw, 1.6, i * 1.1, 12, i * 0.7, 3, i * 3, -7);
                    b.part(oval(i * 3.2, -9 + Math.abs(i), 1.9, 3.8), straw);
                }
                b.part(box(-5, 2, 10, 4), new Color(0xA8502A));
            }),
            Map.entry("hammer", b -> b.turn(0, 0, 35, 1, () -> {
                b.rod(WOOD, 2.2, 0, -3, 0, 9);
                b.part(box(-6, -8, 12, 6), STEEL);
            })),
            Map.entry("hammer10", b -> b.part(poly(-14, -8, 11, -8, 11, -3, 4, 0, 4, 5, 8, 9, -8, 9, -4, 5, -4, 0, -10, -3), new Color(0x6A7486))),
            Map.entry("power", b -> cross(b, 7.5, 2.4)),
            Map.entry("power10", b -> {
                b.glow(0, 0, 16, VIOLET);
                b.turn(0, 0, 45, 1, () -> cross(b, 14, 4));
            }),
            Map.entry("scroll", b -> {
                b.part(box(-5, -7, 10, 14), new Color(0xEAD9B0));
                b.part(oval(0, -7, 6.5, 2.4), new Color(0xD8BE86));
                b.part(oval(0, 7, 6.5, 2.4), new Color(0xD8BE86));
            }),
            Map.entry("scroll10", b -> {
                b.part(poly(-10, -10, 9, -12, 11, 9, -8, 12), new Color(0x3F5FA8));
                b.part(poly(-8, 12, 11, 9, 11, 6, -8, 9), new Color(0xF4E8C8));
                b.part(poly(0, -6, 3, -1, 0, 4, -3, -1), GOLD);
            }),
            // miejsca na przedmioty
            Map.entry("armor", b -> {
                b.part(poly(-12, -9, -5, -12, 0, -8, 5, -12, 12, -9, 9, -1, 8, 12, -8, 12, -9, -1), STEEL);
                b.line(Brush.dark(STEEL, 0.5), 1.4, 0, -7, 0, 11);
            }),
            Map.entry("staff", b -> {
                b.rod(WOOD, 3, -6, 13, 4, -6);
                b.glow(6, -9, 9, BLUE);
                b.part(oval(6, -9, 4, 4), BLUE);
            }),
            Map.entry("jewel", b -> {
                b.part(oval(0, 3, 10, 10), GOLD);
                b.part(oval(0, 3, 6, 6), new Color(0x2B2F3A));
                b.part(poly(0, -13, 5, -8, 0, -3, -5, -8), new Color(0x4FB0E8));
            }),
            // umiejętności bohaterów
            Map.entry("Agility", b -> {
                b.part(poly(-4, -9, 3, -9, 3, 2, 11, 5, 11, 9, -4, 9), new Color(0x9A6A3C));
                for (int i = 0; i < 3; i++) b.line(PALE, 1.6, -13 + i, -5 + i * 5, -7, -5 + i * 5);
            }),
            Map.entry("Arcane Power", b -> star(b, new Color(0xFFC04A), FLAME)),
            Map.entry("Armsmaster", b -> {
                b.rod(WOOD, 2.6, 0, 13, 0, -11);
                b.part(oval(0, -1, 9, 9), PALE);
                b.part(oval(0, -1, 5.6, 5.6), RED);
                b.dot(0, -1, 2, PALE);
            }),
            Map.entry("Blademaster", b -> {
                sword(b, 40, 0.4);
                b.at(0, 0, -1, 1, () -> sword(b, 40, 0.4));
            }),
            Map.entry("Caster", b -> {
                b.glow(0, -5, 12, VIOLET);
                b.rod(WOOD, 2.4, 0, 1, 0, 14);
                b.part(oval(0, -5, 5, 5), new Color(0xC89AFF));
            }),
            Map.entry("Charmed", b -> {
                b.part(oval(0, 0, 11, 11), new Color(0x3F6FB8));
                b.part(poly(0, -8, 6, 0, 0, 8, -6, 0), new Color(0xBFE4FF));
            }),
            Map.entry("Constitution", b -> b.at(0, 0, 1.4, 1.4, () -> b.part(blob(0, -4, 4, -8, 9, -5, 8, 1, 0, 9, -8, 1, -9, -5, -4, -8), new Color(0xE04848)))),
            Map.entry("Leadership", b -> {
                b.rod(WOOD, 2.2, -8, 13, -8, -13);
                b.part(blob(-7, -12, 2, -13, 12, -10, 9, -5, 12, 1, 2, 0, -7, 1), RED);
            }),
            Map.entry("Legendary", b -> {
                b.part(poly(-10, -11, 9, -11, 9, 11, -10, 11), new Color(0xEAD9B0));
                for (int i = 0; i < 4; i++) b.line(new Color(0x7A5A34), 1.3, -6, -6 + i * 4, i == 3 ? 1 : 5, -6 + i * 4);
            }),
            Map.entry("Lucky", b -> {
                for (int i = 0; i < 4; i++) b.turn(0, 0, i * 90 + 45, 1, () -> b.part(blob(0, -1, 4, -5, 5, -10, 0, -9, -5, -10, -4, -5), LEAF));
                b.line(LEAF, 1.8, 0, 0, 3, 13);
            }),
            Map.entry("Might", b -> {
                b.part(blob(-9, 6, -10, -4, -5, -9, 3, -10, 9, -6, 10, 2, 7, 8, -2, 10), new Color(0xE2A878));
                for (int i = 0; i < 3; i++) b.line(new Color(0x7A4A2A), 1.4, -4 + i * 4.4, -9, -3.6 + i * 4.4, -1);
                b.line(new Color(0x7A4A2A), 1.6, -8, 1, 2, 2, 6, -1);
            }),
            Map.entry("Noble", b -> {
                b.part(poly(-11, 8, -12, -7, -5, 0, 0, -10, 5, 0, 12, -7, 11, 8), GOLD);
                b.dot(0, 4, 2.2, RED);
                b.dot(-6, 4, 1.6, BLUE);
                b.dot(6, 4, 1.6, BLUE);
            }),
            Map.entry("Prayermaster", b -> {
                b.glow(0, 0, 14, new Color(0xFFE27A));
                b.part(poly(-2.4, -12, 2.4, -12, 2.4, -5, 8, -5, 8, -0.4, 2.4, -0.4, 2.4, 12, -2.4, 12, -2.4, -0.4, -8, -0.4, -8, -5, -2.4, -5), GOLD);
            }),
            Map.entry("Sage", b -> {
                b.part(poly(-13, -7, 0, -4, 0, 10, -13, 7), new Color(0xEAD9B0));
                b.part(poly(13, -7, 0, -4, 0, 10, 13, 7), new Color(0xF4E8C8));
                for (int i = 0; i < 3; i++) b.line(new Color(0x7A5A34), 1, 3, 0 + i * 3, 10, -2 + i * 3);
            }),
            // pozostałe cechy
            Map.entry("Armor Piercing", b -> {
                b.part(blob(-9, -8, 0, -11, 9, -8, 8, 2, 0, 12, -8, 2), STEEL);
                sword(b, 45, 0.44);
            }),
            Map.entry("Fire Breath", b -> flame(b, 1)),
            Map.entry("First Strike", b -> {
                sword(b, 65, 0.42);
                for (int i = 0; i < 3; i++) b.line(PALE, 1.5, -13, -7 + i * 4, -7 + i, -7 + i * 4);
            }),
            Map.entry("Forester", b -> {
                b.part(box(-2, 6, 4, 7), WOOD);
                b.part(poly(0, -13, 10, 7, -10, 7), LEAF);
            }),
            Map.entry("Healer", b -> {
                b.part(oval(0, 0, 12, 12), PALE);
                b.part(poly(-3, -8, 3, -8, 3, -3, 8, -3, 8, 3, 3, 3, 3, 8, -3, 8, -3, 3, -8, 3, -8, -3, -3, -3), new Color(0xD03A3A));
            }),
            Map.entry("Illusion", b -> {
                b.part(blob(-13, 0, -5, -7, 5, -7, 13, 0, 5, 7, -5, 7), PALE);
                b.part(oval(0, 0, 5, 5), VIOLET);
                b.dot(0, 0, 2, DARK);
            }),
            Map.entry("Invisibility", b -> {
                b.at(0, 0, 1, 1, () -> b.part(blob(-9, 12, -8, -3, 0, -13, 8, -3, 9, 12), new Color(0x4C5A6C)));
                b.dot(-3, -2, 1.6, PALE);
                b.dot(3, -2, 1.6, PALE);
            }),
            Map.entry("Life Steal", b -> {
                b.part(blob(0, -13, 6, -2, 8, 6, 0, 12, -8, 6, -6, -2), new Color(0xA01C2C));
                b.dot(-3, 4, 1.8, new Color(0xE88A92));
            }),
            Map.entry("Magic Immunity", b -> ward(b, VIOLET)),
            Map.entry("Missile Immunity", b -> ward(b, new Color(0xE8D49A))),
            Map.entry("Mountaineer", b -> {
                b.part(poly(-13, 10, -3, -10, 7, 10), new Color(0x8E8C88));
                b.part(poly(0, 10, 7, -3, 14, 10), new Color(0x77756F));
                b.part(poly(-6, -4, -3, -10, 0, -4, -3, -2), Color.WHITE);
            }),
            Map.entry("Pathfinding", b -> {
                b.part(oval(0, 0, 12, 12), new Color(0xD8C49A));
                b.part(poly(0, -9, 3, 0, 0, 9, -3, 0), RED);
                b.part(poly(3, 0, 0, 9, -3, 0), PALE);
            }),
            Map.entry("Poison Touch", b -> {
                b.part(blob(-4, -5, 4, -5, 10, 5, 6, 12, -6, 12, -10, 5), new Color(0x6FBF4A));
                b.part(box(-4, -12, 8, 8), new Color(0xC8D8C8));
                b.part(box(-5, -14, 10, 4), WOOD);
            }),
            Map.entry("Purify", b -> {
                b.glow(0, 0, 14, new Color(0x9AE07A));
                b.part(blob(-8, 8, -9, -4, 2, -11, 10, -10, 9, 0, 2, 8), LEAF);
                b.line(PALE, 1.4, -9, 11, 5, -5);
            }),
            Map.entry("Scouting", b -> {
                b.part(poly(-13, 5, -10, -2, 6, -9, 9, -1), new Color(0x9A6A3C));
                b.part(poly(5, -11, 11, -13, 14, -2, 9, 1), GOLD);
            }),
            Map.entry("Thrown", b -> b.turn(-3, 9, 30, 0.42, () -> new Gear(b).battleAxe())),
            Map.entry("Wind Walking", b -> {
                for (int i = 0; i < 3; i++) {
                    b.line(new Color(0xBFE4FF), 2.6, -12, -7 + i * 7, 3 + i * 2, -7 + i * 7, 8 + i * 2, -10 + i * 7, 5 + i * 2, -12 + i * 7);
                }
            }));

    private HeroIcons() {}

    public static boolean has(String name) {
        return ALL.containsKey(name);
    }

    /** Ikona o podanej nazwie ze środkiem w (x, y). */
    public static void paint(Graphics2D g, String name, double x, double y, double size) {
        Graphics2D d = (Graphics2D) g.create();
        d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        Brush b = new Brush(d, GOLD);
        b.at(x, y, size, size, () -> ALL.get(name).accept(b));
        d.dispose();
    }

    /** Liczba jako rząd ikon: każda dziesiątka to jedna większa ikona, jak w oryginale. Zwraca x tuż za ostatnią ikoną. */
    public static double tens(Graphics2D g, String name, int count, double x, double y) {
        double left = x;
        for (int i = 0; i < count / 10; i++, left += 34) paint(g, name + "10", left + 15, y, 1);
        for (int i = 0; i < count % 10; i++, left += 20) paint(g, name, left + 8, y, 1);
        return left;
    }

    /** Wstęga tytułu: środek górnej krawędzi w (x, y), połowa szerokości i wysokość. */
    public static void ribbon(Graphics2D g, double x, double y, double half, double height) {
        Brush b = new Brush(g, RED);
        Color red = new Color(0xA8262A);
        for (int s : new int[] {-1, 1}) {
            double in = x + s * (half - 30), out = x + s * (half + 58);
            b.part(poly(in, y + 14, out, y + 14, x + s * (half + 34), y + 14 + height * 0.45, out, y + 14 + height * 0.9, in, y + 14 + height * 0.9), Brush.dark(red, 0.35));
        }
        b.part(poly(x - half, y, x + half, y, x + half, y + height, x - half, y + height), red);
    }

    private static void sword(Brush b, double degrees, double k) {
        double r = Math.toRadians(degrees);
        b.turn(-Math.sin(r) * 27 * k, Math.cos(r) * 27 * k, degrees, k, () -> {
            b.part(poly(-4, -8, 4, -8, 4, -50, 0, -60, -4, -50), STEEL);
            b.part(box(-12, -8, 24, 5), GOLD);
            b.part(box(-3, -3, 6, 14), LEATHER);
        });
    }

    private static void bow(Brush b) {
        b.rod(WOOD, 2, -2, -10, 4, -6, 6, 0, 4, 6, -2, 10);
        b.line(PALE, 0.9, -2, -10, -2, 10);
        b.line(STEEL, 1.6, -9, 0, 9, 0);
    }

    private static void star(Brush b, Color c, Color glow) {
        b.glow(0, 0, 15, glow);
        double[] p = new double[16];
        for (int i = 0; i < 8; i++) {
            double r = i % 2 == 0 ? 11 : 4, a = Math.PI * i / 4;
            p[2 * i] = Math.sin(a) * r;
            p[2 * i + 1] = -Math.cos(a) * r;
        }
        b.part(poly(p), c);
    }

    private static void cross(Brush b, double far, double near) {
        double[] p = new double[16];
        for (int i = 0; i < 8; i++) {
            double r = i % 2 == 0 ? far : near, a = Math.PI * i / 4;
            p[2 * i] = Math.sin(a) * r;
            p[2 * i + 1] = -Math.cos(a) * r;
        }
        b.part(poly(p), new Color(0xC89AFF));
        b.dot(0, 0, near * 0.7, Color.WHITE);
    }

    private static void flame(Brush b, double k) {
        b.at(0, 0, k, k, () -> {
            b.part(blob(0, -14, 5, -4, 9, 4, 5, 12, -5, 12, -9, 4, -4, -3), new Color(0xE8622A));
            b.part(blob(0, -3, 4, 5, 0, 11, -4, 5), new Color(0xFFD25A));
        });
    }

    private static void ward(Brush b, Color c) {
        b.glow(0, 0, 15, c);
        b.part(blob(-8, -8, 0, -11, 8, -8, 8, 1, 0, 12, -8, 1), Brush.dark(c, 0.3));
        b.line(PALE, 1.8, -4, 0, -1, 4, 5, -4);
    }
}
