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
import jmom.ui.figure.Figures.Model;

/** Sprawdza, czy każda jednostka, stwór i bohater mają własną figurkę, i zapisuje arkusze PNG: rasy, magie, bohaterowie i arkusze zbiorcze. */
public final class Sheets {
    private static final Color BACK = new Color(0x1C1F29), CARD = new Color(0x2A2F3C), GOLD = new Color(0xE3B75B), TEXT = new Color(0xE6E6E6), BANNER = new Color(0x2F62B5);
    private static final int W = 348, H = 268;

    private Sheets() {}

    public static void main(String[] args) throws IOException {
        List<UnitType> types = List.copyOf(GameConfig.load(Path.of("konfiguracja")).units.values());
        List<Model> units = types.stream().filter(u -> !u.fantastic()).map(Figures::model).toList();
        List<Model> creatures = types.stream().filter(UnitType::fantastic).map(Figures::model).toList();
        List<Model> heroes = Figures.heroes().stream().map(Figures::hero).toList();
        List<Model> all = java.util.stream.Stream.of(units, creatures, heroes).flatMap(List::stream).toList();
        List<String> errors = check(types, all);
        if (heroes.size() != 35) errors.add("bohaterów jest " + heroes.size() + " zamiast 35");
        for (Model u : heroes) if (!Portraits.has(u.name())) errors.add(u.name() + ": brak portretu");
        String[] medals = {"0", "1s", "2s", "3s", "1z", "2z", "3z", "1c", "2c"};
        for (int i = 0; i < medals.length; i++) {
            Color c = Medals.color(i);
            String is = Medals.count(i) + (i == 0 ? "" : c == Medals.SILVER ? "s" : c == Medals.GOLD ? "z" : "c");
            if (!is.equals(medals[i])) errors.add("medale poziomu " + i + ": " + is + " zamiast " + medals[i]);
        }
        File folder = new File(args[0]);
        if (!folder.isDirectory() && !folder.mkdirs()) errors.add("nie można utworzyć " + folder);
        if (errors.isEmpty()) {
            for (String race : new TreeSet<>(types.stream().flatMap(u -> u.races().stream()).toList())) {
                sheet(folder, race, types.stream().filter(u -> u.races().equals(java.util.Set.of(race))).map(Figures::model).toList());
            }
            sheet(folder, "Okręty i katapulta", types.stream().filter(u -> u.races().size() > 1).map(Figures::model).toList());
            for (String realm : new TreeSet<>(types.stream().filter(UnitType::fantastic).map(UnitType::realm).toList())) {
                sheet(folder, "Stwory " + realm, types.stream().filter(u -> realm.equals(u.realm())).map(Figures::model).toList());
            }
            sheet(folder, "Bohaterowie zwykli", heroes.subList(0, 24));
            sheet(folder, "Bohaterowie najsilniejsi", heroes.subList(24, 35));
            List<Model> pairs = new ArrayList<>();
            for (String name : List.of("War Trolls", "Great Drake", "High Men Swordsmen", "Paladins", "Nightblades", "Shin Bo the Ninja")) {
                Model u = all.stream().filter(x -> x.name().equals(name)).findFirst().orElseThrow();
                pairs.add(u.faint(false));
                pairs.add(u.faint(true));
            }
            sheet(folder, "Niewidzialni", pairs, false);
            portraits(folder);
            all(folder, "wszystkie", units);
            all(folder, "wszystkie-stwory", creatures);
            all(folder, "wszyscy-bohaterowie", heroes);
        }
        for (String e : errors) System.out.println("BŁĄD figurki: " + e);
        System.out.println(errors.isEmpty() ? "Figurki: " + units.size() + " jednostek, " + creatures.size() + " stworów, " + heroes.size() + " bohaterów, wszystko działa." : "Figurki: SĄ BŁĘDY.");
        System.exit(errors.isEmpty() ? 0 : 1);
    }

    private static List<String> check(List<UnitType> types, List<Model> units) {
        List<String> errors = new ArrayList<>();
        Map<Integer, String> seen = new HashMap<>();
        for (UnitType u : types) if (!Figures.has(u)) errors.add(u.name() + ": brak rysunku");
        if (!errors.isEmpty()) return errors;
        if (units.stream().filter(Model::faint).count() != 2) errors.add("obrys powinni mieć tylko Nightblades i Shin Bo");
        for (Model u : units) {
            Rectangle2D r = Figures.bounds(u);
            if (r.getHeight() < 50) errors.add(u.name() + ": pusty albo za mały rysunek " + r);
            if (r.getMinX() < -270 || r.getMaxX() > 270 || r.getMinY() < -430) errors.add(u.name() + ": rysunek wychodzi poza obszar " + r);
            if (u.flies() ? r.getMaxY() > 0 : r.getMaxY() > 16 || r.getMaxY() < -4) errors.add(u.name() + ": zła wysokość nad ziemią " + r);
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

    private static void sheet(File folder, String title, List<Model> units) throws IOException {
        sheet(folder, title, units, true);
    }

    /** solid: duży rysunek bez niewidzialności, żeby było widać, jak jednostka wygląda. */
    private static void sheet(File folder, String title, List<Model> units, boolean solid) throws IOException {
        int columns = 4, rows = (units.size() + columns - 1) / columns;
        BufferedImage image = new BufferedImage(20 + columns * (W + 12), 70 + rows * (H + 12), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = open(image);
        g.setColor(GOLD);
        g.setFont(new Font("DejaVu Serif", Font.BOLD, 26));
        g.drawString(title, 20, 42);
        g.setFont(new Font("DejaVu Sans", Font.PLAIN, 13));
        g.setColor(TEXT);
        g.drawString("Duży rysunek, obok oddział w walce i figurka na mapie", 440, 40);
        for (int i = 0; i < units.size(); i++) card(g, units.get(i), solid, 16 + i % columns * (W + 12), 60 + i / columns * (H + 12));
        g.dispose();
        ImageIO.write(image, "png", new File(folder, title.toLowerCase(java.util.Locale.ROOT).replace("ę", "e").replace(' ', '-') + ".png"));
    }

    private static void card(Graphics2D g, Model u, boolean solid, int x, int y) {
        g.setColor(CARD);
        g.fill(new RoundRectangle2D.Double(x, y, W, H, 12, 12));
        Rectangle2D r = Figures.bounds(u);
        double k = Math.min(1.75, Math.min(200 / r.getWidth(), 212 / -r.getMinY()));
        Figures.paint(g, solid ? u.faint(false) : u, BANNER, x + 108 - r.getCenterX() * k, y + 226, k);
        Rectangle2D field = new Rectangle2D.Double(x + 222, y + 14, 116, 116);
        ground(g, u, field);
        Figures.paintUnit(g, u, BANNER, u.figures(), field, false);
        Rectangle2D tile = new Rectangle2D.Double(x + 256, y + 150, 48, 48);
        ground(g, u, tile);
        Figures.paintMap(g, u, BANNER, tile.getX(), tile.getY(), 48);
        g.setColor(TEXT);
        g.setFont(new Font("DejaVu Sans", Font.BOLD, u.name().length() > 22 ? 12 : 14));
        g.drawString(u.name(), x + 12, y + 256);
        g.setFont(new Font("DejaVu Sans", Font.PLAIN, 12));
        g.setColor(new Color(0x9AA3B5));
        g.drawString("figur: " + u.figures() + (u.flies() ? ", lata" : "") + (u.faint() ? ", ukryty" : ""), x + 222, y + 256);
    }

    private static void ground(Graphics2D g, Model u, Rectangle2D r) {
        boolean sea = u.swims();
        g.setPaint(new GradientPaint(0, (float) r.getY(), new Color(sea ? 0x3A6E9C : 0x5C7A44), 0, (float) r.getMaxY(), new Color(sea ? 0x28527C : 0x456036)));
        g.fill(r);
    }

    private static void portraits(File folder) throws IOException {
        List<String> names = List.copyOf(Figures.heroes());
        int columns = 7, w = 200, h = w * Portraits.H / Portraits.W;
        BufferedImage image = new BufferedImage(16 + columns * (w + 16), 16 + 5 * (h + 42), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = open(image);
        for (int i = 0; i < names.size(); i++) {
            int x = 16 + i % columns * (w + 16), y = 16 + i / columns * (h + 42);
            Portraits.paint(g, names.get(i), x, y, w);
            frame(g, names.get(i), x, y, w, h);
        }
        g.dispose();
        ImageIO.write(image, "png", new File(folder, "portrety.png"));
        image = new BufferedImage(16 + 3 * 316, 420, BufferedImage.TYPE_INT_RGB);
        g = open(image);
        String[] versions = {"A: pokazał się", "B: rozpływa się w dymie", "C: obrys i oczy"};
        for (int i = 0; i < 3; i++) {
            Portraits.paintShinBo(g, i, 16 + i * 316, 16, 300);
            frame(g, versions[i], 16 + i * 316, 16, 300, 300 * Portraits.H / Portraits.W);
        }
        g.dispose();
        ImageIO.write(image, "png", new File(folder, "portret-shin-bo.png"));
    }

    private static void frame(Graphics2D g, String name, int x, int y, int w, int h) {
        g.setColor(GOLD);
        g.setStroke(new java.awt.BasicStroke(2.5f));
        g.drawRect(x, y, w, h);
        g.setColor(TEXT);
        g.setFont(new Font("DejaVu Sans", Font.BOLD, 13));
        g.drawString(name, x + (w - g.getFontMetrics().stringWidth(name)) / 2, y + h + 22);
    }

    private static void all(File folder, String file, List<Model> units) throws IOException {
        int columns = 10, cell = 180, rows = (units.size() + columns - 1) / columns;
        BufferedImage image = new BufferedImage(columns * cell + 20, rows * (cell + 18) + 20, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = open(image);
        g.setFont(new Font("DejaVu Sans", Font.PLAIN, 12));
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
        ImageIO.write(image, "png", new File(folder, file + ".png"));
    }
}
