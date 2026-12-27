package jmom.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JComponent;
import jmom.city.City;
import jmom.city.Unit;
import jmom.config.Terrain;
import jmom.game.Game;
import jmom.world.WorldMap.Pos;

/** Symboliczna mapa całego świata: jeden kolor na pole, kwadraty miast i punkty oddziałów. */
final class MiniMap extends JComponent {
    private static final long serialVersionUID = 1L;

    private final transient Game game;

    MiniMap(Game game) {
        this.game = game;
        setPreferredSize(new Dimension(288, 288 * game.map.height / game.map.width));
    }

    @Override
    protected void paintComponent(Graphics g) {
        double sx = (double) getWidth() / game.map.width, sy = (double) getHeight() / game.map.height;
        for (Pos p : game.map.positions()) {
            Terrain t = game.map.at(p).terrain;
            Color c = !game.explored(p) ? Theme.UNKNOWN : t == Terrain.RIVER ? new Color(0x3F86A6) : Ground.color(t, game.plane);
            square(g, p, c, sx, sy, 1);
        }
        for (Unit u : game.units) square(g, u.pos, Color.WHITE, sx, sy, 0.5);
        for (City c : game.cities) {
            if (!game.explored(c.pos)) continue;
            square(g, c.pos, Color.BLACK, sx, sy, 1);
            square(g, c.pos, c.neutral ? new Color(0xC07A42) : new Color(0x5CA0FF), sx, sy, 0.75);
        }
        g.setColor(Theme.LINE);
        g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
    }

    private static void square(Graphics g, Pos p, Color c, double sx, double sy, double part) {
        g.setColor(c);
        double gap = (1 - part) / 2;
        int x = (int) Math.floor((p.x() + gap) * sx), y = (int) Math.floor((p.y() + gap) * sy);
        g.fillRect(x, y, (int) Math.ceil((p.x() + 1 - gap) * sx) - x, (int) Math.ceil((p.y() + 1 - gap) * sy) - y);
    }
}
