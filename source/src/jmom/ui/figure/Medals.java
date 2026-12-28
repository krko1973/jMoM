package jmom.ui.figure;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;

/** Medale doświadczenia w dolnym rogu ikony: trzy srebrne, potem trzy złote, potem czerwone. */
public final class Medals {
    static final Color SILVER = new Color(0xDDE3EA), GOLD = new Color(0xFFC52E), RED = new Color(0xE8322E);

    private Medals() {}

    /** level liczony od 0; poziom 0 nie ma medalu. */
    static int count(int level) {
        return level <= 0 ? 0 : (level - 1) % 3 + 1;
    }

    static Color color(int level) {
        return level <= 3 ? SILVER : level <= 6 ? GOLD : RED;
    }

    /** Medale w lewym dolnym rogu kwadratu o boku size. */
    public static void paint(Graphics2D g, int level, double x, double y, double size) {
        Graphics2D d = (Graphics2D) g.create();
        d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double w = size * 0.14, top = y + size - w * 1.2;
        for (int i = 0; i < count(level); i++) {
            double left = x + w * (0.3 + i * 1.08);
            dot(d, new Color(0x14161B), left - w * 0.08, top - w * 0.08, w * 1.16, w * 1.16);
            dot(d, color(level), left + w * 0.06, top + w * 0.06, w * 0.88, w * 0.88);
            dot(d, new Color(255, 255, 255, 150), left + w * 0.24, top + w * 0.18, w * 0.28, w * 0.24);
        }
        d.dispose();
    }

    private static void dot(Graphics2D g, Color c, double x, double y, double w, double h) {
        g.setColor(c);
        g.fill(new Ellipse2D.Double(x, y, w, h));
    }
}
