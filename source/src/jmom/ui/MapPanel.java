package jmom.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import jmom.city.City;
import jmom.city.CityEconomy;
import jmom.city.Unit;
import jmom.config.UnitType;
import jmom.game.Game;
import jmom.world.WorldMap.Pos;
import jmom.ui.figure.Figures;
import jmom.ui.figure.Medals;

/** Duża mapa. Pokazuje tylko to, co gracz odkrył. */
final class MapPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    /** Mgłę liczy się na mniejszym obrazie i powiększa, dzięki czemu ma miękki brzeg. */
    private static final int FOG_CELLS = 8;

    interface Clicks {
        void tile(Pos p, boolean right, int count);
    }

    private final transient Game game;
    /** Dostaje pole pod myszką albo null, gdy myszka jest poza mapą. */
    private final transient Consumer<Pos> hovered;
    private transient BufferedImage ground;
    private transient BufferedImage fog;
    private int size;
    private transient Pos selected;
    private transient Pos hover;
    private transient Set<Unit> marching = Set.of();

    MapPanel(Game game, Clicks clicks, Consumer<Pos> hovered) {
        this.game = game;
        this.hovered = hovered;
        setBackground(Theme.UNKNOWN);
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Pos p = tileAt(e.getX(), e.getY());
                if (p != null) clicks.tile(p, SwingUtilities.isRightMouseButton(e), e.getClickCount());
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                hover(tileAt(e.getX(), e.getY()));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover(null);
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    private void hover(Pos p) {
        if (Objects.equals(p, hover)) return;
        hover = p;
        hovered.accept(p);
        repaint();
    }

    /** Zaznacza pole i oddziały. Trasy widać dla wszystkich, a zaznaczonych wyraźniej. */
    void show(Pos tile, Set<Unit> units, boolean targeting) {
        selected = tile;
        marching = Set.copyOf(units);
        fog = null;
        setCursor(Cursor.getPredefinedCursor(targeting ? Cursor.CROSSHAIR_CURSOR : Cursor.DEFAULT_CURSOR));
        repaint();
    }

    private int offsetX() {
        return (getWidth() - size * game.map.width) / 2;
    }

    private int offsetY() {
        return (getHeight() - size * game.map.height) / 2;
    }

    private Pos tileAt(int px, int py) {
        if (size == 0 || px < offsetX() || py < offsetY()) return null;
        int x = (px - offsetX()) / size, y = (py - offsetY()) / size;
        return game.map.inside(x, y) ? new Pos(x, y) : null;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        int wanted = Math.max(8, Math.min(getWidth() / game.map.width, getHeight() / game.map.height));
        if (wanted != size || ground == null) {
            size = wanted;
            ground = new Ground(game.map, game.plane, size, true).render();
        }
        if (fog == null) fog = renderFog();
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(offsetX(), offsetY());
        g.drawImage(ground, 0, 0, null);
        Ground.smooth(g);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(fog, 0, 0, size * game.map.width, size * game.map.height, null);
        if (selected != null) {
            City c = game.cityAt(selected);
            if (c != null && !c.neutral) catchment(g, selected, c);
        }
        for (City c : game.cities) if (game.explored(c.pos)) city(g, c);
        for (Unit u : game.units) if (!marching.contains(u)) way(g, u, 110);
        for (Unit u : marching) way(g, u, 230);
        for (Pos p : game.units.stream().map(u -> u.pos).distinct().toList()) units(g, p);
        if (hover != null) frame(g, hover, new Color(255, 255, 255, 110), 1);
        if (selected != null) frame(g, selected, Theme.GOLD, 2);
        Unit settlers = marching.stream().filter(Unit::settlers).findFirst().orElse(null);
        if (settlers != null && hover != null) site(g, hover, settlers);
        g.dispose();
    }

    /** Nieodkryte pola są całkiem zakryte, a przejście mieści się po stronie pól odkrytych. */
    private BufferedImage renderFog() {
        int n = FOG_CELLS, w = game.map.width * n, h = game.map.height * n;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        int rgb = Theme.UNKNOWN.getRGB() & 0xFFFFFF;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                double alpha = 1;
                if (game.explored(new Pos(x / n, y / n))) {
                    double distance = distanceToUnknown(x, y);
                    alpha = Math.max(0, 1 - distance / 0.45);
                }
                img.setRGB(x, y, (int) (alpha * 255) << 24 | rgb);
            }
        }
        return img;
    }

    /** Odległość w polach od najbliższego nieodkrytego pola, liczona tylko do sąsiadów. */
    private double distanceToUnknown(int cellX, int cellY) {
        double px = (cellX + 0.5) / FOG_CELLS, py = (cellY + 0.5) / FOG_CELLS, best = 1;
        Pos own = new Pos(cellX / FOG_CELLS, cellY / FOG_CELLS);
        for (Pos p : game.map.neighbours(own)) {
            if (game.explored(p)) continue;
            double dx = Math.max(0, Math.max(p.x() - px, px - p.x() - 1)), dy = Math.max(0, Math.max(p.y() - py, py - p.y() - 1));
            best = Math.min(best, Math.hypot(dx, dy));
        }
        return best;
    }

    private void frame(Graphics2D g, Pos p, Color c, int width) {
        g.setColor(c);
        g.setStroke(new BasicStroke(width));
        g.drawRoundRect(p.x() * size + 1, p.y() * size + 1, size - 2, size - 2, 6, 6);
    }

    /** Gdy zaznaczeni są osadnicy: obszar i zasoby miasta, które stanęłoby na polu pod myszką. */
    private void site(Graphics2D g, Pos p, Unit settlers) {
        if (!game.explored(p) || game.cityAt(p) != null || game.map.at(p).terrain.water()) return;
        String why = game.economy.settleObstacle(p, game::explored);
        List<String> lines = new ArrayList<>();
        if (why != null) {
            lines.add("Tu nie powstanie miasto");
            int bracket = why.indexOf(" (");
            lines.add(bracket < 0 ? why : why.substring(0, bracket));
            if (bracket >= 0) lines.add(why.substring(bracket + 2, why.length() - 1));
        } else {
            CityEconomy.Site s = game.economy.site(p, settlers.race, game::explored);
            catchment(g, p, null);
            lines.add("Miasto w tym miejscu");
            // Nieodkryte pola mogą tylko podnieść limit.
            boolean more = s.unknown() > 0 && s.maxPopulation() < game.config.city.maxPopulation();
            lines.add(more ? "Mieszkańcy: limit " + s.maxPopulation() + " tys. lub więcej" : "Mieszkańcy: najwyżej " + s.maxPopulation() + " tys.");
            lines.add("Produkcja: +" + s.productionBonus() + "%");
            lines.add("Złoto z handlu: " + (s.tradeBonus() == 0 ? "bez premii" : "do +" + s.tradeBonus() + "%"));
            if (!s.minerals().isEmpty()) lines.add("Minerały: " + String.join(", ", s.minerals()));
            if (s.mineralGold() > 0) lines.add("Złoto z minerałów: +" + s.mineralGold());
            if (s.mineralPower() > 0) lines.add("Moc z minerałów: +" + s.mineralPower());
            if (!s.shared().isEmpty()) lines.add("Wspólne pola (½): " + s.shared().size()
                    + (s.neighbours().isEmpty() ? "" : ", " + String.join(", ", s.neighbours())));
            lines.add("Osada rośnie z szansą " + (s.unknown() > 0 ? "co najmniej " : "") + s.outpostGrowthChance() + "% na turę");
            if (s.unknown() > 0) lines.add("Nieodkryte pola, nieliczone: " + s.unknown());
        }
        card(g, p, why == null ? 2 : 0, lines);
    }

    /** Karta obok pola i jego obszaru o podanym promieniu: po prawej, a gdy brakuje miejsca, po lewej. */
    private void card(Graphics2D g, Pos p, int radius, List<String> lines) {
        var title = g.getFontMetrics(Theme.BOLD);
        var body = g.getFontMetrics(Theme.BODY);
        int w = title.stringWidth(lines.get(0)), row = body.getHeight() + 2, h = lines.size() * row + 18;
        for (String s : lines.subList(1, lines.size())) w = Math.max(w, body.stringWidth(s));
        w += 28;
        int x = (p.x() + radius + 1) * size + 6, y = (p.y() - radius) * size;
        if (x + w > getWidth() - offsetX()) x = (p.x() - radius) * size - 6 - w;
        x = Math.max(-offsetX(), x);
        y = Math.max(-offsetY(), Math.min(y, getHeight() - offsetY() - h));
        g.setColor(new Color(20, 22, 27, 235));
        g.fillRoundRect(x, y, w, h, 10, 10);
        g.setColor(Theme.GOLD);
        g.setStroke(new BasicStroke(1));
        g.drawRoundRect(x, y, w, h, 10, 10);
        for (int i = 0; i < lines.size(); i++) {
            g.setFont(i == 0 ? Theme.BOLD : Theme.BODY);
            g.setColor(i == 0 ? Theme.GOLD : Theme.TEXT);
            g.drawString(lines.get(i), x + 14, y + 9 + i * row + body.getAscent());
        }
    }

    private void catchment(Graphics2D g, Pos city, City owner) {
        java.awt.geom.Area area = new java.awt.geom.Area();
        for (Pos p : game.map.catchment(city)) {
            area.add(new java.awt.geom.Area(new java.awt.Rectangle(p.x() * size, p.y() * size, size, size)));
        }
        g.setColor(new Color(227, 183, 87, 28));
        g.fill(area);
        g.setColor(new Color(227, 183, 87, 190));
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1, new float[] {5, 4}, 0));
        g.draw(area);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(11, size / 3)));
        for (Pos p : game.economy.sharedTiles(game.map.catchment(city), owner)) {
            if (!game.explored(p)) continue;
            int x = p.x() * size + 4, y = p.y() * size + g.getFontMetrics().getAscent() + 1;
            g.setColor(new Color(0, 0, 0, 200));
            g.drawString("½", x + 1, y + 1);
            g.setColor(new Color(0xFF6B5E));
            g.drawString("½", x, y);
        }
    }

    private void city(Graphics2D g, City c) {
        Color flag = c.neutral ? new Color(0x8A5A34) : new Color(game.banner.rgb);
        Graphics2D d = (Graphics2D) g.create();
        d.translate(c.pos.x() * size, c.pos.y() * size);
        d.scale(size / 40.0, size / 40.0);
        d.setColor(new Color(20, 18, 16, 110));
        d.fillOval(1, 21, 38, 16);
        int houses = c.outpost() ? 1 : Math.min(5, 2 + c.size() / 4);
        int[][] spots = {{20, 30}, {10, 27}, {30, 27}, {15, 20}, {26, 20}};
        for (int i = houses - 1; i >= 0; i--) house(d, spots[i][0], spots[i][1]);
        if (c.fortress) {
            d.setColor(new Color(0xCFCBC0));
            d.fillRect(15, 6, 11, 20);
            d.setColor(new Color(0x8D897E));
            d.fillRect(22, 6, 4, 20);
            d.setColor(new Color(0xCFCBC0));
            for (int i = 0; i < 3; i++) d.fillRect(14 + i * 5, 2, 3, 5);
        }
        d.setColor(new Color(0x2A2119));
        d.fillRect(33, 4, 2, 22);
        d.setColor(flag);
        d.fillPolygon(new int[] {33, 21, 33}, new int[] {4, 8, 13}, 3);
        d.dispose();

        String text = c.outpost() ? c.name : c.name + " (" + c.size() + ")";
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(10, size * 3 / 10)));
        var fm = g.getFontMetrics();
        int w = fm.stringWidth(text) + 8, x = c.pos.x() * size + size / 2 - w / 2, y = (c.pos.y() + 1) * size - 1;
        g.setColor(new Color(18, 18, 20, 190));
        g.fillRoundRect(x, y, w, fm.getHeight(), 6, 6);
        g.setColor(c.neutral ? new Color(0xE0B58C) : new Color(0xCFE2FF));
        g.drawString(text, x + 4, y + fm.getAscent());
    }

    private static void house(Graphics2D g, int x, int y) {
        g.setColor(new Color(0xE6D7B4));
        g.fillRect(x - 5, y - 5, 10, 8);
        g.setColor(new Color(0xB09A72));
        g.fillRect(x + 1, y - 5, 4, 8);
        g.setColor(new Color(0xA8492F));
        g.fillPolygon(new int[] {x - 7, x, x + 7}, new int[] {y - 4, y - 12, y - 4}, 3);
    }

    private void way(Graphics2D g, Unit u, int alpha) {
        List<Pos> path = u.target == null ? null : game.path(u.pos, u.target);
        if (path == null) return;
        Path2D way = new Path2D.Double();
        way.moveTo((u.pos.x() + 0.5) * size, (u.pos.y() + 0.5) * size);
        for (Pos p : path) way.lineTo((p.x() + 0.5) * size, (p.y() + 0.5) * size);
        g.setColor(new Color(255, 255, 255, alpha));
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1, new float[] {3, 8}, 0));
        g.draw(way);
    }

    /** Oddziały na polu: w mieście mały znaczek z liczbą, poza miastem figurka. */
    private void units(Graphics2D g, Pos p) {
        List<Unit> here = game.unitsAt(p);
        Graphics2D d = (Graphics2D) g.create();
        d.translate(p.x() * size, p.y() * size);
        d.scale(size / 40.0, size / 40.0);
        boolean inCity = game.cityAt(p) != null;
        if (inCity) {
            d.scale(0.42, 0.42);
        } else {
            d.translate(1, 0);
            d.scale(0.95, 0.95);
        }
        Unit first = here.stream().filter(u -> marching.contains(u)).findFirst().orElse(here.get(0));
        Color banner = new Color(game.banner.rgb);
        UnitType type = inCity || first.hero != null ? null : type(first);
        if (first.hero != null && !inCity) Figures.paintMap(d, Figures.hero(first.name), banner, 0, 0, 40);
        else if (type != null) Figures.paintMap(d, type, banner, 0, 0, 40);
        else UnitIcon.paint(d, first, banner);
        if (!inCity) Medals.paint(d, game.level(first), 0, 0, 40);
        if (here.size() > 1) {
            d.setFont(new Font(Font.SANS_SERIF, Font.BOLD, inCity ? 22 : 15));
            String n = String.valueOf(here.size());
            int w = d.getFontMetrics().stringWidth(n) + 8;
            d.setColor(new Color(0x15171C));
            d.fillRoundRect(40 - w / 2, 0, w, inCity ? 26 : 18, 8, 8);
            d.setColor(Color.WHITE);
            d.drawString(n, 44 - w / 2, inCity ? 21 : 14);
        }
        d.dispose();
    }

    /** Jednostka z listy wszystkich ras, np. Swordsmen u Gnolls to Gnoll Swordsmen; null, gdy nie ma figurki. */
    private UnitType type(Unit u) {
        return game.config.units.values().stream().filter(t -> t.races().contains(u.race.name()) && (t.name().equals(u.name) || t.name().endsWith(" " + u.name)))
                .filter(Figures::has).findFirst().orElse(null);
    }
}
