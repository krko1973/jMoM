package jmom.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.Scrollable;
import jmom.city.City;
import jmom.city.CityReport;
import jmom.city.Project;
import jmom.game.Game;

/** Karta wybranego miasta: mieszkańcy, dochody, budowa. */
final class CityPanel extends JPanel implements Scrollable {
    private static final long serialVersionUID = 1L;

    private final transient Game game;
    private final transient Runnable changed;

    CityPanel(Game game, Runnable changed) {
        this.game = game;
        this.changed = changed;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(Theme.pad(14, 16));
    }

    void show(City c) {
        removeAll();
        fill(c);
        revalidate();
        repaint();
    }

    private void fill(City c) {
        add(Theme.label(c.name, Theme.TITLE, Theme.GOLD));
        add(Theme.label(c.race.name() + " · " + c.sizeName() + (c.neutral ? " · miasto neutralne" : ""), Theme.BODY, Theme.MUTED));
        add(Box.createVerticalStrut(10));
        if (c.outpost()) {
            add(progress(c.houses, game.config.outpost.cityHouses(), "Domki: " + c.houses + " z " + game.config.outpost.cityHouses()));
            add(Box.createVerticalStrut(8));
            row("Szansa wzrostu", game.economy.outpostGrowthChance(c) + "%", Theme.TEXT);
            row("Szansa kurczenia", game.config.outpost.shrinkChance() + "%", Theme.TEXT);
            return;
        }
        CityReport r = game.report(c);
        row("Mieszkańcy", format(c.persons) + " (" + signed(r.growth()) + ")", r.growth() < 0 ? Theme.BAD : Theme.TEXT);
        row("Maksimum", format(r.maxPopulation() * 1000), Theme.TEXT);
        if (c.neutral) {
            header("Budynki");
            add(wrapped(c.buildings.isEmpty() ? "Brak" : String.join(", ", c.buildings)));
            return;
        }
        header("Praca");
        row("Rolnicy", r.farmers() + " (w tym " + r.subsistenceFarmers() + " na potrzeby miasta)", Theme.TEXT);
        row("Robotnicy", String.valueOf(r.workers()), Theme.TEXT);
        row("Buntownicy", String.valueOf(r.rebels()), r.rebels() > 0 ? Theme.BAD : Theme.TEXT);
        JPanel jobs = line();
        JButton more = Theme.button("+ rolnik", () -> farmers(c, 1));
        more.setEnabled(!game.autoFood && r.workers() > 0);
        JButton less = Theme.button("+ robotnik", () -> farmers(c, -1));
        less.setEnabled(!game.autoFood && r.farmers() > r.subsistenceFarmers());
        jobs.add(more);
        jobs.add(less);
        add(jobs);
        JCheckBox auto = new JCheckBox("Rolników ustawia gra, we wszystkich miastach", game.autoFood);
        auto.setToolTipText("Tylu rolników, ilu trzeba do wyżywienia miast i wojska. Reszta pracuje przy produkcji.");
        auto.setOpaque(false);
        auto.setFont(Theme.BODY);
        auto.setForeground(Theme.TEXT);
        auto.addActionListener(e -> {
            game.autoFood = auto.isSelected();
            game.autoBalance();
            update(c);
        });
        add(Theme.left(auto));

        header("Na turę");
        row("Żywność ponad potrzeby", signed(r.foodSurplus()), r.starving() ? Theme.BAD : Theme.TEXT);
        row("Produkcja", r.production() + " (premia " + r.productionBonus() + "%)", Theme.TEXT);
        row("Złoto", signed(r.netGold()) + " (dochód " + r.goldIncome() + ", utrzymanie " + r.upkeep() + ")", Theme.TEXT);
        row("Moc", String.valueOf(r.power()), Theme.TEXT);
        row("Badania", String.valueOf(r.research()), Theme.TEXT);

        header("Budowa");
        if (c.project.hasCost()) {
            int cost = game.cost(c, c.project), left = cost - c.progress;
            String when = left <= 0 ? "gotowe w następnej turze" : r.production() == 0 ? "brak produkcji"
                    : "tur: " + (left + r.production() - 1) / r.production();
            add(progress(c.progress, cost, c.project + ": " + c.progress + " z " + cost + ", " + when));
        } else {
            add(Theme.label(c.project + (r.tradeGoods() > 0 ? ": +" + r.tradeGoods() + " złota" : ""), Theme.BOLD, Theme.TEXT));
        }
        add(Box.createVerticalStrut(8));
        add(projectChoice(c));
        add(Box.createVerticalStrut(6));
        int price = game.buyPrice(c);
        JButton buy = Theme.button(price < 0 ? "Kup" : "Kup za " + price + " złota", () -> {
            game.buy(c);
            update(c);
        });
        buy.setEnabled(price >= 0 && price <= game.gold);
        JPanel buyLine = line();
        buyLine.add(buy);
        add(buyLine);

        header("Scenariusz budowy");
        JComboBox<City.Scenario> scenario = new JComboBox<>(City.Scenario.values());
        scenario.setSelectedItem(c.scenario);
        scenario.addActionListener(e -> {
            game.setScenario(c, (City.Scenario) scenario.getSelectedItem());
            update(c);
        });
        add(fixed(scenario));

        header("Budynki");
        add(wrapped(String.join(", ", c.buildings)));
        header("Garnizon");
        List<String> units = new ArrayList<>();
        c.garrison.forEach(u -> units.add(u.name + " (" + game.config.levels.get(game.level(u)).name() + ", dośw. " + u.experience + ")"));
        add(wrapped(units.isEmpty() ? "Miasto bez obrony" : String.join(", ", units)));
        add(Box.createVerticalGlue());
    }

    private void farmers(City c, int change) {
        CityReport r = game.report(c);
        c.extraFarmers = Math.max(0, r.farmers() - r.subsistenceFarmers() + change);
        update(c);
    }

    private void update(City c) {
        show(c);
        changed.run();
    }

    private record Choice(Project project, String text) {
        @Override
        public String toString() {
            return text;
        }
    }

    private JComboBox<Choice> projectChoice(City c) {
        JComboBox<Choice> box = new JComboBox<>();
        List<Project> options = new ArrayList<>(List.of(Project.TRADE_GOODS, Project.HOUSING));
        if (game.cannotBuild(c, Project.SETTLERS) == null) options.add(Project.SETTLERS);
        game.planner.available(c).forEach(b -> options.add(Project.of(b)));
        if (!options.contains(c.project)) options.add(c.project);
        for (Project p : options) {
            Choice choice = new Choice(p, p + (p.hasCost() ? "  (" + game.cost(c, p) + ")" : ""));
            box.addItem(choice);
            if (p.equals(c.project)) box.setSelectedItem(choice);
        }
        box.setMaximumRowCount(16);
        box.addActionListener(e -> {
            Project p = ((Choice) box.getSelectedItem()).project;
            if (p.equals(c.project)) return;
            game.choose(c, p);
            update(c);
        });
        return fixed(box);
    }

    // --- drobne elementy ---

    private static <T extends javax.swing.JComponent> T fixed(T c) {
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height + 4));
        return Theme.left(c);
    }

    private static JPanel line() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4)) {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        return Theme.left(p);
    }

    private void header(String text) {
        add(Box.createVerticalStrut(14));
        add(Theme.label(text, Theme.BOLD, Theme.GOLD));
        add(Box.createVerticalStrut(4));
    }

    private void row(String name, String value, Color color) {
        add(Theme.row(name, value, color));
    }

    private static JLabel wrapped(String text) {
        return Theme.wrapped(text, 440);
    }

    private static JPanel progress(int value, int max, String text) {
        JProgressBar bar = new JProgressBar(0, max);
        bar.setValue(Math.min(value, max));
        bar.setBackground(Theme.RAISED);
        bar.setForeground(Theme.GOLD);
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(100, 8));
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 4));
        p.add(Theme.label(text, Theme.BODY, Theme.TEXT));
        p.add(bar);
        p.setPreferredSize(new Dimension(100, 36));
        return fixed(p);
    }

    static String signed(int v) {
        return (v > 0 ? "+" : "") + v;
    }

    private static String format(int v) {
        return v < 1000 ? String.valueOf(v) : v / 1000 + " " + String.format("%03d", v % 1000);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return new Dimension(520, 600);
    }

    @Override
    public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
        return 20;
    }

    @Override
    public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
        return 200;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() != null && getParent().getHeight() > getPreferredSize().height;
    }
}
