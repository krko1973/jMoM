package jmom.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import jmom.config.Plane;
import jmom.world.WorldMap;

/** Pusta wyspa na cały ekran: tło menu startowego i konfiguratora. */
final class Backdrop extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient WorldMap map;
    private final Plane plane;
    private final int shade;
    private transient BufferedImage image;
    private int size;

    Backdrop(WorldMap map, Plane plane, int shade, LayoutManager layout) {
        super(layout);
        this.map = map;
        this.plane = plane;
        this.shade = shade;
        setBackground(Ground.color(jmom.config.Terrain.OCEAN, plane));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        // Zaokrąglenie w górę: mapa ma wypełnić ekran, a jej brzegi to i tak morze.
        int wanted = Math.max((getWidth() + map.width - 1) / map.width, (getHeight() + map.height - 1) / map.height);
        if (image == null || wanted != size) {
            size = wanted;
            image = new Ground(map, plane, size, false).render();
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.drawImage(image, (getWidth() - image.getWidth()) / 2, (getHeight() - image.getHeight()) / 2, null);
        g.setColor(new Color(8, 12, 18, shade));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.dispose();
    }
}
