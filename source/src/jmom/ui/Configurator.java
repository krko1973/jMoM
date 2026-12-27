package jmom.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import jmom.config.GameConfig;
import jmom.config.Magic;
import jmom.config.Plane;
import jmom.config.Race;
import jmom.config.Retort;
import jmom.config.Wizard;
import jmom.config.WizardBuilder;
import jmom.game.NewGame;
import jmom.world.WorldMap;

/** Nowa gra w krokach oryginału: świat, czarodziej, księgi i zdolności (tylko własny), rasa i kolor. */
final class Configurator {
    private static final int WIDTH = 1080;
    /** Wysokość treści kroku. Razem z nagłówkiem i przyciskami mieści się w najmniejszym oknie. */
    private static final int HEIGHT = 520;
    private static final Color CHOSEN = new Color(0x4A4430);
    private static final List<String> STEPS = List.of("Świat", "Czarodziej", "Księgi i zdolności", "Rasa i kolor");

    private final Shell shell;
    private final GameConfig config;
    private final WorldMap background;
    private final Runnable cancel;
    private final Consumer<NewGame> start;

    private String difficulty = "Normal";
    private String land = "Large";
    private String magic = "Normal";
    /** Gotowy czarodziej albo null, gdy gracz jeszcze nie wybrał lub składa własnego. */
    private Wizard ready;
    private boolean custom;
    private final WizardBuilder builder;
    private Race race;
    private NewGame.Banner banner = NewGame.Banner.YELLOW;
    private String name = "";

    Configurator(Shell shell, GameConfig config, WorldMap background, Runnable cancel, Consumer<NewGame> start) {
        this.shell = shell;
        this.config = config;
        this.background = background;
        this.cancel = cancel;
        this.start = start;
        builder = new WizardBuilder(config);
    }

    void open() {
        world();
    }

    private Wizard wizard() {
        return custom ? builder.build("Czarodziej") : ready;
    }

    // --- krok 1: świat ---

    private void world() {
        JPanel page = column();
        JPanel modes = new JPanel(new GridLayout(1, 2, 12, 0));
        modes.add(card("Samotna wyspa", "Bez czarodziejów AI, mapa " + config.world.width() + " × " + config.world.height(), true, () -> { }));
        modes.add(card("Z czarodziejami AI", "Jeszcze niedostępne", false, null));
        page.add(Theme.frame("Tryb gry", modes));
        page.add(Box.createVerticalStrut(14));

        JPanel options = column();
        options.add(option("Trudność", NewGame.DIFFICULTIES, difficulty, v -> difficulty = v));
        options.add(option("Przeciwnicy", List.of("1", "2", "3", "4"), "", null));
        options.add(option("Wielkość lądu", NewGame.LANDS, land, v -> land = v));
        options.add(option("Magia", NewGame.MAGICS, magic, v -> magic = v));
        page.add(Theme.frame("Ustawienia świata", options));
        page.add(Box.createVerticalStrut(14));
        page.add(Theme.wrapped("Wielkość lądu zmienia rozmiar wyspy na tej samej mapie. Trudność i magię gra na razie tylko zapamiętuje: "
                + "zaczną działać razem z walką i węzłami. Na samotnej wyspie nie ma przeciwników.", WIDTH - 60));
        page.add(Box.createVerticalStrut(8));
        page.add(Theme.wrapped("Świat, Arcanus albo Myrror, zależy od czarodzieja: Myrror daje zdolność Myrran, jak w oryginale.", WIDTH - 60));
        show(0, page, cancel, "Dalej", this::wizards, true);
    }

    private JPanel option(String title, List<String> values, String chosen, Consumer<String> pick) {
        JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JLabel label = Theme.label(title, Theme.BODY.deriveFont(16f), pick == null ? Theme.MUTED : Theme.TEXT);
        label.setPreferredSize(new Dimension(170, 30));
        line.add(label);
        for (String v : values) {
            JButton b = Theme.button(v, () -> {
                pick.accept(v);
                world();
            });
            b.setPreferredSize(new Dimension(130, 34));
            b.setEnabled(pick != null);
            mark(b, v.equals(chosen));
            line.add(b);
        }
        return Theme.left(line);
    }

    // --- krok 2: czarodziej ---

    private void wizards() {
        JPanel grid = new JPanel(new GridLayout(0, 5, 10, 10));
        for (Wizard w : config.wizards.values()) {
            boolean on = !custom && w.equals(ready);
            JButton b = card(w.name(), w.retorts().isEmpty() ? "bez zdolności" : String.join(", ", w.retorts()), on, () -> {
                custom = false;
                ready = w;
                wizards();
            });
            b.add(Box.createVerticalStrut(8));
            b.add(Theme.left(new JLabel(new Books(w.books()))));
            for (Magic m : Magic.values()) {
                if (w.books().containsKey(m)) b.add(Theme.label(m.label + " " + w.books().get(m), Theme.BODY.deriveFont(13f), color(m)));
            }
            grid.add(b);
        }
        JButton own = card("Własny", "Sam wybierasz księgi\ni zdolności, do wydania\n" + config.start.picks() + " punktów", custom, () -> {
            custom = true;
            wizards();
        });
        grid.add(own);
        JPanel page = new JPanel(new BorderLayout());
        page.add(grid, BorderLayout.CENTER);
        show(1, page, this::world, "Dalej", custom ? this::skills : this::races, custom || ready != null);
    }

    // --- krok 3: księgi i zdolności ---

    private void skills() {
        JPanel page = new JPanel(new BorderLayout(14, 10));
        JPanel shelves = column();
        for (Magic m : Magic.values()) shelves.add(shelf(m));
        page.add(Theme.frame("Księgi magii", top(shelves)), BorderLayout.CENTER);

        JLabel hint = Theme.wrapped("Najedź na zdolność, żeby zobaczyć jej opis.", 520);
        // Kolumny jak w oryginale: najpierw w dół, potem w prawo.
        List<Retort> all = List.copyOf(config.retorts.values());
        int rows = (all.size() + 2) / 3;
        JPanel grid = new JPanel(new GridLayout(rows, 3, 8, 8));
        for (int i = 0; i < rows * 3; i++) {
            int index = i / 3 + i % 3 * rows;
            grid.add(index < all.size() ? retort(all.get(index), hint) : new JPanel());
        }
        JPanel right = column();
        right.add(Theme.left(grid));
        right.add(Box.createVerticalStrut(12));
        hint.setPreferredSize(new Dimension(520, 60));
        right.add(hint);
        page.add(Theme.frame("Zdolności", top(right)), BorderLayout.EAST);

        int left = builder.left();
        JPanel state = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        state.add(Theme.label("Punkty do wydania: " + left, Theme.TITLE.deriveFont(20f), left == 0 ? Theme.GOOD : Theme.GOLD));
        state.add(Box.createHorizontalStrut(40));
        boolean myrror = builder.has(Retort.MYRRAN);
        state.add(Theme.label("Start: " + (myrror ? "Myrror" : "Arcanus"), Theme.TITLE.deriveFont(20f), Theme.TEXT));
        page.add(state, BorderLayout.SOUTH);
        show(2, page, this::wizards, left == 0 ? "Dalej" : "Wydaj wszystkie punkty", this::races, left == 0);
    }

    private JPanel shelf(Magic m) {
        JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 14));
        JLabel title = Theme.label(m.label, Theme.TITLE.deriveFont(20f), color(m));
        title.setPreferredSize(new Dimension(90, 30));
        line.add(title);
        JButton less = Theme.button("−", () -> {
            builder.remove(m);
            skills();
        });
        less.setName(m.label + " −");
        less.setEnabled(builder.books(m) > 0);
        JButton more = Theme.button("+", () -> {
            builder.add(m);
            skills();
        });
        more.setName(m.label + " +");
        String why = builder.cannotAdd(m);
        more.setEnabled(why == null);
        more.setToolTipText(why);
        line.add(less);
        line.add(more);
        line.add(Theme.label(String.valueOf(builder.books(m)), Theme.BOLD.deriveFont(16f), Theme.TEXT));
        line.add(new JLabel(new Books(Map.of(m, builder.books(m)))));
        return Theme.left(line);
    }

    private JButton retort(Retort r, JLabel hint) {
        boolean on = builder.has(r.name());
        String why = on ? null : builder.cannotTake(r);
        JButton b = Theme.button(r.name() + "  " + r.cost(), () -> {
            builder.toggle(r);
            skills();
        });
        b.setName(r.name());
        b.setPreferredSize(new Dimension(170, 36));
        b.setEnabled(why == null);
        mark(b, on);
        String text = r.name() + ", koszt " + r.cost() + ": " + r.text() + "." + (why == null ? "" : " " + why + ".")
                + (r.works() ? "" : " W jMoM jeszcze nie działa.");
        // Nasłuch myszy działa też na nieaktywnym przycisku, więc widać, czego brakuje.
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hint.setText(Theme.wrapped(text, 520).getText());
            }
        });
        return b;
    }

    // --- krok 4: rasa i kolor ---

    private void races() {
        Wizard w = wizard();
        boolean myrran = w.has(Retort.MYRRAN);
        if (race != null && race.plane() == Plane.MYRROR && !myrran) race = null;

        JPanel page = column();
        page.add(Theme.frame("Rasy Arcanusa", raceGrid(Plane.ARCANUS, true)));
        page.add(Box.createVerticalStrut(8));
        page.add(Theme.frame(myrran ? "Rasy Myrroru" : "Rasy Myrroru: tylko dla czarodzieja ze zdolnością Myrran", raceGrid(Plane.MYRROR, myrran)));
        page.add(Box.createVerticalStrut(8));

        JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JTextField field = new JTextField(name.isEmpty() ? w.name() : name, 14);
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), Theme.pad(5, 8)));
        line.add(Theme.label("Imię", Theme.BODY, Theme.MUTED));
        line.add(field);
        line.add(Box.createHorizontalStrut(24));
        line.add(Theme.label("Kolor", Theme.BODY, Theme.MUTED));
        Runnable keep = () -> name = field.getText().strip().equals(w.name()) ? "" : field.getText().strip();
        for (NewGame.Banner c : NewGame.Banner.values()) {
            JButton b = Theme.button(c.label, () -> {
                keep.run();
                banner = c;
                races();
            });
            b.setIcon(new Swatch(new Color(c.rgb)));
            mark(b, c == banner);
            line.add(b);
        }
        page.add(Theme.frame("Czarodziej: " + w.name() + ", start na świecie " + w.plane().label, line));
        beforeRedraw = keep;
        show(3, page, () -> {
            keep.run();
            if (custom) skills();
            else wizards();
        }, race == null ? "Wybierz rasę" : "Rozpocznij grę", () -> {
            keep.run();
            start.accept(new NewGame(name.isEmpty() ? w : w.named(name), race, banner, difficulty, land, magic));
        }, race != null);
    }

    /** Zapamiętuje wpisane imię, zanim ekran rasy narysuje się od nowa. */
    private Runnable beforeRedraw = () -> { };

    private JPanel raceGrid(Plane p, boolean allowed) {
        JPanel grid = new JPanel(new GridLayout(0, 3, 10, 6));
        for (Race r : config.races.values()) {
            if (r.plane() != p) continue;
            grid.add(card(r.name(), describe(r), r.equals(race), !allowed ? null : () -> {
                beforeRedraw.run();
                race = r;
                races();
            }));
        }
        return grid;
    }

    /** Praca i przyrost, a po nich cechy szczególne. */
    private static String describe(Race r) {
        String work = String.join(" · ", "Rolnik " + r.foodPerFarmer(), "Robotnik " + r.productionPerWorker(),
                "Przyrost " + (r.growth() == 0 ? "0" : CityPanel.signed(r.growth() * 10)));
        List<String> all = new ArrayList<>();
        if (r.powerPerThousand() > 0) all.add("Moc " + String.valueOf(r.powerPerThousand()).replace(".0", "").replace('.', ','));
        if (r.mineralMultiplier() > 1) all.add("Minerały ×" + r.mineralMultiplier());
        if (r.taxMultiplier() > 1) all.add("Podatki ×" + r.taxMultiplier());
        if (r.tradeBonus() > 0) all.add("Handel +" + r.tradeBonus() + "%");
        if (all.isEmpty()) return work;
        // Ras Myrroru jest mniej, więc starcza miejsca na drugą linijkę.
        return work + (r.plane() == Plane.MYRROR ? "\n" : " · ") + String.join(" · ", all);
    }

    // --- wspólne ---

    private void show(int step, JComponent content, Runnable back, String nextText, Runnable next, boolean ready) {
        JPanel box = new JPanel(new BorderLayout(0, 14));
        box.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.LINE), Theme.pad(18, 28)));
        JPanel head = new JPanel(new BorderLayout());
        head.add(Theme.label("Nowa gra", Theme.TITLE.deriveFont(28f), Theme.GOLD), BorderLayout.WEST);
        JPanel path = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 8));
        for (int i = 0; i < STEPS.size(); i++) {
            // Gotowy czarodziej ma już księgi i zdolności, więc ten krok go omija.
            boolean skipped = i == 2 && !custom;
            path.add(Theme.label((i + 1) + ". " + STEPS.get(i), i == step ? Theme.BOLD : Theme.BODY,
                    i == step ? Theme.GOLD : skipped ? Theme.LINE : Theme.MUTED));
        }
        head.add(path, BorderLayout.EAST);
        box.add(head, BorderLayout.NORTH);

        JPanel area = top(content);
        area.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        box.add(area, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(Theme.button("Wstecz", back), BorderLayout.WEST);
        JButton go = Theme.primary(nextText, next);
        go.setEnabled(ready);
        if (!ready) go.setBackground(Theme.RAISED);
        bottom.add(go, BorderLayout.EAST);
        box.add(bottom, BorderLayout.SOUTH);

        Wizard w = wizard();
        JPanel screen = new Backdrop(background, step >= 1 && w != null ? w.plane() : Plane.ARCANUS, 130, new GridBagLayout());
        screen.add(box);
        shell.show(screen, back);
    }

    private static JPanel top(JComponent content) {
        JPanel p = new JPanel(new BorderLayout());
        p.add(content, BorderLayout.NORTH);
        return p;
    }

    private static JPanel column() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private static void mark(JButton b, boolean on) {
        b.setFocusPainted(false);
        if (!on) return;
        b.setBackground(CHOSEN);
        b.setForeground(Theme.GOLD);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.GOLD), Theme.pad(6, 12)));
    }

    /** Karta do wyboru; action == null oznacza niedostępną. */
    private static JButton card(String title, String text, boolean chosen, Runnable action) {
        JButton b = new JButton() {
            private static final long serialVersionUID = 1L;

            @Override
            public Dimension getPreferredSize() {
                return getLayout().preferredLayoutSize(this);
            }
        };
        b.setLayout(new BoxLayout(b, BoxLayout.Y_AXIS));
        b.setName(title);
        b.setEnabled(action != null);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(chosen ? Theme.GOLD : Theme.LINE, 2), Theme.pad(5, 12)));
        Color back = chosen ? CHOSEN : Theme.RAISED;
        b.setBackground(back);
        b.add(Theme.label(title, Theme.TITLE.deriveFont(18f), action == null ? new Color(0x77736A) : chosen ? Theme.GOLD : Theme.TEXT));
        for (String line : text.split("\n")) b.add(Theme.label(line, Theme.BODY.deriveFont(12f), action == null ? new Color(0x77736A) : Theme.MUTED));
        if (action != null) {
            b.addActionListener(e -> action.run());
            b.addChangeListener(e -> b.setBackground(b.getModel().isRollover() ? CHOSEN : back));
        }
        return b;
    }

    private static Color color(Magic m) {
        return new Color(switch (m) {
            case LIFE -> 0xF2EFE6;
            case DEATH -> 0xB98BE0;
            case CHAOS -> 0xEF6A5A;
            case NATURE -> 0x6CC46A;
            case SORCERY -> 0x6AA6F0;
        });
    }

    /** Grzbiety ksiąg na półce, w kolorach magii. */
    private record Books(Map<Magic, Integer> books) implements Icon {
        @Override
        public int getIconWidth() {
            return 13 * Math.max(1, books.values().stream().mapToInt(Integer::intValue).sum());
        }

        @Override
        public int getIconHeight() {
            return 26;
        }

        @Override
        public void paintIcon(Component c, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            Ground.smooth(g);
            g.translate(x, y);
            for (Magic m : Magic.values()) {
                for (int i = 0; i < books.getOrDefault(m, 0); i++) {
                    int lower = i % 3 == 1 ? 3 : 0;
                    g.setColor(color(m).darker());
                    g.fillRoundRect(0, lower, 11, 26 - lower, 3, 3);
                    g.setColor(color(m));
                    g.fillRect(2, lower + 4, 7, 2);
                    g.fillRect(2, 20, 7, 2);
                    g.translate(13, 0);
                }
            }
            g.dispose();
        }
    }

    private record Swatch(Color color) implements Icon {
        @Override
        public int getIconWidth() {
            return 14;
        }

        @Override
        public int getIconHeight() {
            return 14;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            g.setColor(color);
            g.fillRect(x, y, 14, 14);
        }
    }
}
