package jmom.ui;

import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import jmom.city.City;
import jmom.config.Mineral;
import jmom.config.Terrain;
import jmom.game.Game;
import jmom.world.Tile;
import jmom.world.WorldMap.Pos;

/** Prawa część dolnej belki: co jest na polu pod myszką. Nieodkrytych pól nie zdradza. */
final class TileInfo extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient Game game;
    private transient Pos hover;
    private transient Pos start;
    private boolean units;
    private final JLabel title = Theme.label(" ", Theme.BOLD, Theme.TEXT);
    private final JLabel details = Theme.label(" ", Theme.BODY.deriveFont(13f), Theme.MUTED);

    TileInfo(Game game) {
        this.game = game;
        setLayout(new GridLayout(2, 1));
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Theme.LINE), Theme.pad(6, 16)));
        add(title);
        add(details);
        // Ta sama szerokość co prawy panel, więc opis stoi pod „Next Turn”.
        setPreferredSize(new Dimension(321, getPreferredSize().height));
    }

    /** Zmieniło się zaznaczenie: podpowiedź przy mieście zależy od tego, czy jest kogo wysłać. */
    void update(boolean unitsChosen, Pos from) {
        units = unitsChosen;
        start = from;
        show(hover);
    }

    void show(Pos p) {
        hover = p;
        String[] lines = p == null ? new String[] {" ", " "} : describe(p);
        title.setText(lines[0]);
        details.setText(lines[1]);
    }

    private String[] describe(Pos p) {
        if (!game.explored(p)) return new String[] {"Teren nieodkryty", " "};
        City c = game.cityAt(p);
        if (c != null) return new String[] {c.name + (c.neutral ? " (neutralne)" : ", najwyżej " + game.report(c).maxPopulation() + " tys."), units && !p.equals(start) ? "Dwuklik: wejdź, prawy: wyślij oddział"
                : "Dwuklik lub prawy przycisk: wejdź"};
        Tile t = game.map.at(p);
        Terrain.Yield y = game.config.terrain.get(t.terrain);
        List<String> traits = new ArrayList<>();
        traits.add("żywność " + quarters(y.foodQuarters()));
        if (y.production() > 0) traits.add("produkcja +" + y.production() + "%");
        String name = t.terrain.label;
        if (t.lair) name += ", ruiny";
        if (t.mineral != null) {
            name += ", " + t.mineral;
            Mineral m = game.config.minerals.get(t.mineral);
            if (m.gold() > 0) traits.add("złoto +" + m.gold());
            if (m.power() > 0) traits.add("moc +" + m.power());
            if (m.food() > 0) traits.set(0, traits.get(0) + " +" + m.food());
        }
        return new String[] {name, String.join(" · ", traits)};
    }

    private static String quarters(int n) {
        return String.valueOf(n / 4.0).replaceAll("\\.0$", "").replace('.', ',');
    }
}
