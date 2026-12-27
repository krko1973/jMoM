package jmom.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.Random;
import jmom.config.Plane;
import jmom.config.Terrain;
import jmom.world.Tile;
import jmom.world.WorldMap;
import jmom.world.WorldMap.Pos;

/** Rysuje teren wyspy do obrazu. Cała grafika powstaje w kodzie, bez plików z oryginalnej gry. */
final class Ground {
    /** Od tego udziału lądu piksel jest lądem. */
    private static final double COAST = 0.42;

    private final WorldMap map;
    private final int size;
    private final Plane plane;
    private final boolean dark;
    private final boolean objects;
    /** Które piksele są lądem. Rzeki kończą się dokładnie na linii brzegu. */
    private boolean[] dry;

    /** size: bok pola w pikselach; objects: czy rysować węzły, ruiny i minerały. */
    Ground(WorldMap map, Plane plane, int size, boolean objects) {
        this.plane = plane;
        dark = plane == Plane.MYRROR;
        this.map = map;
        this.size = size;
        this.objects = objects;
    }

    static Color color(Terrain t, Plane plane) {
        return new Color(plane == Plane.MYRROR ? myrror(t) : arcanus(t));
    }

    private static int arcanus(Terrain t) {
        return switch (t) {
            case OCEAN -> 0x1B3F5C;
            case SHORE -> 0x2F6B86;
            case GRASSLAND, RIVER -> 0x7FA04C;
            case FOREST, NATURE_NODE -> 0x55803F;
            case HILL -> 0x93965A;
            case MOUNTAIN, CHAOS_NODE -> 0x86806F;
            case DESERT -> 0xD2B876;
            case SWAMP -> 0x5E7355;
            case TUNDRA -> 0xCBD2D4;
            case VOLCANO -> 0x55423C;
            case SORCERY_NODE -> 0x7C9F62;
        };
    }

    /** Ciemny świat: brązowa ziemia i granatowe morze. */
    private static int myrror(Terrain t) {
        return switch (t) {
            case OCEAN -> 0x141B42;
            case SHORE -> 0x25336B;
            case GRASSLAND, RIVER -> 0x7D6048;
            case FOREST, NATURE_NODE -> 0x5F4938;
            case HILL -> 0x8C6E4F;
            case MOUNTAIN, CHAOS_NODE -> 0x6F625A;
            case DESERT -> 0xB08F66;
            case SWAMP -> 0x4C4639;
            case TUNDRA -> 0xA9A4A6;
            case VOLCANO -> 0x46322E;
            case SORCERY_NODE -> 0x6E5C5C;
        };
    }

    static void smooth(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    /** Szum o wartości od −1 do 1, gładki, powtarzalny dla tych samych współrzędnych. */
    private static double noise(double x, double y) {
        int ix = (int) Math.floor(x), iy = (int) Math.floor(y);
        double fx = x - ix, fy = y - iy;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        double top = hash(ix, iy) * (1 - fx) + hash(ix + 1, iy) * fx;
        double bottom = hash(ix, iy + 1) * (1 - fx) + hash(ix + 1, iy + 1) * fx;
        return top * (1 - fy) + bottom * fy;
    }

    private static double hash(int x, int y) {
        int h = x * 374761393 + y * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) & 0xFFFF) / 32767.5 - 1;
    }

    BufferedImage render() {
        int w = map.width * size, h = map.height * size;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        dry = new boolean[w * h];
        for (int py = 0; py < h; py++) {
            for (int px = 0; px < w; px++) {
                double x = (px + 0.5) / size, y = (py + 0.5) / size;
                // Przesunięcie szumem zamienia kwadratowe granice pól w naturalne linie.
                double wx = x + 0.20 * noise(x * 2.3, y * 2.3) + 0.08 * noise(x * 6 + 40, y * 6);
                double wy = y + 0.20 * noise(x * 2.3 + 90, y * 2.3) + 0.08 * noise(x * 6, y * 6 + 40);
                dry[py * w + px] = landShare(wx, wy) >= COAST;
                img.setRGB(px, py, groundColor(wx, wy, 1 + 0.05 * noise(x * 7, y * 7) + 0.04 * noise(x * 1.1, y * 1.1)));
            }
        }
        Graphics2D g = img.createGraphics();
        smooth(g);
        g.drawImage(rivers(w, h), 0, 0, null);
        for (Pos p : map.positions()) decorate(g, p);
        g.dispose();
        return img;
    }

    /** Udział lądu w czterech najbliższych polach, od 0 do 1. */
    private double landShare(double x, double y) {
        double cx = x - 0.5, cy = y - 0.5, land = 0;
        int ix = (int) Math.floor(cx), iy = (int) Math.floor(cy);
        double fx = cx - ix, fy = cy - iy;
        for (int dy = 0; dy < 2; dy++) {
            for (int dx = 0; dx < 2; dx++) {
                int tx = Math.max(0, Math.min(map.width - 1, ix + dx)), ty = Math.max(0, Math.min(map.height - 1, iy + dy));
                if (!map.at(tx, ty).terrain.water()) land += (dx == 0 ? 1 - fx : fx) * (dy == 0 ? 1 - fy : fy);
            }
        }
        return land;
    }

    /** Miesza kolory czterech najbliższych pól; ląd i woda mają ostrą granicę z jasnym brzegiem. */
    private int groundColor(double x, double y, double light) {
        double cx = x - 0.5, cy = y - 0.5;
        int ix = (int) Math.floor(cx), iy = (int) Math.floor(cy);
        double fx = cx - ix, fy = cy - iy, land = 0;
        double[] ground = new double[3], water = new double[3];
        for (int dy = 0; dy < 2; dy++) {
            for (int dx = 0; dx < 2; dx++) {
                int tx = Math.max(0, Math.min(map.width - 1, ix + dx)), ty = Math.max(0, Math.min(map.height - 1, iy + dy));
                double weight = (dx == 0 ? 1 - fx : fx) * (dy == 0 ? 1 - fy : fy);
                Terrain t = map.at(tx, ty).terrain;
                Color c = color(t, plane);
                double[] into = t.water() ? water : ground;
                into[0] += c.getRed() * weight;
                into[1] += c.getGreen() * weight;
                into[2] += c.getBlue() * weight;
                if (!t.water()) land += weight;
            }
        }
        boolean isLand = land >= COAST;
        double[] c = isLand ? ground : water;
        double total = isLand ? land : 1 - land;
        double edge = isLand ? Math.max(0, 1 - (land - COAST) / 0.10) : Math.max(0, (land - 0.16) / 0.26) * 0.45;
        int[] tint = isLand ? dark ? new int[] {158, 128, 98} : new int[] {222, 203, 150} : dark ? new int[] {76, 92, 152} : new int[] {126, 182, 190};
        int rgb = 0;
        for (int i = 0; i < 3; i++) {
            double v = c[i] / total * light;
            v = v * (1 - edge) + tint[i] * edge;
            rgb = rgb << 8 | (int) Math.max(0, Math.min(255, v));
        }
        return rgb;
    }

    private BufferedImage rivers(int w, int h) {
        BufferedImage layer = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = layer.createGraphics();
        smooth(g);
        for (int pass = 0; pass < 2; pass++) {
            g.setColor(pass == 0 ? new Color(dark ? 0x4B392B : 0x4F7A4A) : river());
            g.setStroke(new BasicStroke(size * (pass == 0 ? 0.27f : 0.19f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (Pos p : map.positions()) {
                if (map.at(p).terrain != Terrain.RIVER) continue;
                boolean toRiver = false;
                Pos sea = null;
                for (Pos n : map.neighbours(p)) {
                    if (n.x() != p.x() && n.y() != p.y()) continue;
                    if (map.at(n).terrain == Terrain.RIVER) {
                        link(g, p, n, 1);
                        toRiver = true;
                    } else if (map.at(n).terrain.water() && sea == null) {
                        sea = n;
                    }
                }
                if (sea != null) mouth(g, p, sea, pass == 0);
                else if (!toRiver) link(g, p, p, 1);
            }
        }
        g.dispose();
        for (int i = 0; i < dry.length; i++) if (!dry[i]) layer.setRGB(i % w, i / w, 0);
        return layer;
    }

    /** Ujście: rzeka rozszerza się jak lejek i przechodzi w kolor przybrzeżnej wody. */
    private void mouth(Graphics2D g, Pos river, Pos sea, boolean bank) {
        int dx = sea.x() - river.x(), dy = sea.y() - river.y();
        double x = bendX(river), y = bendY(river), edge = bank ? size * 0.04 : 0;
        // Na boki od ujścia potrzebna jest otwarta woda. W małym jeziorze szeroki lejek zalałby brzeg.
        boolean open = water(sea.x() + dy, sea.y() + dx) && water(sea.x() - dy, sea.y() - dx);
        double start = size * 0.095 + edge, end = size * (open ? 0.42 : 0.17) + edge, length = size * (open ? 1.1 : 0.8);
        Path2D funnel = new Path2D.Double();
        funnel.moveTo(x - dy * start, y + dx * start);
        funnel.quadTo(x + dx * length * 0.45 - dy * start, y + dy * length * 0.45 + dx * start, x + dx * length - dy * end, y + dy * length + dx * end);
        funnel.lineTo(x + dx * length + dy * end, y + dy * length - dx * end);
        funnel.quadTo(x + dx * length * 0.45 + dy * start, y + dy * length * 0.45 - dx * start, x + dy * start, y - dx * start);
        funnel.closePath();
        Color before = g.getColor();
        if (!bank) {
            g.setPaint(new java.awt.GradientPaint((float) x, (float) y, river(), (float) (x + dx * size * 0.6), (float) (y + dy * size * 0.6), new Color(dark ? 0x33427C : 0x5593A3)));
        }
        g.fill(funnel);
        g.setColor(before);
        link(g, river, river, 1);
    }

    private Color river() {
        return new Color(dark ? 0x2B3A78 : 0x3F86A6);
    }

    private boolean water(int x, int y) {
        return !map.inside(x, y) || map.at(x, y).terrain.water();
    }

    private void link(Graphics2D g, Pos a, Pos b, double part) {
        double ax = bendX(a), ay = bendY(a), bx = bendX(b), by = bendY(b);
        g.draw(new java.awt.geom.Line2D.Double(ax, ay, ax + (bx - ax) * part, ay + (by - ay) * part));
    }

    private double bendX(Pos p) {
        return (p.x() + 0.5 + 0.22 * hash(p.x() + 7, p.y())) * size;
    }

    private double bendY(Pos p) {
        return (p.y() + 0.5 + 0.22 * hash(p.x(), p.y() + 7)) * size;
    }

    private void decorate(Graphics2D g, Pos p) {
        Tile t = map.at(p);
        Random r = new Random(p.x() * 7919L + p.y() * 104729L);
        Graphics2D d = (Graphics2D) g.create();
        d.translate(p.x() * size, p.y() * size);
        d.scale(size / 40.0, size / 40.0);
        switch (t.terrain) {
            case FOREST, NATURE_NODE -> {
                for (int i = 0; i < 9; i++) tree(d, 5 + (i % 3) * 12 + r.nextInt(7), 13 + (i / 3) * 11 + r.nextInt(5), r);
            }
            case HILL -> {
                hill(d, 12 + r.nextInt(4), 20, 11);
                hill(d, 27 + r.nextInt(4), 25, 12);
                hill(d, 15 + r.nextInt(4), 34, 12);
            }
            case MOUNTAIN, CHAOS_NODE, VOLCANO -> {
                peak(d, 13 + r.nextInt(4), 27, 13, 21, t.terrain != Terrain.MOUNTAIN);
                peak(d, 26 + r.nextInt(4), 36, 14, 24, t.terrain != Terrain.MOUNTAIN);
            }
            case DESERT -> {
                d.setColor(new Color(0xB4975A));
                d.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < 3; i++) d.drawArc(5 + r.nextInt(14), 9 + i * 10, 16, 7, 20, 140);
            }
            case SWAMP -> {
                for (int i = 0; i < 5; i++) {
                    int x = 6 + r.nextInt(26), y = 9 + r.nextInt(24);
                    d.setColor(new Color(0x3F6660));
                    d.fillOval(x - 5, y, 12, 4);
                    d.setColor(new Color(0x9AAC6E));
                    d.drawLine(x, y + 1, x - 1, y - 6);
                    d.drawLine(x + 2, y + 1, x + 4, y - 5);
                }
            }
            default -> { }
        }
        if (objects && t.terrain.node()) node(d, t.terrain);
        if (objects && t.lair) ruin(d);
        if (objects && t.mineral != null) mineral(d, t.mineral);
        d.dispose();
    }

    private void tree(Graphics2D g, int x, int y, Random r) {
        g.setColor(new Color(20, 35, 18, 70));
        g.fillOval(x - 5, y - 2, 12, 5);
        int tone = r.nextInt(18);
        g.setColor(dark ? new Color(38 + tone, 27 + tone, 30 + tone) : new Color(38 + tone, 78 + tone, 42 + tone / 2));
        g.fillPolygon(new int[] {x - 5, x, x + 5}, new int[] {y, y - 13, y}, 3);
        g.setColor(dark ? new Color(84 + tone, 62 + tone, 66 + tone) : new Color(74 + tone, 118 + tone, 62));
        g.fillPolygon(new int[] {x - 5, x, x - 1}, new int[] {y, y - 13, y}, 3);
    }

    private void hill(Graphics2D g, int x, int y, int r) {
        g.setColor(new Color(dark ? 0x5E4732 : 0x6E7443));
        g.fillArc(x - r, y - r * 2 / 3, r * 2, r * 4 / 3, 0, 180);
        g.setColor(new Color(dark ? 0xA98660 : 0xAFB273));
        g.fillArc(x - r, y - r * 2 / 3, r * 3 / 2, r * 4 / 3, 40, 140);
    }

    private static void peak(Graphics2D g, int x, int y, int half, int height, boolean chaos) {
        g.setColor(chaos ? new Color(0x4A3630) : new Color(0x5C584F));
        g.fillPolygon(new int[] {x - half, x, x + half}, new int[] {y, y - height, y}, 3);
        g.setColor(chaos ? new Color(0x7A574B) : new Color(0x9C9686));
        g.fillPolygon(new int[] {x - half, x, x - 2}, new int[] {y, y - height, y}, 3);
        g.setColor(chaos ? new Color(0xE2703A) : new Color(0xF1F1EC));
        g.fillPolygon(new int[] {x - 4, x, x + 4, x + 1, x - 1}, new int[] {y - height + 7, y - height, y - height + 7, y - height + 5, y - height + 8}, 5);
    }

    private static void node(Graphics2D g, Terrain t) {
        Color c = t == Terrain.SORCERY_NODE ? new Color(0x4AA8F0) : t == Terrain.NATURE_NODE ? new Color(0x7BE36A) : new Color(0xFF6A3D);
        for (int r = 17; r >= 5; r -= 4) {
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 45 + (17 - r) * 9));
            g.fillOval(20 - r, 20 - r, 2 * r, 2 * r);
        }
        Path2D star = new Path2D.Double();
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * i / 4 - Math.PI / 2, r = i % 2 == 0 ? 9 : 3.4;
            if (i == 0) star.moveTo(20 + r * Math.cos(a), 20 + r * Math.sin(a));
            else star.lineTo(20 + r * Math.cos(a), 20 + r * Math.sin(a));
        }
        star.closePath();
        g.setColor(Color.WHITE);
        g.fill(star);
        g.setColor(c.darker().darker());
        g.setStroke(new BasicStroke(1.2f));
        g.draw(star);
    }

    private static void ruin(Graphics2D g) {
        g.setColor(new Color(25, 22, 20, 110));
        g.fillOval(6, 25, 29, 9);
        for (int[] c : new int[][] {{9, 13}, {17, 18}, {25, 10}}) {
            g.setColor(new Color(0xD9D2C0));
            g.fillRect(c[0], 30 - c[1], 5, c[1]);
            g.setColor(new Color(0x8C8474));
            g.fillRect(c[0] + 3, 30 - c[1], 2, c[1]);
        }
        g.setColor(new Color(0xEDE7D8));
        g.fillPolygon(new Polygon(new int[] {7, 24, 23, 8}, new int[] {13, 9, 6, 10}, 4));
        g.setColor(new Color(0x6A6456));
        g.drawPolygon(new int[] {7, 24, 23, 8}, new int[] {13, 9, 6, 10}, 4);
    }

    private static void mineral(Graphics2D g, String name) {
        Color c = new Color(switch (name) {
            case "Iron Ore" -> 0xB5573C;
            case "Coal" -> 0x2A2A2E;
            case "Silver Ore" -> 0xDADFE6;
            case "Gold Ore" -> 0xF3C53C;
            case "Gems" -> 0x8FE8F5;
            case "Mithril Ore" -> 0xF6FBFF;
            case "Adamantium Ore" -> 0x9C6BE0;
            case "Quork Crystals" -> 0x3F7BF0;
            case "Crysx Crystals" -> 0xFFF05A;
            case "Wild Game" -> 0x8A5A35;
            case "Nightshade" -> 0x7A3FA0;
            default -> 0xFF00FF;
        });
        g.setColor(new Color(0, 0, 0, 90));
        g.fillOval(26, 27, 12, 12);
        g.setColor(c);
        g.fillPolygon(new int[] {31, 36, 31, 26}, new int[] {25, 31, 37, 31}, 4);
        g.setColor(new Color(0x1C1A16));
        g.setStroke(new BasicStroke(1.1f));
        g.drawPolygon(new int[] {31, 36, 31, 26}, new int[] {25, 31, 37, 31}, 4);
    }
}
