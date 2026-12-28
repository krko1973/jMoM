package jmom.ui.figure;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import jmom.config.UnitType;
import jmom.ui.figure.Beasts.Wings;
import jmom.ui.figure.Person.Dress;
import jmom.ui.figure.Person.Hat;
import jmom.ui.figure.Person.Weapon;

/**
 * Figurki zwykłych jednostek, rysowane w całości przez jMoM. Dwie postaci: na mapę (jedna figurka na podstawce
 * w kolorze gracza) i do walki (cały oddział). Stwory nie mają jeszcze figurek.
 */
public final class Figures {
    private static final int CANVAS = 520, FEET = 400;
    private static final Map<String, Rectangle2D> BOUNDS = new HashMap<>();
    private static final Map<String, BufferedImage> SPRITES = new LinkedHashMap<>(64, 0.75f, true) {
        private static final long serialVersionUID = 1L;

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, BufferedImage> eldest) {
            return size() > 300;
        }
    };

    private Figures() {}

    public static boolean has(UnitType u) {
        return !u.fantastic() && drawing(u.name()).isPresent();
    }

    /** Jedna figurka z cieniem; (x, y) to ziemia pod nią, k skala (człowiek ma około 95 jednostek). */
    public static void paint(Graphics2D g, UnitType u, Color banner, double x, double y, double k) {
        Rectangle2D size = bounds(u);
        Graphics2D d = (Graphics2D) g.create();
        d.translate(x, y);
        d.scale(k, k);
        if (!swims(u)) shadow(d, u, size);
        body(d, u, banner);
        d.dispose();
    }

    /** Figurka na mapę: mieści się w kwadracie o boku size, stoi na podstawce w kolorze gracza. */
    public static void paintMap(Graphics2D g, UnitType u, Color banner, double x, double y, double size) {
        Rectangle2D r = bounds(u);
        double k = Math.min(size * 0.98 / Math.max(r.getWidth(), 60), size * 0.9 / Math.max(-r.getMinY(), 96)), cx = x + size / 2, cy = y + size * 0.89;
        Brush b = new Brush((Graphics2D) g.create(), banner);
        hints(b.g);
        double rx = size * 0.4, ry = size * 0.1;
        b.g.setColor(Brush.dark(banner, 0.65));
        b.g.fill(Brush.oval(cx, cy + size * 0.025, rx, ry));
        b.g.setColor(banner);
        b.g.fill(Brush.oval(cx, cy, rx, ry));
        b.g.setColor(Brush.light(banner, 0.35));
        b.g.setStroke(new java.awt.BasicStroke((float) Math.max(0.8, size * 0.02)));
        b.g.draw(Brush.oval(cx, cy, rx, ry));
        paint(b.g, u, banner, cx - r.getCenterX() * k, cy, k);
        b.g.dispose();
    }

    /** Oddział na polu walki; polegli są ledwie widoczni. left: patrzy w lewo. */
    public static void paintUnit(Graphics2D g, UnitType u, Color banner, int alive, Rectangle2D field, boolean left) {
        int n = u.figures(), columns = n == 1 ? 1 : n <= 4 ? 2 : n <= 6 ? 3 : 4, rows = (n + columns - 1) / columns;
        Rectangle2D r = bounds(u);
        double w = field.getWidth(), h = field.getHeight(), step = w / columns, stagger = rows == 1 ? 0 : step * 0.12;
        double k = Math.min((columns == 1 ? 0.98 : 1.4) * step / Math.max(r.getWidth(), 62), h * (n == 1 ? 0.88 : n == 2 ? 0.74 : 0.54) / Math.max(-r.getMinY(), 104));
        // Skrajne figury dotykają brzegów pola, środkowe stoją w równych odstępach.
        double wide = r.getWidth() * k, first = columns == 1 ? w / 2 : wide / 2, gap = columns == 1 ? 0 : (w - 2 * first - stagger) / (columns - 1);
        BufferedImage sprite = sprite(u, banner, k, g.getTransform().getScaleX());
        Graphics2D d = (Graphics2D) g.create();
        d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        double half = CANVAS * k / 2;
        for (int row = 0; row < rows; row++) {
            for (int c = 0; c < columns; c++) {
                int i = row * columns + c;
                if (i >= n) continue;
                double x = first + c * gap + (row == 0 ? stagger : 0) - r.getCenterX() * k, y = h * (n == 1 ? 0.93 : n == 2 ? 0.76 + 0.2 * c : row == 0 ? 0.56 : 0.96);
                d.setComposite(i < alive ? AlphaComposite.SrcOver : AlphaComposite.SrcOver.derive(0.16f));
                double from = field.getX() + (left ? w - x : x), feet = field.getY() + y;
                double side = left ? -1 : 1;
                var t = new java.awt.geom.AffineTransform(side * 2 * half / sprite.getWidth(), 0, 0, 2 * half / sprite.getHeight(), from - side * half, feet - FEET * k);
                d.drawImage(sprite, t, null);
            }
        }
        d.dispose();
    }

    /** Zajmowane miejsce przy skali 1, bez cienia; (0, 0) to ziemia pod figurką. */
    static synchronized Rectangle2D bounds(UnitType u) {
        return BOUNDS.computeIfAbsent(u.name(), name -> {
            BufferedImage image = new BufferedImage(CANVAS, CANVAS, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            g.translate(CANVAS / 2, FEET);
            body(g, u, Color.BLUE);
            g.dispose();
            int[] p = image.getRGB(0, 0, CANVAS, CANVAS, null, 0, CANVAS);
            int x0 = CANVAS, y0 = CANVAS, x1 = -1, y1 = -1;
            for (int i = 0; i < p.length; i++) {
                if (p[i] >>> 24 < 40) continue;
                x0 = Math.min(x0, i % CANVAS);
                x1 = Math.max(x1, i % CANVAS);
                y0 = Math.min(y0, i / CANVAS);
                y1 = Math.max(y1, i / CANVAS);
            }
            return new Rectangle2D.Double(x0 - CANVAS / 2, y0 - FEET, x1 - x0 + 1, y1 - y0 + 1);
        });
    }

    private static synchronized BufferedImage sprite(UnitType u, Color banner, double k, double screen) {
        double scale = k * Math.max(1, Math.abs(screen));
        return SPRITES.computeIfAbsent(u.name() + banner.getRGB() + "/" + Math.round(scale * 1000), key -> {
            int size = (int) Math.ceil(CANVAS * scale);
            BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            double s = (double) size / CANVAS;
            paint(g, u, banner, CANVAS / 2 * s, FEET * s, s);
            g.dispose();
            return image;
        });
    }

    private static boolean swims(UnitType u) {
        return !u.movement().contains(UnitType.Movement.GROUND) && u.movement().contains(UnitType.Movement.WATER);
    }

    private static void hints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    private static void shadow(Graphics2D g, UnitType u, Rectangle2D r) {
        hints(g);
        double rx = Math.min(r.getWidth() * 0.42, 74) * (u.flies() ? 0.7 : 1);
        g.setColor(new Color(0, 0, 0, u.flies() ? 60 : 80));
        g.fill(Brush.oval(r.getCenterX() * 0.6, 1, rx, rx * 0.2));
    }

    /** Lecące jednostki wiszą nad swoim cieniem. */
    private static void body(Graphics2D g, UnitType u, Color banner) {
        hints(g);
        if (u.flies()) g.translate(0, -20);
        drawing(u.name()).orElseThrow(() -> new IllegalArgumentException("Brak figurki: " + u.name())).accept(new Brush(g, banner));
    }

    // --- kto jak wygląda ---

    private static Consumer<Brush> walker(Race race, Dress dress, Hat hat, Weapon weapon, boolean shield) {
        return b -> new Person(b, race, dress, hat, weapon, shield).walk();
    }

    /** Jeździec: wierzchowiec, potem postać w miejscu siodła. */
    private static Consumer<Brush> rider(Consumer<Beasts> mount, double x, double y, double k, Race race, Dress dress, Hat hat, Weapon weapon, boolean shield) {
        return b -> {
            mount.accept(new Beasts(b));
            b.at(x, y, k, k, () -> new Person(b, race, dress, hat, weapon, shield).ride());
        };
    }

    private static Consumer<Brush> cavalry(Race race, Color horse, Color mane, Wings wings, boolean covered, Dress dress, Hat hat, Weapon weapon, boolean shield) {
        return b -> rider(m -> {
            m.horse(horse, mane, covered ? b.banner : null, wings, true);
            m.saddle();
        }, 0, -32, 0.86, race, dress, hat, weapon, shield).accept(b);
    }

    private static Consumer<Brush> beast(Consumer<Beasts> what) {
        return b -> what.accept(new Beasts(b));
    }

    private static Consumer<Brush> settlers(Race race) {
        return b -> {
            Beasts m = new Beasts(b);
            if (race == Race.DRACONIAN) b.at(-26, -64, 0.9, 0.9, () -> new Gear(b).batWing(new Color(0x4E9A6A)));
            b.at(64, 0, 0.66, 0.66, () -> m.horse(race.horse, Brush.dark(race.horse, 0.5), null, Wings.NONE, true));
            m.wagon();
            b.at(8, -20, 0.62, 0.62, () -> new Person(b, race, Dress.CLOTH, race.beastHead() ? Hat.NONE : Hat.CAP, Weapon.REINS, false).ride());
        };
    }

    private static Optional<Consumer<Brush>> drawing(String unit) {
        Color white = new Color(0xE9E6E0), brown = new Color(0x8D5B34), darkBrown = new Color(0x5A3A28), black = new Color(0x2B2830), ash = new Color(0xC9C4BC);
        Consumer<Brush> special = switch (unit) {
            case "Berserkers" -> b -> {
                new Person(b, Race.BARBARIAN, Dress.LEATHER, Hat.NONE, Weapon.GREATSWORD, false).walk();
                b.turn(-13, -38, 160, 0.8, () -> new Gear(b).axe());
            };
            case "Centaurs" -> b -> {
                new Beasts(b).horse(brown, darkBrown, null, Wings.NONE, false);
                b.at(24, -26, 0.92, 0.92, () -> new Person(b, Race.CENTAUR, Dress.CLOTH, Hat.NONE, Weapon.BOW, false).bust());
            };
            case "Manticores" -> beast(Beasts::manticore);
            case "Minotaurs" -> walker(Race.MINOTAUR, Dress.CLOTH, Hat.NONE, Weapon.FISTS, true);
            case "Nightblades" -> walker(Race.DARK_ELF, Dress.DARK_LEATHER, Hat.HOOD, Weapon.DAGGERS, false);
            case "Warlocks" -> walker(Race.DARK_ELF, Dress.DARK_LEATHER, Hat.NONE, Weapon.DOOM, false);
            case "Nightmares" -> cavalry(Race.DARK_ELF, black, new Color(0xE8432A), Wings.NONE, false, Dress.MAIL, Hat.HELM, Weapon.SWORD, false);
            case "Doom Drakes" -> rider(m -> m.dragon(new Color(0x7A4A9A), false), 2, -36, 0.78, Race.DRACONIAN, Dress.MAIL, Hat.HELM, Weapon.SPEAR, false);
            case "Wyvern Riders" -> rider(m -> m.dragon(new Color(0x5E8A4A), true), 2, -36, 0.82, Race.ORC, Dress.MAIL, Hat.HELM, Weapon.SPEAR, false);
            case "Air Ship" -> beast(Beasts::airShip);
            case "Hammerhands" -> walker(Race.DWARF, Dress.PLATE, Hat.HORNED, Weapon.HAMMER, false);
            case "Steam Cannon" -> beast(Beasts::steamCannon);
            case "Golem" -> beast(Beasts::golem);
            case "Wolf Riders" -> rider(m -> m.wolf(new Color(0x8A8F98)), 0, -20, 0.82, Race.GNOLL, Dress.MAIL, Hat.NONE, Weapon.SWORD, false);
            case "Slingers" -> walker(Race.HALFLING, Dress.CLOTH, Hat.NONE, Weapon.SLING, false);
            case "Longbowmen" -> walker(Race.HIGH_ELF, Dress.LEATHER, Hat.HOOD, Weapon.LONGBOW, false);
            case "Elven Lords" -> cavalry(Race.HIGH_ELF, brown, darkBrown, Wings.NONE, true, Dress.PLATE, Hat.PLUMED, Weapon.LANCE, true);
            case "Pegasai" -> cavalry(Race.HIGH_ELF, white, ash, Wings.FEATHERS, false, Dress.LEATHER, Hat.NONE, Weapon.BOW, false);
            case "Paladins" -> cavalry(Race.HIGH_MAN, white, ash, Wings.NONE, true, Dress.PLATE, Hat.PLUMED, Weapon.LANCE, true);
            case "Stag Beetle" -> rider(Beasts::beetle, -4, -56, 0.76, Race.KLACKON, Dress.CLOTH, Hat.NONE, Weapon.SPEAR, false);
            case "Dragon Turtle" -> rider(Beasts::turtle, -4, -54, 0.76, Race.LIZARDMAN, Dress.CLOTH, Hat.NONE, Weapon.SPEAR, false);
            case "Javelineers" -> walker(Race.LIZARDMAN, Dress.CLOTH, Hat.NONE, Weapon.JAVELIN, false);
            case "Horsebowmen" -> cavalry(Race.NOMAD, darkBrown, black, Wings.NONE, false, Dress.GREEN_CLOTH, Hat.CAP, Weapon.BOW, false);
            case "Rangers" -> cavalry(Race.NOMAD, brown, darkBrown, Wings.NONE, false, Dress.GREEN_CLOTH, Hat.HOOD, Weapon.LONGBOW, false);
            case "Griffins" -> rider(Beasts::griffin, 0, -26, 0.82, Race.NOMAD, Dress.MAIL, Hat.HELM, Weapon.LANCE, false);
            case "War Trolls" -> walker(Race.TROLL, Dress.PLATE, Hat.HORNED, Weapon.GREATSWORD, false);
            case "War Mammoths" -> rider(Beasts::mammoth, -4, -72, 0.66, Race.TROLL, Dress.CLOTH, Hat.NONE, Weapon.CLUB, false);
            case "Catapult" -> beast(Beasts::catapult);
            case "Trireme" -> beast(Beasts::trireme);
            case "Galley" -> beast(Beasts::galley);
            case "Warship" -> beast(Beasts::warship);
            default -> null;
        };
        if (special != null) return Optional.of(special);
        for (Race race : Race.values()) {
            if (race.prefix.isEmpty() || !unit.startsWith(race.prefix + " ")) continue;
            return Optional.ofNullable(switch (unit.substring(race.prefix.length() + 1)) {
                case "Spearmen" -> walker(race, Dress.CLOTH, Hat.CAP, Weapon.SPEAR, false);
                case "Swordsmen" -> walker(race, Dress.MAIL, Hat.HELM, Weapon.SWORD, true);
                case "Halberdiers" -> walker(race, Dress.PLATE, Hat.HELM, Weapon.HALBERD, false);
                case "Pikemen" -> walker(race, Dress.PLATE, Hat.HELM, Weapon.PIKE, false);
                case "Bowmen" -> walker(race, Dress.LEATHER, Hat.HOOD, Weapon.BOW, false);
                case "Engineers" -> walker(race, Dress.APRON, Hat.CAP, Weapon.PICK, false);
                case "Shamans" -> walker(race, Dress.HIDE_ROBE, Hat.FEATHERS, Weapon.NATURE, false);
                case "Priests" -> walker(race, Dress.WHITE_ROBE, Hat.MITRE, Weapon.HOLY, false);
                case "Magicians" -> walker(race, Dress.MAGE_ROBE, Hat.WIZARD, Weapon.FIRE, false);
                case "Cavalry" -> cavalry(race, race.horse, Brush.dark(race.horse, 0.5), Wings.NONE, true, Dress.MAIL, Hat.HELM, Weapon.LANCE, true);
                case "Settlers" -> settlers(race);
                default -> null;
            });
        }
        return Optional.empty();
    }
}
