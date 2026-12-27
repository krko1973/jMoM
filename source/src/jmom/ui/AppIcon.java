package jmom.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;

/** Ikona gry: własny rysunek wieży czarodzieja z gwiazdą. Ta sama w oknie i w menu aplikacji. */
public final class AppIcon {
    private static final List<Integer> SIZES = List.of(16, 24, 32, 48, 64, 128, 256);

    private AppIcon() {}

    static List<BufferedImage> all() {
        return SIZES.stream().map(AppIcon::draw).toList();
    }

    /** Rysunek na polu 64 × 64, skalowany do podanego rozmiaru. */
    static BufferedImage draw(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.scale(size / 64.0, size / 64.0);
        Color gold = new Color(0xE3B757), stone = new Color(0xD9D3C4), dark = new Color(0x1B1A33);
        var frame = new RoundRectangle2D.Double(2, 2, 60, 60, 16, 16);
        g.setPaint(new GradientPaint(0, 2, new Color(0x3A2F6B), 0, 62, dark));
        g.fill(frame);
        g.setColor(gold);
        g.setStroke(new BasicStroke(2.5f));
        g.draw(frame);
        g.setColor(stone);
        g.fill(polygon(24, 54, 26, 30, 38, 30, 40, 54));
        g.fill(polygon(22, 30, 22, 24, 42, 24, 42, 30));
        g.setColor(new Color(0x8C3B3B));
        g.fill(polygon(21, 24, 32, 9, 43, 24));
        g.setColor(dark);
        g.fill(new RoundRectangle2D.Double(29, 44, 6, 9, 6, 6));
        g.fill(new RoundRectangle2D.Double(30, 34, 4, 6, 3, 3));
        g.setColor(gold);
        g.fill(polygon(12, 54, 12, 51, 52, 51, 52, 54));
        g.fill(star(49, 16, 7));
        g.dispose();
        return image;
    }

    private static Path2D polygon(double... xy) {
        Path2D p = new Path2D.Double();
        p.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) p.lineTo(xy[i], xy[i + 1]);
        p.closePath();
        return p;
    }

    private static Path2D star(double x, double y, double r) {
        double[] xy = new double[16];
        for (int i = 0; i < 8; i++) {
            double length = i % 2 == 0 ? r : r * 0.32;
            xy[2 * i] = x + length * Math.sin(i * Math.PI / 4);
            xy[2 * i + 1] = y - length * Math.cos(i * Math.PI / 4);
        }
        return polygon(xy);
    }

    /** Zapisuje ikonę do katalogu motywu, np. ~/.local/share/icons/hicolor. Używa tego skrot.sh. */
    public static void main(String[] args) throws IOException {
        for (int size : SIZES) {
            Path dir = Files.createDirectories(Path.of(args[0], size + "x" + size, "apps"));
            ImageIO.write(draw(size), "png", dir.resolve("jmom.png").toFile());
        }
    }
}
