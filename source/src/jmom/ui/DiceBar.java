package jmom.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import jmom.core.Journal.Roll;

/** Pasek kostki: na złoto trafiające liczby, znacznik pokazuje, co wypadło. */
final class DiceBar {
    static final int HEIGHT = 34;

    private DiceBar() {}

    static String text(String name, Roll r) {
        String hit = r.hit() <= 0 ? "nic nie trafia" : "trafia " + (r.hit() == 1 ? "1" : "1–" + r.hit());
        return name + ": kostka " + r.sides() + ", " + hit + ", wypadło ";
    }

    static void paint(Graphics2D g, String name, Roll r, int x, int y, int width) {
        Color result = r.happened() ? Theme.GOOD : Theme.BAD;
        String text = text(name, r);
        g.setFont(Theme.BODY.deriveFont(11f));
        g.setColor(Theme.MUTED);
        g.drawString(text, x, y + 12);
        int end = x + g.getFontMetrics().stringWidth(text);
        g.setFont(Theme.BOLD.deriveFont(11f));
        g.setColor(result);
        g.drawString(String.valueOf(r.result()), end, y + 12);
        g.setColor(Theme.BACK);
        g.fillRoundRect(x, y + 18, width, 7, 7, 7);
        g.setColor(Theme.GOLD);
        if (r.hit() > 0) g.fillRect(x, y + 18, Math.max(3, Math.min(width, width * r.hit() / r.sides())), 7);
        int at = x + (int) Math.round(width * (r.result() - 0.5) / r.sides());
        g.setColor(result);
        g.fillRect(at - 1, y + 16, 2, 11);
        g.fill(new Polygon(new int[] {at, at - 5, at + 5}, new int[] {y + 25, y + HEIGHT - 1, y + HEIGHT - 1}, 3));
    }
}
