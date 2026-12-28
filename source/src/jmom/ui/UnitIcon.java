package jmom.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import jmom.city.Unit;

/** Znak oddziału: tarcza w kolorze gracza z symbolem, na polu 40 × 40. */
final class UnitIcon {
    private UnitIcon() {}

    static void paint(Graphics2D g, Unit u, Color banner) {
        Path2D shield = new Path2D.Double();
        shield.moveTo(3, 3);
        shield.lineTo(37, 3);
        shield.lineTo(37, 21);
        shield.quadTo(35, 33, 20, 39);
        shield.quadTo(5, 33, 3, 21);
        shield.closePath();
        g.setColor(banner);
        g.fill(shield);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2.2f));
        g.draw(shield);
        if (u.hero != null) {
            g.setColor(new Color(0xE3B757));
            g.fillPolygon(new int[] {9, 8, 14, 20, 26, 32, 31}, new int[] {27, 11, 18, 8, 18, 11, 27}, 7);
            return;
        }
        switch (u.name) {
            case Unit.SETTLERS -> {
                g.setColor(new Color(0xF3EBD6));
                g.fillArc(9, 8, 22, 20, 0, 180);
                g.setColor(new Color(0x9C6B3E));
                g.fillRect(9, 18, 22, 5);
                g.setColor(new Color(0x2A2119));
                g.fillOval(10, 21, 8, 8);
                g.fillOval(22, 21, 8, 8);
            }
            case "Swordsmen" -> {
                g.setColor(new Color(0xF1F1EC));
                g.fillPolygon(new int[] {18, 20, 22, 22, 18}, new int[] {10, 6, 10, 24, 24}, 5);
                g.setColor(new Color(0xE3B757));
                g.fillRect(13, 24, 14, 3);
                g.fillRect(18, 27, 4, 6);
            }
            default -> {
                g.setColor(new Color(0xC79A62));
                g.fillRect(19, 13, 3, 20);
                g.setColor(new Color(0xF1F1EC));
                g.fillPolygon(new int[] {15, 20, 26}, new int[] {15, 5, 15}, 3);
            }
        }
    }
}
