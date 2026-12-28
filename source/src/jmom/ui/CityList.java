package jmom.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import jmom.city.City;
import jmom.core.Journal.Roll;
import jmom.game.Game;

/** Lista miast w postaci kafelków do klikania. Służy oknu początku tury, a później także ekranowi Cities. */
final class CityList extends JPanel implements Scrollable {
    private static final long serialVersionUID = 1L;
    static final int CARD = 92;

    /** Jeden kafelek. waiting: miasto czeka na decyzję; seen: gracz już do niego zajrzał; rolls: rzuty tej tury, może być pusta. */
    record Item(City city, List<Game.News> news, boolean waiting, boolean seen, List<Roll> rolls) {}

    private final transient Game game;

    CityList(Game game, List<Item> items, Consumer<City> open) {
        this.game = game;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        for (Item i : items) {
            add(new Card(i, open));
            add(Box.createVerticalStrut(8));
        }
    }

    private final class Card extends JButton {
        private static final long serialVersionUID = 1L;
        private final transient Item item;

        Card(Item item, Consumer<City> open) {
            this.item = item;
            setName("Kafelek " + item.city.name);
            setToolTipText("Wejdź do miasta");
            setContentAreaFilled(false);
            setBorder(null);
            setRolloverEnabled(true);
            setAlignmentX(LEFT_ALIGNMENT);
            addActionListener(e -> open.accept(item.city));
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(560, CARD);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, CARD);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            Ground.smooth(g);
            int w = getWidth() - 3, h = CARD - 3;
            g.translate(1, 1);
            if (item.seen) g.setComposite(AlphaComposite.SrcOver.derive(0.38f));
            g.setColor(getModel().isRollover() ? Theme.LINE : Theme.RAISED);
            g.fillRoundRect(0, 0, w, h, 8, 8);
            City c = item.city;
            town(g, 8, 7, 104, 75, c.outpost() ? 1 : Math.min(7, 1 + c.size() / 2));
            int left = 124, right = w - 12;
            String size = c.outpost() ? "osada, " + c.houses + " z " + game.config.outpost.cityHouses() + " domków" : c.size() + " tys., " + c.sizeName();
            g.setFont(Theme.BODY.deriveFont(12f));
            int sizeWidth = g.getFontMetrics().stringWidth(size);
            g.setColor(Theme.MUTED);
            g.drawString(size, right - sizeWidth, 22);
            text(g, c.name, Theme.TITLE.deriveFont(16f), Theme.TEXT, left, 23, right - sizeWidth - 12 - left);
            boolean bars = !item.rolls.isEmpty();
            news(g, left, bars ? 40 : 47, right);
            if (bars) {
                int width = (right - left - 24) / 2;
                for (int i = 0; i < Math.min(2, item.rolls.size()); i++) {
                    DiceBar.paint(g, i == 0 ? "Wzrost" : "Spadek", item.rolls.get(i), left + i * (width + 24), 50, width);
                }
            } else {
                text(g, plan(c), Theme.BODY.deriveFont(12.5f), item.waiting ? Theme.GOLD : Theme.MUTED, left, 72, right - left);
            }
            g.setColor(item.waiting || isFocusOwner() ? Theme.GOLD : Theme.LINE);
            g.setStroke(new BasicStroke(item.waiting ? 2f : 1.2f));
            g.drawRoundRect(0, 0, w, h, 8, 8);
            if (item.seen) {
                g.setComposite(AlphaComposite.SrcOver);
                g.setColor(Theme.GOOD);
                g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawPolyline(new int[] {44, 56, 78}, new int[] {46, 58, 32}, 3);
            }
            g.dispose();
        }

        private void news(Graphics2D g, int x, int y, int right) {
            List<Game.News> news = item.news;
            if (news.isEmpty()) {
                String text = item.city.outpost() ? "Bez zmian" : "Nic nowego";
                text(g, text, Theme.BODY.deriveFont(13f), Theme.MUTED, x, y, right - x);
                return;
            }
            for (Game.News n : news) {
                g.setColor(color(n.kind()));
                g.fillOval(x, y - 9, 9, 9);
                text(g, n.text(), Theme.BOLD.deriveFont(13f), Theme.TEXT, x + 16, y, right - x - 16);
                x += 16 + g.getFontMetrics().stringWidth(n.text()) + 18;
                if (x > right - 40) return;
            }
        }

        private String plan(City c) {
            if (c.outpost()) return "Szansa na wzrost: " + game.economy.outpostGrowthChance(c) + "%";
            if (item.waiting) return "Buduje: " + c.project + ". Plan jest pusty, wybierz budowę albo scenariusz";
            if (!c.project.hasCost()) return "Buduje: " + c.project;
            int production = game.report(c).production();
            if (production <= 0) return "Buduje: " + c.project + ", brak produkcji";
            int turns = Math.max(1, (Math.max(0, game.cost(c, c.project) - c.progress) + production - 1) / production);
            return "Buduje: " + c.project + ", " + turns + (turns == 1 ? " tura" : turns % 10 >= 2 && turns % 10 <= 4 && (turns % 100 < 12 || turns % 100 > 14) ? " tury" : " tur");
        }
    }

    private static Color color(Game.NewsKind k) {
        return switch (k) {
            case ROZWOJ -> Theme.GOOD;
            case BUDOWA -> Theme.GOLD;
            case ODDZIAL -> new Color(0x6FB4E8);
            case KLOPOT -> Theme.BAD;
        };
    }

    /** Napis przycięty wielokropkiem do podanej szerokości. */
    private static void text(Graphics2D g, String s, Font font, Color color, int x, int y, int width) {
        g.setFont(font);
        g.setColor(color);
        FontMetrics m = g.getFontMetrics();
        String shown = s;
        for (int n = s.length(); n > 0 && m.stringWidth(shown) > width; n--) shown = s.substring(0, n - 1) + "…";
        g.drawString(shown, x, y);
    }

    /** Obrazek miasta: im większe, tym więcej domów. */
    private static void town(Graphics2D g, int x, int y, int w, int h, int houses) {
        Shape clip = g.getClip();
        g.clip(new Rectangle(x, y, w, h));
        g.setPaint(new GradientPaint(0, y, new Color(0x8FB6D2), 0, y + h, new Color(0xDCE6DE)));
        g.fillRect(x, y, w, h);
        g.setPaint(new GradientPaint(0, y + h / 2f, new Color(0x7C9C52), 0, y + h, new Color(0x4C6A32)));
        g.fillOval(x - w / 5, y + h * 48 / 100, w * 7 / 5, h * 6 / 5);
        double[][] places = {{.5, .86, 1.15}, {.28, .8, .92}, {.73, .8, .98}, {.4, .66, .75}, {.62, .66, .75}, {.16, .68, .7}, {.86, .68, .7}};
        for (int i = houses - 1; i >= 0; i--) {
            Graphics2D d = (Graphics2D) g.create();
            d.translate(x + w * places[i][0], y + h * places[i][1]);
            d.scale(places[i][2], places[i][2]);
            part(d, new Color(0xE2C79A), new int[] {-7, -7, 7, 7}, new int[] {0, -8, -8, 0});
            part(d, new Color(0xB4523A), new int[] {-9, 0, 9}, new int[] {-8, -16, -8});
            part(d, new Color(0x5A3A22), new int[] {-2, -2, 2, 2}, new int[] {0, -5, -5, 0});
            d.dispose();
        }
        g.setClip(clip);
        g.setColor(Theme.FRAME);
        g.setStroke(new BasicStroke(1.4f));
        g.drawRect(x, y, w, h);
    }

    private static void part(Graphics2D g, Color c, int[] x, int[] y) {
        Polygon p = new Polygon(x, y, x.length);
        g.setColor(c);
        g.fill(p);
        g.setColor(new Color(0x2A2119));
        g.setStroke(new BasicStroke(1));
        g.draw(p);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return 24;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return CARD * 3;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
