package jmom.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import jmom.city.City;
import jmom.city.Unit;
import jmom.game.Game;
import jmom.world.WorldMap.Pos;

/** Główny ekran: menu u góry, mapa, prawy panel z oddziałami i dolna belka z zasobami. */
final class GameScreen extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String[] ADVISORS = {"Surveyor", "Cartographer", "Apprentice", "Historian", "Astrologer", "Chancellor",
        "Tax Collector", "Grand Vizier", "Mirror"};

    private final transient Game game;
    private final Shell shell;
    private final MapPanel map;
    private final SidePanel side;
    private final JPanel resources = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final TileInfo info;
    private transient Pos tile;
    /** Oddziały na zaznaczonym polu, które dostaną rozkaz. */
    private final transient Set<Unit> chosen = new LinkedHashSet<>();
    private boolean targeting;
    /** Miasta, do których gracz zajrzał z okna początku tury. */
    private final transient Set<City> seen = new HashSet<>();
    private boolean showRolls;
    private int listPosition;

    GameScreen(Game game, Shell shell, Runnable gameMenu) {
        super(new BorderLayout());
        this.game = game;
        this.shell = shell;
        showRolls = game.config.showRolls;
        info = new TileInfo(game);
        map = new MapPanel(game, this::click, info::show);
        add(topMenu(gameMenu), BorderLayout.NORTH);
        add(map, BorderLayout.CENTER);
        side = new SidePanel(game, this);
        add(side, BorderLayout.EAST);
        resources.setBorder(Theme.pad(12, 16));
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE));
        bottom.add(resources, BorderLayout.CENTER);
        bottom.add(info, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);
        key("G", "go", this::toggleTargeting);
        key("F6", "chancellor", () -> openReport(() -> { }));
        tile = game.playerCities().get(0).pos;
        nextWaiting();
    }

    /** Skrót klawiszowy, który działa tylko wtedy, gdy nad mapą nie ma okienka. */
    private void key(String stroke, String name, Runnable run) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(stroke), name);
        getActionMap().put(name, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (!shell.overlayOpen()) run.run();
            }
        });
    }

    /** Rozkaz „Idź”: następne kliknięcie lewym przyciskiem wskaże cel marszu. */
    void toggleTargeting() {
        if (chosen.isEmpty()) return;
        targeting = !targeting;
        refresh();
    }

    private JPanel topMenu(Runnable gameMenu) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.add(Theme.button("Game", gameMenu));
        for (String name : List.of("Spells", "Armies", "Cities", "Magic")) bar.add(inactive(name));
        JPopupMenu advisors = new JPopupMenu();
        for (int i = 0; i < ADVISORS.length; i++) {
            JMenuItem item = new JMenuItem(ADVISORS[i] + "   F" + (i + 1));
            boolean ready = ADVISORS[i].equals("Chancellor");
            item.setEnabled(ready);
            if (ready) item.addActionListener(e -> openReport(() -> { }));
            advisors.add(item);
        }
        JButton[] info = new JButton[1];
        info[0] = Theme.button("Info", () -> advisors.show(info[0], 0, info[0].getHeight() + 4));
        bar.add(info[0]);
        bar.add(inactive("Plane"));
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.add(Theme.button("Symulacja pojedynku", () -> shell.openOverlay(new DuelPanel(game.config, shell::closeOverlay))));
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE), Theme.pad(8, 8)));
        top.add(bar, BorderLayout.CENTER);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    private static JButton inactive(String name) {
        JButton b = Theme.button(name, () -> { });
        b.setEnabled(false);
        return b;
    }

    // --- mysz ---

    /**
     * Podwójny lewy otwiera miasto, pojedynczy zaznacza pole. Prawy zawsze wysyła zaznaczone oddziały, także do miasta.
     * Miasto otwiera tylko wtedy, gdy nie ma kogo wysłać: nic nie jest zaznaczone albo oddział już w nim stoi.
     */
    private void click(Pos p, boolean right, int count) {
        if (targeting && !right) {
            targeting = false;
            march(p);
            return;
        }
        if (targeting) {
            targeting = false;
            refresh();
            return;
        }
        City c = game.explored(p) ? game.cityAt(p) : null;
        boolean canMarch = !chosen.isEmpty() && !p.equals(tile);
        if (c != null && (right ? !canMarch : count == 2)) {
            select(p);
            openCity(c);
        } else if (right && canMarch) {
            march(p);
        } else if (!right) {
            select(p);
        }
    }

    private void select(Pos p) {
        tile = p;
        targeting = false;
        chosen.clear();
        List<Unit> here = game.unitsAt(p), free = here.stream().filter(game.waiting()::contains).toList();
        // Maszerujące zaznaczają się tylko wtedy, gdy nikt na polu nie czeka. Inaczej łatwo zmienić im cel przez pomyłkę.
        chosen.addAll(free.isEmpty() ? here : free);
        refresh();
    }

    private void march(Pos p) {
        if (game.guarded(p)) {
            refresh();
            shell.ask("Tu trzeba walczyć", "Na tym polu stoją strażnicy albo obce wojsko. Oddział będzie mógł tam wejść, gdy powstanie walka.",
                    new Shell.Option("Dobrze", () -> { }));
            return;
        }
        for (Unit u : List.copyOf(chosen)) {
            try {
                game.order(u, p);
            } catch (IllegalArgumentException e) {
                shell.ask("Nie ma drogi", e.getMessage(), new Shell.Option("Dobrze", () -> { }));
                refresh();
                return;
            }
        }
        nextWaiting();
    }

    /** Zaznacza następny oddział bez rozkazu, najpierw z tego samego pola. Gdy wszystkie mają rozkazy, nic nie jest zaznaczone. */
    private void nextWaiting() {
        List<Unit> waiting = game.waiting();
        Unit next = waiting.stream().filter(u -> u.pos.equals(tile)).findFirst().orElse(waiting.isEmpty() ? null : waiting.get(0));
        targeting = false;
        chosen.clear();
        if (next != null) {
            chosen.add(next);
            tile = next.pos;
        }
        refresh();
    }

    /** Kliknięcie na liście zaznacza tylko ten oddział, a z klawiszem Ctrl albo Shift dobiera lub odejmuje oddział z tego samego pola. */
    void pick(Unit u, boolean more) {
        if (!more || !u.pos.equals(tile)) chosen.clear();
        tile = u.pos;
        targeting = false;
        if (!chosen.remove(u)) chosen.add(u);
        refresh();
    }

    void stay() {
        chosen.forEach(game::stay);
        nextWaiting();
    }

    void settle(Unit settlers) {
        game.settle(settlers);
        nextWaiting();
    }

    void openCity(City c) {
        openCity(c, "Wróć do mapy", () -> { });
    }

    /** Okno początku tury. after: co zrobić, gdy gracz przejdzie do mapy. */
    private void openReport(Runnable after) {
        Runnable toMap = () -> {
            shell.closeOverlay();
            after.run();
        };
        TurnPanel[] shown = new TurnPanel[1];
        TurnPanel panel = new TurnPanel(game, seen, showRolls, () -> Math.min(shell.getHeight(), Shell.MAX.height), c -> openCity(c, "Wróć do listy", () -> {
            seen.add(c);
            listPosition = shown[0].position();
            openReport(after);
        }), on -> {
            showRolls = on;
            openReport(after);
        }, () -> openOffer(() -> openReport(after)), toMap);
        shell.openOverlay(panel, after);
        shown[0] = panel;
        panel.close.requestFocusInWindow();
        panel.scrollTo(listPosition);
    }

    /** Okno zgłoszenia bohatera otwarte z prawego panelu. */
    void openOffer() {
        openOffer(() -> { });
    }

    /** after: co zrobić po decyzji albo po klawiszu Escape, który odkłada ją na później. */
    private void openOffer(Runnable after) {
        if (game.offer == null) return;
        Runnable close = () -> {
            shell.closeOverlay();
            refresh();
            after.run();
        };
        shell.openOverlay(new HeroPanel(game, () -> new Dimension(Math.min(shell.getWidth(), Shell.MAX.width), Math.min(shell.getHeight(), Shell.MAX.height)), () -> {
            Unit u = game.hire();
            tile = u.pos;
            chosen.clear();
            chosen.add(u);
            close.run();
        }, () -> {
            game.refuse();
            close.run();
        }), after);
    }

    private void openCity(City c, String back, Runnable after) {
        CityPanel panel = new CityPanel(game, () -> look(c));
        panel.show(c);
        JScrollPane scroll = new JScrollPane(panel, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setPreferredSize(new Dimension(520, Math.min(panel.getPreferredSize().height + 20, Math.max(400, getHeight() - 220))));
        JPanel box = new JPanel(new BorderLayout(0, 12));
        box.add(scroll, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.add(Theme.primary(back, () -> {
            shell.closeOverlay();
            after.run();
        }));
        box.add(bottom, BorderLayout.SOUTH);
        shell.openOverlay(box, after);
        look(c);
    }

    private void look(City c) {
        if (!c.neutral) game.check(c);
        refresh();
    }

    // --- prawy panel ---

    private void refresh() {
        game.autoBalance();
        map.show(tile, chosen, targeting);
        summary();
        side.refresh(chosen, targeting);
        info.update(!chosen.isEmpty(), tile);
    }

    /** Dolna belka: stan skarbca i many, a obok zmiana na turę. */
    private void summary() {
        Game.Budget b = game.budget();
        resources.removeAll();
        resource("Złoto", String.valueOf(game.gold), b.gold());
        resource("Mana", String.valueOf(game.mana), game.manaIncome(b.power()));
        resource("Żywność", "", b.food());
        resources.revalidate();
        resources.repaint();
    }

    private void resource(String name, String stock, int change) {
        resources.add(Theme.label(name, Theme.BODY, Theme.MUTED));
        resources.add(Box.createHorizontalStrut(10));
        if (!stock.isEmpty()) {
            resources.add(Theme.label(stock, Theme.TITLE.deriveFont(20f), Theme.GOLD));
            resources.add(Box.createHorizontalStrut(10));
        }
        Color color = change < 0 ? Theme.BAD : change > 0 ? Theme.GOOD : Theme.TEXT;
        resources.add(Theme.label(CityPanel.signed(change) + " na turę", Theme.BOLD, color));
        resources.add(Box.createHorizontalStrut(44));
    }

    // --- tura ---

    void nextTurn() {
        if (game.offer == null) {
            checkFood();
            return;
        }
        shell.ask("Bohater czeka", game.offer.type.name() + " nie ma jeszcze odpowiedzi. Koniec tury oznacza odmowę.",
                new Shell.Option("Zobacz bohatera", this::openOffer), new Shell.Option("Odmów i zakończ turę", () -> {
                    game.refuse();
                    checkFood();
                }));
    }

    private void checkFood() {
        int food = game.budget().food();
        if (food >= 0) {
            endTurn();
            return;
        }
        Map<City, Integer> plan = game.foodPlan();
        String text = "Brakuje żywności: " + -food + ". Najnowsze oddziały zostaną rozwiązane.";
        Shell.Option back = new Shell.Option("Wróć", () -> { });
        Shell.Option end = new Shell.Option("Mimo to zakończ turę", this::endTurn);
        if (plan.isEmpty()) {
            shell.ask("Głód", text, back, end);
            return;
        }
        shell.ask("Głód", text + " Można przesunąć robotników do rolnictwa:" + describe(plan), new Shell.Option("Zbilansuj żywność", () -> {
            game.balanceFood(plan);
            refresh();
        }), end, back);
    }

    /** Pokazuje plan przesunięcia robotników do rolnictwa i wykonuje go po zgodzie gracza. */
    void balanceFood() {
        Map<City, Integer> plan = game.foodPlan();
        Shell.Option back = new Shell.Option("Wróć", () -> { });
        if (plan.isEmpty()) {
            shell.ask("Żywność", "Brakuje robotników, których można by przesunąć do rolnictwa.", back);
            return;
        }
        shell.ask("Żywność", "Brakuje żywności: " + -game.budget().food() + ". Robotnicy przejdą do rolnictwa:" + describe(plan),
                new Shell.Option("Zbilansuj żywność", () -> {
                    game.balanceFood(plan);
                    refresh();
                }), back);
    }

    private String describe(Map<City, Integer> plan) {
        StringBuilder s = new StringBuilder();
        plan.forEach((c, n) -> s.append(" ").append(c.name).append(" +").append(n - c.extraFarmers).append(";"));
        s.setCharAt(s.length() - 1, '.');
        int food = game.foodAfter(plan);
        if (food < 0) s.append(" To nie wystarczy, nadal zabraknie ").append(-food).append(".");
        return s.toString();
    }

    private void endTurn() {
        game.nextTurn();
        chosen.clear();
        seen.clear();
        listPosition = 0;
        refresh();
        if (TurnPanel.needed(game, showRolls)) openReport(this::askAboutHalts);
        else askAboutHalts();
    }

    /** Pyta po kolei o każdy oddział, który przerwał marsz. */
    private void askAboutHalts() {
        if (game.halts.isEmpty()) {
            nextWaiting();
            return;
        }
        Game.Halt h = game.halts.remove(0);
        Unit u = h.unit();
        tile = u.pos;
        chosen.clear();
        chosen.add(u);
        refresh();
        Shell.Option stay = new Shell.Option(h.now() == 0 ? "Dobrze" : "Zatrzymaj", this::askAboutHalts);
        if (h.now() == 0) {
            shell.ask(u.name + ": cel jest niedostępny", "Po odkryciu terenu okazało się, że nie ma tam drogi. Oddział czeka na nowy rozkaz.", stay);
            return;
        }
        shell.ask(u.name + ": długi objazd", "Do celu zostało " + h.now() + " pól zamiast " + Math.max(0, h.planned())
                + ", bo prosta droga okazała się zamknięta. Co robić?", stay, new Shell.Option("Idź mimo to", () -> {
                    game.order(u, h.target());
                    askAboutHalts();
                }));
    }
}
