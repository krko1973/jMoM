package jmom.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import jmom.world.WorldMap;

/** Ekran po uruchomieniu: pusta mapa, tytuł i trzy przyciski. */
final class StartScreen {
    private StartScreen() {}

    static JPanel create(WorldMap map, Runnable newGame, Runnable exit) {
        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("jMoM") {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                Ground.smooth(g);
                g.setFont(getFont());
                int y = g.getFontMetrics().getAscent();
                g.setColor(new Color(0, 0, 0, 170));
                g.drawString(getText(), 4, y + 5);
                g.setColor(Theme.GOLD);
                g.drawString(getText(), 0, y);
                g.dispose();
            }
        };
        title.setFont(new Font(Font.SERIF, Font.BOLD, 130));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        column.add(title);
        column.add(Box.createVerticalStrut(40));
        JPanel menu = Shell.menu(new Shell.Option("Nowa gra", newGame), new Shell.Option("Wczytaj grę", null),
                new Shell.Option("Wyjście", exit));
        menu.setOpaque(false);
        column.add(menu);
        JPanel screen = new Backdrop(map, jmom.config.Plane.ARCANUS, 60, new GridBagLayout());
        screen.add(column);
        return screen;
    }
}
