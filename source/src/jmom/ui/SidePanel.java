package jmom.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import jmom.city.City;
import jmom.city.Project;
import jmom.city.Unit;
import jmom.game.Game;

/** Prawy panel: oddziały do ruszenia, oddziały z rozkazem, rosnące osady, lista kontrolna i koniec tury. */
final class SidePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int MAX_CITIES = 4;
    private static final int MAX_EVENTS_HEIGHT = 130;
    private static final Color OFF = new Color(0x77736A);

    private final transient Game game;
    private final GameScreen screen;
    private final JPanel head = new JPanel(new BorderLayout());
    private final JPanel middle = column();
    private final JPanel bottom = column();

    SidePanel(Game game, GameScreen screen) {
        super(new BorderLayout(0, 8));
        this.game = game;
        this.screen = screen;
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.LINE), Theme.pad(14, 12)));
        setPreferredSize(new Dimension(321, 100));
        add(head, BorderLayout.NORTH);
        JPanel top = new JPanel(new BorderLayout());
        top.add(middle, BorderLayout.NORTH);
        // Przewija się tylko środek, więc lista kontrolna i „Next Turn” są zawsze widoczne.
        JScrollPane scroll = new JScrollPane(top, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    void refresh(Set<Unit> chosen, boolean targeting) {
        for (JPanel p : List.of(head, middle, bottom)) p.removeAll();
        head.add(Theme.label("Tura " + game.turn, Theme.TITLE, Theme.GOLD), BorderLayout.WEST);
        head.add(Theme.label(date(), Theme.BODY, Theme.MUTED), BorderLayout.EAST);

        List<Unit> waiting = game.waiting();
        List<Unit> ordered = game.units.stream().filter(u -> !waiting.contains(u)).toList();
        // Przyciski stoją w tej ramce, w której jest zaznaczony oddział.
        boolean inOrdered = !chosen.isEmpty() && chosen.stream().noneMatch(waiting::contains);
        JPanel free = units(waiting, chosen);
        if (waiting.isEmpty()) free.add(Theme.label("Wszystkie oddziały mają rozkazy.", Theme.BODY, Theme.MUTED));
        if (!chosen.isEmpty() && !inOrdered) buttons(free, chosen, targeting);
        section(middle, "Czekają na rozkaz: " + waiting.size(), free);
        if (!ordered.isEmpty()) {
            JPanel busy = units(ordered, chosen);
            if (inOrdered) buttons(busy, chosen, targeting);
            section(middle, "Z rozkazem: " + ordered.size(), busy);
        }
        outposts();
        checklist(waiting.size());
        revalidate();
        repaint();
    }

    // --- oddziały ---

    private JPanel units(List<Unit> list, Set<Unit> chosen) {
        JPanel p = column();
        for (Unit u : list) {
            boolean on = chosen.contains(u);
            JButton b = row(u.name, state(u), on, () -> { });
            b.addActionListener(e -> screen.pick(u, (e.getModifiers() & (ActionEvent.CTRL_MASK | ActionEvent.SHIFT_MASK)) != 0));
            b.setToolTipText("Ctrl i kliknięcie: dobierz do grupy");
            p.add(b);
            p.add(Box.createVerticalStrut(4));
        }
        return p;
    }

    private String state(Unit u) {
        if (u.target != null) {
            var way = game.path(u.pos, u.target);
            return way == null ? "w drodze" : "w drodze, " + count(way.size(), "pole", "pola", "pól");
        }
        if (u.staying) return "zostaje";
        if (u.moved) return "po ruchu";
        City c = game.cityAt(u.pos);
        return c == null ? "w polu" : c.name;
    }

    private void buttons(JPanel into, Set<Unit> chosen, boolean targeting) {
        JPanel line = new JPanel();
        line.setLayout(new BoxLayout(line, BoxLayout.X_AXIS));
        line.add(Theme.button(targeting ? "Wskaż cel" : "Idź (G)", screen::toggleTargeting));
        line.add(Box.createHorizontalStrut(6));
        line.add(Theme.button("Zostań", screen::stay));
        Unit settlers = chosen.stream().filter(Unit::settlers).findFirst().orElse(null);
        String why = settlers == null ? null : game.economy.settleObstacle(settlers.pos, game::explored);
        if (settlers != null) {
            JButton found = Theme.button("Osada", () -> screen.settle(settlers));
            found.setToolTipText("Załóż tu osadę");
            found.setEnabled(why == null);
            line.add(Box.createHorizontalStrut(6));
            line.add(found);
        }
        into.add(Box.createVerticalStrut(4));
        into.add(Theme.left(line));
        if (why != null) into.add(Theme.wrapped("Tu nie założysz osady: " + why + ".", 250));
    }

    // --- osady ---

    /** Osady na drodze do miasta: ile mają domków, co zmieniła ostatnia tura i jaka jest szansa na wzrost. */
    private void outposts() {
        List<City> list = game.playerCities().stream().filter(City::outpost).toList();
        if (list.isEmpty()) return;
        int full = game.config.outpost.cityHouses();
        JPanel p = column();
        for (City c : list) {
            String change = c.housesChange == null ? "nowa" : c.housesChange == 0 ? "bez zmian" : CityPanel.signed(c.housesChange);
            JButton b = row(c.name, c.houses + " z " + full + ", " + change, false, () -> screen.openCity(c));
            JPanel growth = new JPanel(new BorderLayout(10, 0));
            growth.setOpaque(false);
            growth.add(new Houses(c.houses, full), BorderLayout.CENTER);
            growth.add(Theme.label("szansa " + game.economy.outpostGrowthChance(c) + "%", Theme.BODY.deriveFont(13f), Theme.MUTED), BorderLayout.EAST);
            b.add(growth, BorderLayout.SOUTH);
            fit(b);
            b.setToolTipText("Szansa na wzrost w tej turze. Ryzyko, że osada zmaleje: " + game.config.outpost.shrinkChance() + "%");
            p.add(b);
            p.add(Box.createVerticalStrut(4));
        }
        section(middle, "Osady: " + list.size(), p);
    }

    /** Pasek domków osady: pełne kratki już stoją. */
    private static final class Houses extends JComponent {
        private static final long serialVersionUID = 1L;
        private final int built;
        private final int full;

        Houses(int built, int full) {
            this.built = built;
            this.full = full;
            setPreferredSize(new Dimension(100, 16));
        }

        @Override
        protected void paintComponent(Graphics g) {
            int gap = full <= 20 ? 3 : 0;
            for (int i = 0; i < full; i++) {
                int from = i * (getWidth() + gap) / full, to = (i + 1) * (getWidth() + gap) / full - gap;
                g.setColor(i < built ? Theme.GOLD : Theme.LINE);
                g.fillRect(from, 4, Math.max(1, to - from), 9);
            }
        }
    }

    // --- lista kontrolna ---

    private void checklist(int waiting) {
        List<City> cities = game.playerCities(), idle = game.idleCities();
        int food = game.budget().food();
        int left = (waiting > 0 ? 1 : 0) + (idle.isEmpty() ? 0 : 1) + (food < 0 ? 1 : 0) + (game.offer == null ? 0 : 1);

        JPanel list = column();
        events(list);
        if (game.offer != null) {
            list.add(point("Bohater", "czeka na odpowiedź", false));
            JButton guest = row(game.offer.type.name(), "zobacz", false, screen::openOffer);
            guest.setToolTipText("Bez odpowiedzi odejdzie z końcem tury");
            list.add(guest);
            list.add(Box.createVerticalStrut(4));
        }
        list.add(point("Oddziały", waiting == 0 ? "wszystkie z rozkazem" : waiting + " bez rozkazu", waiting == 0));
        list.add(point("Miasta", idle.isEmpty() ? "sprawdzone" : idle.size() + " nic nie buduje", idle.isEmpty()));
        for (City c : idle.stream().limit(MAX_CITIES).toList()) {
            list.add(row(c.name + ": " + c.project, "otwórz", false, () -> screen.openCity(c)));
            list.add(Box.createVerticalStrut(4));
        }
        if (idle.size() > MAX_CITIES) list.add(Theme.label("i jeszcze " + (idle.size() - MAX_CITIES), Theme.BODY, Theme.MUTED));
        list.add(point("Żywność", food < 0 ? "brakuje " + -food : CityPanel.signed(food) + (game.autoFood ? ", automatycznie" : " na turę"), food >= 0));
        if (food < 0) {
            list.add(row("Zbilansuj żywność", "pokaż plan", false, screen::balanceFood));
            list.add(Box.createVerticalStrut(4));
        }
        list.add(point("Badania", "później", null));
        list.add(point("Czar globalny", "później", null));
        list.add(Box.createVerticalStrut(6));
        long outposts = cities.stream().filter(City::outpost).count();
        list.add(Theme.label("Budują " + cities.stream().filter(c -> !c.outpost() && c.project.hasCost()).count()
                + ", przyrost " + doing(cities, Project.HOUSING) + ", złoto " + doing(cities, Project.TRADE_GOODS)
                + (outposts > 0 ? ", osady " + outposts : ""), Theme.BODY.deriveFont(13f), Theme.MUTED));
        section(bottom, "Aktywna tura", list);

        String rest = left == 0 ? "" : "<br><span style='font-size:9px;color:#EB8570'>"
                + (left == 1 ? "została " : "zostały ") + count(left, "sprawa", "sprawy", "spraw") + "</span>";
        JButton next = Theme.primary("<html><center>Next Turn" + rest + "</center></html>", screen::nextTurn);
        next.setName("Next Turn");
        next.setFont(Theme.TITLE.deriveFont(20f));
        if (left > 0) {
            next.setBackground(Theme.RAISED);
            next.setForeground(Theme.TEXT);
        }
        next.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        next.setPreferredSize(new Dimension(280, 58));
        bottom.add(Theme.left(next));
    }

    /** Co się wydarzyło od poprzedniej tury. Długa lista się przewija, żeby nie wypchnęła reszty panelu. */
    private void events(JPanel into) {
        if (game.messages.isEmpty()) return;
        into.add(Theme.label("Wydarzenia", Theme.BOLD, Theme.TEXT));
        JPanel news = column();
        for (String m : game.messages) {
            news.add(Box.createVerticalStrut(3));
            news.add(Theme.wrapped("• " + m, 245));
        }
        JScrollPane scroll = new JScrollPane(news, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        int height = Math.min(MAX_EVENTS_HEIGHT, news.getPreferredSize().height + 2);
        scroll.setPreferredSize(new Dimension(100, height));
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        into.add(Theme.left(scroll));
        into.add(Box.createVerticalStrut(8));
        into.add(Theme.label("Do sprawdzenia", Theme.BOLD, Theme.TEXT));
        into.add(Box.createVerticalStrut(2));
    }

    private static long doing(List<City> cities, Project p) {
        return cities.stream().filter(c -> !c.outpost() && c.project.equals(p)).count();
    }

    /** Punkt listy; done == null oznacza coś, czego gra jeszcze nie ma. */
    private static JPanel point(String name, String value, Boolean done) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        JLabel left = Theme.label(name, Theme.BODY, done == null ? OFF : Theme.TEXT);
        left.setIcon(new Check(done));
        left.setIconTextGap(10);
        p.add(left, BorderLayout.WEST);
        p.add(Theme.label(value, Theme.BODY.deriveFont(13f), done == null ? OFF : done ? Theme.MUTED : Theme.BAD), BorderLayout.EAST);
        p.setBorder(Theme.pad(4, 0));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return Theme.left(p);
    }

    private record Check(Boolean done) implements Icon {
        @Override
        public int getIconWidth() {
            return 17;
        }

        @Override
        public int getIconHeight() {
            return 17;
        }

        @Override
        public void paintIcon(Component c, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            Ground.smooth(g);
            g.translate(x, y);
            g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(done == null ? Theme.LINE : done ? Theme.GOOD : Theme.BAD);
            g.drawRoundRect(1, 1, 14, 14, 4, 4);
            if (Boolean.TRUE.equals(done)) g.drawPolyline(new int[] {4, 7, 12}, new int[] {8, 12, 5}, 3);
            if (Boolean.FALSE.equals(done)) {
                g.drawLine(8, 4, 8, 8);
                g.drawLine(8, 12, 8, 12);
            }
            g.dispose();
        }
    }

    // --- drobiazgi ---

    /** Wiersz do klikania: nazwa po lewej, stan po prawej. */
    private static JButton row(String name, String value, boolean on, Runnable action) {
        JButton b = Theme.button("", action);
        b.setName(name);
        b.setLayout(new BorderLayout(8, 0));
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(on ? Theme.GOLD : Theme.LINE), Theme.pad(5, 9)));
        if (on) b.setBackground(new Color(0x4A4430));
        b.add(Theme.label(name, on ? Theme.BOLD : Theme.BODY, Theme.TEXT), BorderLayout.CENTER);
        b.add(Theme.label(value, Theme.BODY.deriveFont(13f), on ? Theme.GOLD : Theme.MUTED), BorderLayout.EAST);
        fit(b);
        return Theme.left(b);
    }

    private static void fit(JButton b) {
        int height = b.getLayout().preferredLayoutSize(b).height;
        b.setPreferredSize(new Dimension(100, height));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
    }

    private static void section(JPanel into, String title, JComponent content) {
        into.add(Theme.frame(title, content));
        into.add(Box.createVerticalStrut(10));
    }

    private static JPanel column() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private static String count(int n, String one, String few, String many) {
        boolean teen = n % 100 >= 12 && n % 100 <= 14;
        return n + " " + (n == 1 ? one : n % 10 >= 2 && n % 10 <= 4 && !teen ? few : many);
    }

    /** Jedna tura to miesiąc, pierwsza to styczeń 1400. */
    private String date() {
        String[] months = {"styczeń", "luty", "marzec", "kwiecień", "maj", "czerwiec", "lipiec", "sierpień", "wrzesień", "październik",
            "listopad", "grudzień"};
        return months[(game.turn - 1) % 12] + " " + (1400 + (game.turn - 1) / 12);
    }
}
