package jmom.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.HierarchyBoundsAdapter;
import java.awt.event.HierarchyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import jmom.city.City;
import jmom.core.Journal.Roll;
import jmom.game.Game;

/** Okno początku tury (docs/interfejs.md): co się wydarzyło i które miasta czekają na decyzję. Otwiera je też F6, Chancellor. */
final class TurnPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int LIST_WIDTH = 700;

    final JButton close;
    private JScrollPane scroll;

    /** height: ile miejsca jest teraz na całe okno razem z ramką; zmienia się razem z oknem gry. */
    TurnPanel(Game game, Set<City> seen, boolean rolls, IntSupplier height, Consumer<City> open, Consumer<Boolean> showRolls, Runnable openOffer, Runnable toMap) {
        super(new BorderLayout(0, 14));
        setName("początek tury");
        List<CityList.Item> items = items(game, seen, rolls);
        long waiting = items.stream().filter(CityList.Item::waiting).count();

        JPanel head = new JPanel(new BorderLayout());
        head.add(Theme.label("Początek tury " + game.turn, Theme.TITLE.deriveFont(26f), Theme.TEXT), BorderLayout.WEST);
        String cities = waiting == 0 ? "Żadne miasto nie czeka na decyzję" : "Miasta bez planu budowy: " + waiting;
        head.add(Theme.label(game.offer == null ? cities : waiting == 0 ? "Czeka bohater" : "Czeka bohater. " + cities, Theme.BOLD,
                waiting == 0 && game.offer == null ? Theme.MUTED : Theme.GOLD), BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        GuestCard guest = GuestCard.of(game, rolls, openOffer);
        if (guest != null) {
            body.add(Theme.label("Goście", Theme.TITLE.deriveFont(18f), Theme.GOLD));
            body.add(Box.createVerticalStrut(8));
            body.add(Theme.left(guest));
            body.add(Box.createVerticalStrut(12));
        }
        List<Game.News> general = game.news.stream().filter(n -> n.city() == null).toList();
        if (!general.isEmpty()) {
            JPanel lines = new JPanel();
            lines.setLayout(new BoxLayout(lines, BoxLayout.Y_AXIS));
            for (Game.News n : general) lines.add(Theme.wrapped("• " + n.text(), LIST_WIDTH - 60));
            body.add(Theme.frame("Skarbiec i oddziały", lines));
            body.add(Box.createVerticalStrut(12));
        }
        body.add(Theme.label("Miasta", Theme.TITLE.deriveFont(18f), Theme.GOLD));
        body.add(Box.createVerticalStrut(8));
        if (items.isEmpty()) {
            body.add(Theme.label("W tej turze w miastach nic się nie wydarzyło.", Theme.BODY, Theme.MUTED));
        } else {
            CityList list = new CityList(game, items, open);
            int above = general.isEmpty() && guest == null ? 0 : body.getPreferredSize().height - 34;
            scroll = new JScrollPane(list, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER) {
                private static final long serialVersionUID = 1L;

                @Override
                public Dimension getPreferredSize() {
                    int free = height.getAsInt() - 250 - above;
                    return new Dimension(LIST_WIDTH, Math.max(CityList.CARD + 8, Math.min(list.getPreferredSize().height, free)));
                }
            };
            scroll.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
            body.add(Theme.left(scroll));
            // Po zmianie wielkości okna gry lista musi policzyć swoją wysokość od nowa.
            addHierarchyBoundsListener(new HierarchyBoundsAdapter() {
                @Override
                public void ancestorResized(HierarchyEvent e) {
                    body.invalidate();
                    revalidate();
                }
            });
        }
        add(body, BorderLayout.CENTER);

        JPanel foot = new JPanel(new BorderLayout());
        JCheckBox box = new JCheckBox("Pokaż rzuty kostką", rolls);
        box.addActionListener(e -> showRolls.accept(box.isSelected()));
        foot.add(box, BorderLayout.WEST);
        close = Theme.primary("Do mapy", toMap);
        foot.add(close, BorderLayout.EAST);
        add(foot, BorderLayout.SOUTH);
    }

    /** Miejsce, do którego gracz przewinął listę miast. */
    int position() {
        return scroll == null ? 0 : scroll.getVerticalScrollBar().getValue();
    }

    void scrollTo(int position) {
        if (scroll == null) return;
        // Pasek zna swój zakres dopiero po ułożeniu okna.
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(position));
    }

    /** Czy jest co pokazać na początku tury. */
    static boolean needed(Game game, boolean rolls) {
        return game.offer != null || !game.news.isEmpty() || !items(game, Set.of(), rolls).isEmpty();
    }

    /** Najpierw miasta bez planu, potem te z wydarzeniami, na końcu osady. Osada bez zmian jest na liście tylko razem z rzutami. */
    static List<CityList.Item> items(Game game, Set<City> seen, boolean rolls) {
        List<CityList.Item> waiting = new ArrayList<>(), rest = new ArrayList<>(), outposts = new ArrayList<>();
        List<City> idle = game.idleCities();
        for (City c : game.playerCities()) {
            List<Game.News> news = game.news.stream().filter(n -> n.city() == c).toList();
            List<Roll> dice = !rolls || !c.outpost() ? List.of()
                    : game.journal.rolls().stream().filter(r -> r.place().equals(c.name)).toList();
            boolean waits = idle.contains(c) && !seen.contains(c);
            CityList.Item item = new CityList.Item(c, news, waits, seen.contains(c), dice);
            if (c.outpost()) {
                if (!news.isEmpty() || !dice.isEmpty()) outposts.add(item);
            } else if (idle.contains(c)) {
                waiting.add(item);
            } else if (!news.isEmpty() || seen.contains(c)) {
                rest.add(item);
            }
        }
        waiting.addAll(rest);
        waiting.addAll(outposts);
        return waiting;
    }
}
