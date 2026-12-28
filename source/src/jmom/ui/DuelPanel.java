package jmom.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JEditorPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import jmom.combat.Duel;
import jmom.combat.Duel.Side;
import jmom.combat.Fighter;
import jmom.combat.Series;
import jmom.combat.Setup;
import jmom.config.Ability;
import jmom.config.GameConfig;
import jmom.config.Level;
import jmom.config.UnitType;
import jmom.core.Dice;
import jmom.core.Journal;

/** Okienko „Symulacja pojedynku”: wybór dwóch jednostek i walka tura po turze. Nie zmienia niczego w trwającej grze. */
final class DuelPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    /** Mieści się w najmniejszym oknie gry razem z ramką okienka. */
    private static final Dimension SIZE = new Dimension(1110, 640);
    private static final int SIDE_WIDTH = 290;
    private static final int SERIES = 1000;
    private static final String CREATURES = "Stwory: ";
    static final Color ATTACKER = new Color(0xE8A15C);
    static final Color DEFENDER = new Color(0x7FB2E5);

    private final transient GameConfig config;
    private final SideBox attacker;
    private final SideBox defender;
    private final JCheckBox strikes = new JCheckBox("Obrońca sam atakuje wręcz");
    private final JCheckBox showRolls = new JCheckBox("Pokaż kości");
    private final JLabel state = Theme.label("", Theme.BOLD, Theme.TEXT);
    private final Field field = new Field();
    private final DefaultTableModel turns = new DefaultTableModel(
            new String[] {"Tura", "Odległość", "A figury", "A życie", "A strzały", "O figury", "O życie", "O strzały"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(turns);
    private final JEditorPane log = new JEditorPane("text/html", "");
    private final JButton next = Theme.primary("Następna tura", this::nextTurn);
    private final JButton end = Theme.button("Do końca", this::playToEnd);
    private transient Duel duel;
    /** Numer walki wyznacza wszystkie rzuty kostką, więc ten sam numer daje tę samą walkę. */
    private long number;
    private transient Series series;
    private boolean ready;

    DuelPanel(GameConfig config, Runnable close) {
        super(new BorderLayout(14, 10));
        this.config = config;
        setName("pojedynek");
        setPreferredSize(new Dimension(SIZE.width + 66, SIZE.height + 50));
        attacker = new SideBox("Atakujący", "atakujący", ATTACKER, "High Men", "High Men Cavalry");
        defender = new SideBox("Obrońca", "obrońca", DEFENDER, "Orcs", "Orc Swordsmen");

        JPanel top = new JPanel(new BorderLayout());
        top.add(Theme.label("Symulacja pojedynku", Theme.TITLE, Theme.GOLD), BorderLayout.WEST);
        state.setHorizontalAlignment(JLabel.CENTER);
        top.add(state, BorderLayout.CENTER);
        top.add(Theme.button("Zamknij", close), BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
        add(attacker, BorderLayout.WEST);
        add(defender, BorderLayout.EAST);

        table.setName("przebieg");
        table.getTableHeader().setToolTipText("A: atakujący, O: obrońca");
        table.setRowHeight(20);
        table.setFocusable(false);
        table.setRowSelectionAllowed(false);
        DefaultTableCellRenderer centre = new DefaultTableCellRenderer();
        centre.setHorizontalAlignment(JLabel.CENTER);
        table.setDefaultRenderer(Object.class, centre);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(Theme.BODY.deriveFont(12f));
        JScrollPane history = new JScrollPane(table);
        history.setColumnHeaderView(table.getTableHeader());
        history.setPreferredSize(new Dimension(100, 126));
        log.setName("dziennik");
        log.setEditable(false);
        log.setBackground(Theme.BACK);
        log.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, true);
        log.setFont(Theme.BODY);
        log.setForeground(Theme.TEXT);
        JScrollPane text = new JScrollPane(log);
        text.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        JPanel upper = new JPanel(new BorderLayout(0, 8));
        upper.add(field, BorderLayout.NORTH);
        upper.add(history, BorderLayout.CENTER);
        JPanel middle = new JPanel(new BorderLayout(0, 8));
        middle.add(upper, BorderLayout.NORTH);
        middle.add(text, BorderLayout.CENTER);
        add(middle, BorderLayout.CENTER);

        strikes.setSelected(config.combat.defenderStrikes());
        strikes.setToolTipText("Włączone: obrońca w swoim ruchu uderza z sąsiedniego pola. Wyłączone: tylko strzela i kontratakuje.");
        strikes.addActionListener(e -> restart());
        showRolls.addActionListener(e -> writeLog());
        JPanel options = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        options.add(strikes);
        options.add(showRolls);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(Theme.button("Seria " + SERIES + " walk", this::runSeries));
        buttons.add(Theme.button("Powtórz te same rzuty", this::restart));
        buttons.add(Theme.button("Nowe rzuty", this::newFight));
        buttons.add(end);
        buttons.add(next);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(options, BorderLayout.WEST);
        bottom.add(buttons, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
        ready = true;
        newFight();
    }

    // --- przebieg ---

    private void newFight() {
        number = ThreadLocalRandom.current().nextInt(1, 1_000_000);
        restart();
    }

    /** Ta sama walka od początku. */
    private void restart() {
        if (!ready) return;
        series = null;
        duel = new Duel(config.combat, attacker.setup(), defender.setup(), strikes.isSelected(), new Dice(number, new Journal()));
        refresh();
    }

    private void nextTurn() {
        duel.nextTurn();
        refresh();
    }

    private void playToEnd() {
        duel.playToEnd();
        refresh();
    }

    private void runSeries() {
        series = Series.run(config.combat, attacker.setup(), defender.setup(), strikes.isSelected(), SERIES, number);
        writeLog();
    }

    private void refresh() {
        boolean over = duel.outcome() != null;
        next.setEnabled(!over);
        end.setEnabled(!over);
        String count = duel.turn() == 0 ? "Przed walką" : "Tura " + duel.turn() + " z " + config.combat.turnLimit();
        state.setText(over ? count + ".  " + duel.outcome().label : count);
        state.setForeground(over ? Theme.GOLD : Theme.TEXT);
        attacker.show(duel.attacker);
        defender.show(duel.defender);
        field.repaint();
        turns.setRowCount(0);
        for (var s : duel.history()) {
            turns.addRow(new Object[] {s.turn() == 0 ? "start" : s.turn(), s.distance(), s.attacker().figures(), s.attacker().health(),
                duel.attacker.type.shot() == null ? "–" : s.attacker().ammo(), s.defender().figures(), s.defender().health(),
                duel.defender.type.shot() == null ? "–" : s.defender().ammo()});
        }
        writeLog();
        javax.swing.SwingUtilities.invokeLater(() -> table.scrollRectToVisible(table.getCellRect(turns.getRowCount() - 1, 0, true)));
    }

    /** Najnowsza tura jest na górze, żeby nie trzeba było przewijać. */
    private void writeLog() {
        StringBuilder html = new StringBuilder("<html><body style='margin:6px'>");
        if (series != null) html.append(describe(series));
        if (duel.turn() == 0) {
            html.append("<p style='color:").append(hex(Theme.MUTED)).append("'>Wybierz jednostki i naciśnij „Następna tura”. Stoją ")
                    .append(duel.distance()).append(" pól od siebie, atakujący musi podejść albo strzela.</p>");
        }
        for (int turn = duel.turn(); turn > 0; turn--) {
            html.append("<p style='margin-top:8px;margin-bottom:0;color:").append(hex(Theme.GOLD)).append("'><b>Tura ").append(turn).append("</b></p>");
            for (var e : duel.events()) {
                if (e.turn() != turn) continue;
                boolean attacks = e.actor() == Side.ATTACKER;
                html.append("<p style='margin-top:3px;margin-bottom:0'><font color='").append(hex(attacks ? ATTACKER : DEFENDER)).append("'><b>").append(attacks ? "Atakujący" : "Obrońca")
                        .append(", ").append(e.step().label.toLowerCase(Locale.ROOT)).append(":</b></font> ").append(e.text()).append("</p>");
                if (showRolls.isSelected()) {
                    for (String r : e.rolls()) html.append("<p style='margin-left:16px;margin-top:0;margin-bottom:0;color:").append(hex(Theme.MUTED)).append("'>").append(r).append("</p>");
                }
            }
        }
        html.append("<p style='margin-top:8px;color:").append(hex(Theme.MUTED)).append("'>Walka nr ").append(number).append("</p></body></html>");
        log.setText(html.toString());
        log.setCaretPosition(0);
    }

    private static String describe(Series s) {
        return String.format(Locale.ROOT, "<p><b>Seria %d walk:</b> wygrywa atakujący %s, obrońca %s, remis %s, giną obie strony %s. "
                + "Średnio tur: %.1f. Średnio zostaje życia: atakującemu %.0f%%, obrońcy %.0f%%.</p>", s.fights(), share(s.attackerWins(), s), share(s.defenderWins(), s),
                share(s.draws(), s), share(s.bothDead(), s), s.turns(), s.attackerHealth(), s.defenderHealth());
    }

    private static String share(int count, Series s) {
        return String.format(Locale.ROOT, "%.1f%%", 100.0 * count / s.fights());
    }

    private static String hex(Color c) {
        return String.format("#%06x", c.getRGB() & 0xFFFFFF);
    }

    // --- wybór i parametry jednej strony ---

    private final class SideBox extends JPanel {
        private static final long serialVersionUID = 1L;
        private final JComboBox<String> group = new JComboBox<>();
        private final JComboBox<String> unit = new JComboBox<>();
        private final JComboBox<String> level = new JComboBox<>();
        private final JCheckBox haste = new JCheckBox("Haste");
        private final JPanel parameters = new JPanel(new GridLayout(0, 1, 0, 3));
        private final JLabel abilities = new JLabel();
        private boolean filling;

        SideBox(String title, String name, Color color, String race, String chosen) {
            super(new BorderLayout(0, 8));
            setPreferredSize(new Dimension(SIDE_WIDTH, 100));
            config.races.keySet().forEach(group::addItem);
            config.units.values().stream().filter(UnitType::fantastic).map(UnitType::realm).distinct().forEach(r -> group.addItem(CREATURES + r));
            config.levels.forEach(l -> level.addItem(l.name()));
            group.setName(name + " rasa");
            unit.setName(name + " jednostka");
            level.setName(name + " poziom");
            haste.setName(name + " Haste");
            haste.setToolTipText("Podwójny ruch, dwa strzały i dwa ciosy, także w kontrataku");
            unit.setMaximumRowCount(16);
            group.setMaximumRowCount(20);
            group.setSelectedItem(race);
            fill();
            unit.setSelectedItem(chosen);
            group.addActionListener(e -> {
                fill();
                restart();
            });
            unit.addActionListener(e -> {
                if (!filling) restart();
            });
            level.addActionListener(e -> restart());
            haste.addActionListener(e -> restart());

            JPanel last = new JPanel(new BorderLayout(8, 0));
            last.add(level, BorderLayout.CENTER);
            last.add(haste, BorderLayout.EAST);
            JPanel choice = new JPanel(new GridLayout(0, 1, 0, 6));
            choice.add(Theme.label(title, Theme.BOLD.deriveFont(16f), color));
            choice.add(group);
            choice.add(unit);
            choice.add(last);
            add(choice, BorderLayout.NORTH);
            JPanel body = new JPanel(new BorderLayout(0, 8));
            body.add(parameters, BorderLayout.NORTH);
            body.add(abilities, BorderLayout.CENTER);
            JPanel upper = new JPanel(new BorderLayout());
            upper.add(body, BorderLayout.NORTH);
            JScrollPane scroll = new JScrollPane(upper, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            add(scroll, BorderLayout.CENTER);
        }

        private void fill() {
            filling = true;
            unit.removeAllItems();
            String g = (String) group.getSelectedItem();
            for (UnitType u : config.units.values()) {
                if (g.startsWith(CREATURES) ? g.substring(CREATURES.length()).equals(u.realm()) : u.races().contains(g)) unit.addItem(u.name());
            }
            filling = false;
        }

        Setup setup() {
            Level wanted = config.levels.get(level.getSelectedIndex());
            return Setup.of(config, config.units.get((String) unit.getSelectedItem()), wanted, haste.isSelected());
        }

        void show(Fighter f) {
            level.setEnabled(!f.type.fantastic());
            parameters.removeAll();
            boolean hurt = f.health() < f.fullHealth();
            add("Poziom", f.level.name(), false);
            add("Figury", f.figures() + " z " + f.type.figures(), f.figures() < f.type.figures());
            add("Życie", f.health() + " z " + f.fullHealth() + (f.figureHits() > 1 ? "  (figura " + f.topHits() + " z " + f.figureHits() + ")" : ""), hurt);
            add("Atak wręcz", f.melee() == 0 ? "–" : f.melee() + ", trafia " + f.hit() + "%", false);
            if (f.type.shot() != null) {
                add("Strzał: " + f.type.shot().label, f.ranged() + ", zostało " + f.ammo() + " z " + f.type.ammo(), f.ammo() < f.type.ammo());
            }
            if (f.thrown() > 0) add("Rzut", String.valueOf(f.thrown()), false);
            if (f.fireBreath() > 0) add("Zionięcie ogniem", String.valueOf(f.fireBreath()), false);
            if (f.lightningBreath() > 0) add("Zionięcie błyskawicą", String.valueOf(f.lightningBreath()), false);
            add("Obrona", f.defense() + ", blokuje " + f.block() + "%", false);
            add("Odporność", String.valueOf(f.resist()), false);
            add("Ruch", number(f.movesLeft()) + " z " + number(f.fullMoves()) + (f.type.flies() ? ", lata" : ""), false);
            StringBuilder text = new StringBuilder("<html><div style='width:" + (SIDE_WIDTH - 30) * 3 / 4 + "px'>");
            List<String> idle = new ArrayList<>();
            f.type.abilities().forEach((a, v) -> {
                String label = a.label + (a.valued ? " " + v : "");
                if (a.effect == null) idle.add(label);
                else text.append("<b>").append(label).append("</b>: ").append(a.effect).append("<br>");
            });
            if (!idle.isEmpty()) {
                text.append("<font color='").append(hex(Theme.MUTED)).append("'>Bez wpływu na symulację: ").append(String.join(", ", idle)).append("</font>");
            }
            abilities.setFont(Theme.BODY.deriveFont(12f));
            abilities.setText(text.append("</div></html>").toString());
            parameters.revalidate();
            parameters.repaint();
        }

        private void add(String name, String value, boolean changed) {
            parameters.add(Theme.row(name, value, changed ? Theme.BAD : Theme.TEXT));
        }

        /** Połówki punktu ruchu na zwykły zapis. */
        private static String number(int halves) {
            return halves % 2 == 0 ? String.valueOf(halves / 2) : halves / 2 + ".5";
        }
    }

    // --- pole walki ---

    /** Pasek pól między jednostkami, z oddziałami naprzeciw siebie. Stwory nie mają jeszcze figurek, więc zostają kółkami. */
    private final class Field extends JPanel {
        private static final long serialVersionUID = 1L;

        Field() {
            setPreferredSize(new Dimension(400, 98));
        }

        @Override
        protected void paintComponent(java.awt.Graphics graphics) {
            super.paintComponent(graphics);
            if (duel == null) return;
            var g = (java.awt.Graphics2D) graphics.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            int tiles = config.combat.distance() + 1, w = Math.min(90, getWidth() / tiles), h = getHeight() - 2, x0 = (getWidth() - w * tiles) / 2;
            for (int i = 0; i < tiles; i++) {
                g.setColor(i % 2 == 0 ? new Color(0x2F3A2A) : new Color(0x34402E));
                g.fillRect(x0 + i * w, 1, w - 2, h);
            }
            figures(g, duel.defender, DEFENDER, x0 + (tiles - 1) * w, w, h);
            figures(g, duel.attacker, ATTACKER, x0 + (tiles - 1 - duel.distance()) * w, w, h);
            g.dispose();
        }

        private void figures(java.awt.Graphics2D g, Fighter f, Color color, int x, int w, int h) {
            if (jmom.ui.figure.Figures.has(f.type)) {
                jmom.ui.figure.Figures.paintUnit(g, f.type, color, f.figures(), new java.awt.Rectangle(x, 1, w - 2, h), f == duel.defender);
                return;
            }
            int columns = 3, rows = (f.type.figures() + columns - 1) / columns, size = Math.min(16, (h - 8) / rows - 3);
            int left = x + (w - 2 - columns * (size + 4)) / 2 + 2, top = 1 + (h - rows * (size + 3)) / 2;
            for (int i = 0; i < f.type.figures(); i++) {
                int px = left + i % columns * (size + 4), py = top + i / columns * (size + 3);
                g.setColor(color);
                if (i < f.figures()) g.fillOval(px, py, size, size);
                else g.drawOval(px, py, size - 1, size - 1);
            }
        }
    }
}
