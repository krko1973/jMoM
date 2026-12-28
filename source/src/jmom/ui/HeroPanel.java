package jmom.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.JButton;
import javax.swing.JPanel;
import jmom.city.Hero;
import jmom.config.HeroType;
import jmom.config.UnitType;
import jmom.game.Game;
import jmom.ui.figure.Figures;
import jmom.ui.figure.HeroIcons;
import jmom.ui.figure.Portraits;

/** Okno zgłoszenia bohatera (docs/interfejs.md). Rysowane w stałym układzie 980 × 776 i zmniejszane, gdy okno gry jest małe. */
final class HeroPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    static final int W = 980, H = 776;
    private static final int LEFT = 30, RIGHT = 336, TOP = 86, WIDE = W - RIGHT - 34;
    private static final int GAP = 10;
    static final Font STORY = new Font(Font.SERIF, Font.ITALIC, 15);
    static final int STORY_WIDTH = W - 2 * LEFT - 32;
    private static final Color PAPER = new Color(0x26241F);

    private final transient Game game;
    private final transient Hero hero;
    private final transient Supplier<Dimension> space;
    private final JButton hire;
    private final JButton refuse;

    /** space: ile miejsca jest teraz w oknie gry. */
    HeroPanel(Game game, Supplier<Dimension> space, Runnable hire, Runnable refuse) {
        this.game = game;
        this.hero = game.offer;
        this.space = space;
        setName("zgłoszenie bohatera");
        setLayout(null);
        int fee = game.fee(hero);
        boolean enough = fee <= game.gold;
        this.hire = new Choice("Zatrudnij", enough ? fee + " złota" : "brakuje " + (fee - game.gold) + " złota", true, hire);
        this.hire.setEnabled(enough);
        this.refuse = new Choice("Odmów", "może kiedyś wrócić", false, refuse);
        add(this.hire);
        add(this.refuse);
    }

    private double scale() {
        Dimension d = space.get();
        return Math.min(1, Math.min((d.width - 24.0) / W, (d.height - 24.0) / H));
    }

    @Override
    public Dimension getPreferredSize() {
        double k = scale();
        return new Dimension((int) (W * k), (int) (H * k));
    }

    @Override
    public void doLayout() {
        double k = getWidth() / (double) W;
        refuse.setBounds((int) (544 * k), (int) ((H - 82) * k), (int) (190 * k), (int) (58 * k));
        hire.setBounds((int) (750 * k), (int) ((H - 82) * k), (int) (200 * k), (int) (58 * k));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        Ground.smooth(g);
        double k = getWidth() / (double) W;
        g.scale(k, k);
        HeroType t = hero.type;
        int level = game.heroLevel(hero.experience);

        HeroIcons.ribbon(g, W / 2.0, 6, 330, 48);
        String title = "Bohater do wynajęcia: " + game.fee(hero) + " złota";
        g.setFont(serif(24));
        text(g, title, (W - g.getFontMetrics().stringWidth(title)) / 2, 39, serif(24), new Color(0xFFE7A8));

        Portraits.paint(g, t.name(), LEFT, TOP, 270);
        g.setColor(Theme.GOLD);
        g.setStroke(new BasicStroke(3));
        g.drawRect(LEFT, TOP, 270, 310);
        figure(g, t);
        slots(g, t);

        text(g, t.shortName(), RIGHT, TOP + 30, serif(36), Theme.TEXT);
        text(g, t.title(), RIGHT, TOP + 56, serif(19), Theme.GOLD);
        right(g, "Poziom " + (level + 1) + ": " + game.config.heroLevels.get(level).name(), W - 34, TOP + 28, sans(14), Theme.MUTED);
        costs(g, t);
        rule(g, RIGHT, TOP + 104, WIDE);
        values(g, t, game.stats(hero));
        rule(g, RIGHT, TOP + 268, WIDE);
        skills(g);
        story(g, t);
        footer(g);
        g.dispose();
    }

    /** Figurka, jaką bohater będzie miał na mapie. */
    private void figure(Graphics2D g, HeroType t) {
        g.setPaint(new GradientPaint(0, TOP + 326, new Color(0x5C7A44), 0, TOP + 476, new Color(0x456036)));
        g.fillRect(LEFT, TOP + 326, 150, 150);
        g.setColor(Theme.FRAME);
        g.setStroke(new BasicStroke(1.4f));
        g.drawRect(LEFT, TOP + 326, 150, 150);
        Figures.paintMap(g, Figures.hero(t.name()), new Color(game.banner.rgb), LEFT + 4, TOP + 328, 142);
    }

    private static void slots(Graphics2D g, HeroType t) {
        text(g, "Może nosić", LEFT + 166, TOP + 342, sans(13).deriveFont(Font.BOLD), Theme.GOLD);
        boolean mage = t.weapon() == HeroType.Weapon.STAFF;
        String[] name = {switch (t.weapon()) {
            case MELEE -> "broń biała";
            case BOW -> "łuk, broń";
            case STAFF -> "różdżka";
            case ANY -> "broń, różdżka";
        }, mage ? "ozdoba" : "zbroja, tarcza", "ozdoba"};
        String[] icon = {mage ? "staff" : t.weapon() == HeroType.Weapon.BOW ? "bow" : "sword", mage ? "jewel" : "armor", "jewel"};
        for (int i = 0; i < 3; i++) {
            int y = TOP + 352 + i * 42;
            g.setColor(Theme.RAISED);
            g.fillRect(LEFT + 160, y, 36, 36);
            g.setColor(Theme.LINE);
            g.drawRect(LEFT + 160, y, 36, 36);
            HeroIcons.paint(g, icon[i], LEFT + 178, y + 18, icon[i].equals("sword") || icon[i].equals("bow") ? 1.3 : 1);
            fit(g, name[i], LEFT + 202, y + 23, 102, sans(13), Theme.MUTED);
        }
    }

    private void costs(Graphics2D g, HeroType t) {
        int y = TOP + 88;
        text(g, "Ruch", RIGHT, y, sans(15), Theme.TEXT);
        for (int i = 0; i < t.moves(); i++) HeroIcons.paint(g, "boot", RIGHT + 58 + i * 23, y - 6, 1);
        int x = RIGHT + 160, upkeep = hero.upkeep();
        text(g, "Utrzymanie", x, y, sans(15), Theme.TEXT);
        x += 102;
        double end = HeroIcons.tens(g, "coin", upkeep, x - 8, y - 6);
        text(g, upkeep == 0 ? "nic nie bierze" : upkeep + " złota na turę", (int) (upkeep == 0 ? x : end + 6), y, sans(14), Theme.MUTED);
    }

    private static void values(Graphics2D g, HeroType t, Hero.Stats s) {
        String shot = t.shot() == UnitType.Shot.MAGIC ? "magic" : "bow";
        row(g, "Walka wręcz", "sword", s.melee(), 0);
        row(g, "Dystans", shot, s.ranged(), 1);
        row(g, "Obrona", "shield", s.defense(), 2);
        row(g, "Odporność", "resist", s.resist(), 3);
        row(g, "Życie", "heart", s.hits(), 4);
    }

    private static void row(Graphics2D g, String label, String icon, int n, int line) {
        int y = TOP + 128 + line * 30;
        text(g, label, RIGHT, y + 6, sans(15), n == 0 ? Theme.MUTED : Theme.TEXT);
        if (n == 0) {
            text(g, "nie strzela", RIGHT + 150, y + 6, sans(14).deriveFont(Font.ITALIC), Theme.MUTED);
            return;
        }
        // Piątki są lekko odsunięte. Długi rząd się ściska, żeby zmieścił się przed liczbą.
        double width = (n - 1) * 22 + (n - 1) / 5 * 9, k = Math.min(1, 380 / Math.max(1, width));
        for (int i = 0; i < n; i++) HeroIcons.paint(g, icon, RIGHT + 159 + (i * 22 + i / 5 * 9) * k, y, 1);
        right(g, String.valueOf(n), RIGHT + WIDE, y + 7, serif(20), Theme.GOLD);
    }

    /** Do trzech umiejętności stoi jedna pod drugą, większa liczba w dwóch kolumnach. */
    private void skills(Graphics2D g) {
        text(g, "Umiejętności", RIGHT, TOP + 294, sans(15).deriveFont(Font.BOLD), Theme.GOLD);
        List<HeroTexts.Line> lines = HeroTexts.lines(game, hero);
        int columns = lines.size() > 3 ? 2 : 1, rows = Math.max(3, (lines.size() + columns - 1) / columns);
        int width = (WIDE - (columns - 1) * GAP) / columns, step = Math.min(62, 184 / rows), height = step - 5;
        for (int i = 0; i < lines.size(); i++) {
            HeroTexts.Line s = lines.get(i);
            int x = RIGHT + i % columns * (width + GAP), y = TOP + 306 + i / columns * step, middle = y + height / 2;
            g.setColor(Theme.RAISED);
            g.fillRoundRect(x, y, width, height, 6, 6);
            g.setColor(Theme.LINE);
            g.setStroke(new BasicStroke(1));
            g.drawRoundRect(x, y, width, height, 6, 6);
            HeroIcons.paint(g, s.icon(), x + 24, middle, Math.min(1.2, height / 34.0));
            int end = x + width - 10;
            if (s.drawn()) {
                String tag = "wylosowana";
                g.setFont(sans(11));
                int w = g.getFontMetrics().stringWidth(tag);
                g.setColor(new Color(0x4A3E1E));
                g.fillRoundRect(end - w - 10, y + 4, w + 12, 17, 8, 8);
                text(g, tag, end - w - 4, y + 16, sans(11), Theme.GOLD);
                fit(g, s.name(), x + 48, middle - 3, end - w - 18 - x - 48, sans(14).deriveFont(Font.BOLD), Theme.TEXT);
            } else {
                fit(g, s.name(), x + 48, middle - 3, end - x - 48, sans(14).deriveFont(Font.BOLD), Theme.TEXT);
            }
            fit(g, s.text(), x + 48, middle + 14, end - x - 48, sans(13), Theme.MUTED);
        }
    }

    private static void story(Graphics2D g, HeroType t) {
        int y = TOP + 494, w = W - 2 * LEFT;
        g.setColor(PAPER);
        g.fillRoundRect(LEFT, y, w, 96, 6, 6);
        g.setColor(Theme.FRAME);
        g.setStroke(new BasicStroke(1.2f));
        g.drawRoundRect(LEFT, y, w, 96, 6, 6);
        text(g, "Historia", LEFT + 16, y + 23, serif(15), Theme.GOLD);
        String goal = "Cel: " + t.goal();
        g.setFont(sans(13));
        int shown = Math.min(w - 130, g.getFontMetrics().stringWidth(goal));
        fit(g, goal, LEFT + w - 16 - shown, y + 23, w - 130, sans(13), Theme.GOLD);
        int line = y + 46;
        for (String s : wrap(g, t.story(), STORY, STORY_WIDTH)) {
            text(g, s, LEFT + 16, line, STORY, Theme.TEXT);
            line += 20;
        }
    }

    static List<String> wrap(Graphics2D g, String s, Font font, int width) {
        g.setFont(font);
        List<String> out = new ArrayList<>();
        StringBuilder now = new StringBuilder();
        for (String word : s.split(" ")) {
            if (!now.isEmpty() && g.getFontMetrics().stringWidth(now + " " + word) > width) {
                out.add(now.toString());
                now.setLength(0);
            }
            now.append(now.isEmpty() ? "" : " ").append(word);
        }
        out.add(now.toString());
        return out;
    }

    private void footer(Graphics2D g) {
        int y = H - 82, fee = game.fee(hero);
        rule(g, LEFT, y - 14, W - 2 * LEFT);
        text(g, "Masz " + game.gold + " złota" + (fee <= game.gold ? ", po zatrudnieniu zostanie " + (game.gold - fee) : ", to za mało"), LEFT, y + 17, sans(15), Theme.TEXT);
        int income = game.budget().gold(), after = game.goldIncomeWith(hero);
        text(g, "Dochód na turę: teraz " + CityPanel.signed(income) + ", z bohaterem " + CityPanel.signed(after), LEFT, y + 38, sans(14), Theme.MUTED);
        text(g, "Escape: zdecyduję później w tej turze", LEFT, y + 58, sans(12), Theme.MUTED);
    }

    // --- drobiazgi ---

    private static Font sans(int size) {
        return Theme.BODY.deriveFont((float) size);
    }

    private static Font serif(int size) {
        return Theme.TITLE.deriveFont((float) size);
    }

    private static void rule(Graphics2D g, int x, int y, int width) {
        g.setColor(Theme.LINE);
        g.fillRect(x, y, width, 1);
    }

    private static void text(Graphics2D g, String s, int x, int y, Font font, Color color) {
        g.setFont(font);
        g.setColor(color);
        g.drawString(s, x, y);
    }

    private static void right(Graphics2D g, String s, int x, int y, Font font, Color color) {
        g.setFont(font);
        text(g, s, x - g.getFontMetrics().stringWidth(s), y, font, color);
    }

    /** Napis, który w razie potrzeby zmniejsza czcionkę, żeby zmieścić się w podanej szerokości. */
    private static void fit(Graphics2D g, String s, int x, int y, int width, Font font, Color color) {
        Font f = font;
        while (f.getSize2D() > 8 && g.getFontMetrics(f).stringWidth(s) > width) f = f.deriveFont(f.getSize2D() - 0.5f);
        text(g, s, x, y, f, color);
    }

    /** Duży przycisk z drugim wierszem objaśnienia. */
    private static final class Choice extends JButton {
        private static final long serialVersionUID = 1L;
        private final String detail;
        private final boolean main;

        Choice(String text, String detail, boolean main, Runnable action) {
            super(text);
            this.detail = detail;
            this.main = main;
            setBorder(null);
            setContentAreaFilled(false);
            setRolloverEnabled(true);
            addActionListener(e -> action.run());
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            Ground.smooth(g);
            double k = getHeight() / 58.0;
            g.scale(k, k);
            int w = (int) (getWidth() / k) - 2;
            boolean gold = main && isEnabled(), over = getModel().isRollover() && isEnabled();
            g.setPaint(gold ? new GradientPaint(0, 0, new Color(over ? 0xA67C2C : 0x8E6A24), 0, 58, new Color(0x5E4416))
                    : over ? Theme.LINE : Theme.RAISED);
            g.fillRoundRect(1, 1, w - 1, 55, 8, 8);
            g.setColor(gold || isFocusOwner() ? Theme.GOLD : Theme.LINE);
            g.setStroke(new BasicStroke(gold ? 2f : 1.4f));
            g.drawRoundRect(1, 1, w - 1, 55, 8, 8);
            g.setFont(serif(20));
            text(g, getText(), (w - g.getFontMetrics().stringWidth(getText())) / 2, 27, serif(20), isEnabled() ? Theme.TEXT : Theme.MUTED);
            g.setFont(sans(12));
            text(g, detail, (w - g.getFontMetrics().stringWidth(detail)) / 2, 46, sans(12), gold ? new Color(0xF2DDA8) : isEnabled() ? Theme.MUTED : Theme.BAD);
            g.dispose();
        }
    }
}
