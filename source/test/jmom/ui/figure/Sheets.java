package jmom.ui.figure;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import javax.imageio.ImageIO;
import jmom.config.GameConfig;
import jmom.config.UnitType;

/** Sprawdza, czy każda zwykła jednostka ma własną figurkę, i zapisuje arkusze PNG: po jednym na rasę i jeden zbiorczy. */
public final class Sheets {
    private static final Color BACK = new Color(0x1C1F29), CARD = new Color(0x2A2F3C), GOLD = new Color(0xE3B75B), TEXT = new Color(0xE6E6E6), BANNER = new Color(0x2F62B5);
    private static final int W = 348, H = 268;

    private Sheets() {}

    public static void main(String[] args) throws IOException {
        List<UnitType> units = GameConfig.load(Path.of("konfiguracja")).units.values().stream().filter(u -> !u.fantastic()).toList();
        List<String> errors = check(units);
        File folder = new File(args[0]);
        if (!folder.isDirectory() && !folder.mkdirs()) errors.add("nie można utworzyć " + folder);
        if (errors.isEmpty()) {
            for (String race : new TreeSet<>(units.stream().flatMap(u -> u.races().stream()).toList())) {
                sheet(folder, race, units.stream().filter(u -> u.races().equals(java.util.Set.of(race))).toList());
            }
            sheet(folder, "Okręty i katapulta", units.stream().filter(u -> u.races().size() > 1).toList());
            all(folder, units);
        }
        for (String e : errors) System.out.println("BŁĄD figurki: " + e);
        System.out.println(errors.isEmpty() ? "Figurki: " + units.size() + " jednostek, wszystko działa." : "Figurki: SĄ BŁĘDY.");
        System.exit(errors.isEmpty() ? 0 : 1);
    }

    private static List<String> check(List<UnitType> units) {
        List<String> errors = new ArrayList<>();
        Map<Integer, String> seen = new HashMap<>();
        for (UnitType u : units) {
            if (!Figures.has(u)) {
                errors.add(u.name() + ": brak rysunku");
                continue;
            }
            Rectangle2D r = Figures.bounds(u);
            if (r.getHeight() < 50) errors.add(u.name() + ": pusty albo za mały rysunek " + r);
            if (r.getMinX() < -250 || r.getMaxX() > 250 || r.getMinY() < -390) errors.add(u.name() + ": rysunek wychodzi poza obszar " + r);
            if (u.flies() ? r.getMaxY() > 0 : r.getMaxY() > 14 || r.getMaxY() < -4) errors.add(u.name() + ": zła wysokość nad ziemią " + r);
            BufferedImage image = new BufferedImage(200, 200, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            Figures.paintMap(g, u, BANNER, 0, 0, 200);
            g.dispose();
            String same = seen.put(Arrays.hashCode(image.getRGB(0, 0, 200, 200, null, 0, 200)), u.name());
            if (same != null) errors.add(u.name() + " wygląda tak samo jak " + same);
        }
        return errors;
    }

    private static Graphics2D open(BufferedImage image) {
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(BACK);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        return g;
    }

    private static void sheet(File folder, String title, List<UnitType> units) throws IOException {
        int columns = 4, rows = (units.size() + columns - 1) / columns;
        BufferedImage image = new BufferedImage(20 + columns * (W + 12), 70 + rows * (H + 12), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = open(image);
        g.setColor(GOLD);
        g.setFont(new Font("DejaVu Serif", Font.BOLD, 26));
        g.drawString(title, 20, 42);
        g.setFont(new Font("DejaVu Sans", Font.PLAIN, 13));
        g.setColor(TEXT);
        g.drawString("Duży rysunek, obok oddział w walce i figurka na mapie", 340, 40);
        for (int i = 0; i < units.size(); i++) card(g, units.get(i), 16 + i % columns * (W + 12), 60 + i / columns * (H + 12));
        g.dispose();
        ImageIO.write(image, "png", new File(folder, title.toLowerCase(java.util.Locale.ROOT).replace("ę", "e").replace(' ', '-') + ".png"));
    }

    private static void card(Graphics2D g, UnitType u, int x, int y) {
        g.setColor(CARD);
        g.fill(new RoundRectangle2D.Double(x, y, W, H, 12, 12));
        Rectangle2D r = Figures.bounds(u);
        double k = Math.min(1.75, Math.min(200 / r.getWidth(), 212 / -r.getMinY()));
        Figures.paint(g, u, BANNER, x + 108 - r.getCenterX() * k, y + 226, k);
        Rectangle2D field = new Rectangle2D.Double(x + 222, y + 14, 116, 116);
        ground(g, u, field);
        Figures.paintUnit(g, u, BANNER, u.figures(), field, false);
        Rectangle2D tile = new Rectangle2D.Double(x + 256, y + 150, 48, 48);
        ground(g, u, tile);
        Figures.paintMap(g, u, BANNER, tile.getX(), tile.getY(), 48);
        g.setColor(TEXT);
        g.setFont(new Font("DejaVu Sans", Font.BOLD, 14));
        g.drawString(u.name(), x + 12, y + 256);
        g.setFont(new Font("DejaVu Sans", Font.PLAIN, 12));
        g.setColor(new Color(0x9AA3B5));
        g.drawString("figur: " + u.figures() + (u.flies() ? ", lata" : ""), x + 232, y + 256);
    }

    private static void ground(Graphics2D g, UnitType u, Rectangle2D r) {
        boolean sea = java.util.Set.of(UnitType.Movement.WATER).equals(u.movement());
        g.setPaint(new GradientPaint(0, (float) r.getY(), new Color(sea ? 0x3A6E9C : 0x5C7A44), 0, (float) r.getMaxY(), new Color(sea ? 0x28527C : 0x456036)));
        g.fill(r);
    }

    private static void all(File folder, List<UnitType> units) throws IOException {
        int columns = 12, cell = 150, rows = (units.size() + columns - 1) / columns;
        BufferedImage image = new BufferedImage(columns * cell + 20, rows * (cell + 18) + 20, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = open(image);
        g.setFont(new Font("DejaVu Sans", Font.PLAIN, 11));
        for (int i = 0; i < units.size(); i++) {
            int x = 10 + i % columns * cell, y = 10 + i / columns * (cell + 18);
            g.setColor(CARD);
            g.fillRoundRect(x + 3, y, cell - 6, cell + 12, 10, 10);
            Figures.paintMap(g, units.get(i), BANNER, x + 10, y + 2, cell - 20);
            g.setColor(TEXT);
            String name = units.get(i).name();
            g.drawString(name, x + (cell - g.getFontMetrics().stringWidth(name)) / 2, y + cell + 4);
        }
        g.dispose();
        ImageIO.write(image, "png", new File(folder, "wszystkie.png"));
    }
}
