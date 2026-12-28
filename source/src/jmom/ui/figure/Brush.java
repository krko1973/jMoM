package jmom.ui.figure;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

/** Pędzel figurek: części z ciemnym konturem i światłem z lewej góry. Punkt (0, 0) to ziemia pod figurką, y rośnie w dół. */
final class Brush {
    static final Color STEEL = new Color(0xB4BECB), IRON = new Color(0x59616E), WOOD = new Color(0x85592F), LEATHER = new Color(0x6E4627);
    static final Color GOLD = new Color(0xDDB04A), BONE = new Color(0xF0E6CC), MAIL = new Color(0x8A94A3), INK = new Color(0x241A18);

    final Graphics2D g;
    final Color banner;
    /** Kolor widma: części są wtedy przezroczyste, ze świecącym konturem. */
    Color ghost;

    Brush(Graphics2D g, Color banner) {
        this.g = g;
        this.banner = banner;
    }

    static Color mix(Color a, Color b, double t) {
        return new Color((int) (a.getRed() * (1 - t) + b.getRed() * t), (int) (a.getGreen() * (1 - t) + b.getGreen() * t),
                (int) (a.getBlue() * (1 - t) + b.getBlue() * t));
    }

    static Color light(Color c, double t) {
        return mix(c, new Color(0xFFF4DC), t);
    }

    static Color dark(Color c, double t) {
        return mix(c, new Color(0x140F22), t);
    }

    void part(Shape s, Color c) {
        if (ghost != null) {
            g.setColor(new Color(ghost.getRed(), ghost.getGreen(), ghost.getBlue(), 62));
            g.fill(s);
            g.setColor(new Color(ghost.getRed(), ghost.getGreen(), ghost.getBlue(), 70));
            g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(s);
            g.setColor(light(ghost, 0.55));
            g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(s);
            return;
        }
        Rectangle2D b = s.getBounds2D();
        g.setPaint(new LinearGradientPaint((float) b.getX(), (float) b.getY(), (float) b.getMaxX() + 0.1f, (float) b.getMaxY() + 0.1f,
                new float[] {0, 0.45f, 1}, new Color[] {light(c, 0.38), c, dark(c, 0.48)}));
        g.fill(s);
        g.setColor(dark(c, 0.78));
        g.setStroke(new BasicStroke(1.25f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(s);
    }

    /** Kieł albo ząb: jasny, bez cieniowania, żeby był widoczny także w małej skali. */
    void tooth(double... p) {
        g.setColor(BONE);
        g.fill(poly(p));
        g.setColor(dark(BONE, 0.7));
        g.setStroke(new BasicStroke(0.7f));
        g.draw(poly(p));
    }

    void line(Color c, double width, double... p) {
        Path2D q = new Path2D.Double();
        q.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2) q.lineTo(p[i], p[i + 1]);
        g.setColor(ghost == null ? c : light(ghost, 0.55));
        g.setStroke(new BasicStroke((float) (ghost == null ? width : Math.min(width, 1.4)), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(q);
    }

    /** Pręt z konturem. */
    void rod(Color c, double width, double... p) {
        line(dark(c, 0.78), width + 2, p);
        line(c, width, p);
    }

    void dot(double x, double y, double r, Color c) {
        g.setColor(c);
        g.fill(oval(x, y, r, r));
    }

    void glow(double x, double y, double r, Color c) {
        g.setPaint(new RadialGradientPaint((float) x, (float) y, (float) r, new float[] {0, 0.35f, 1},
                new Color[] {new Color(255, 255, 255, 230), new Color(c.getRed(), c.getGreen(), c.getBlue(), 190),
                    new Color(c.getRed(), c.getGreen(), c.getBlue(), 0)}));
        g.fill(oval(x, y, r, r));
    }

    void at(double x, double y, double sx, double sy, Runnable r) {
        AffineTransform t = g.getTransform();
        g.translate(x, y);
        g.scale(sx, sy);
        r.run();
        g.setTransform(t);
    }

    void turn(double x, double y, double degrees, double k, Runnable r) {
        AffineTransform t = g.getTransform();
        g.translate(x, y);
        g.rotate(Math.toRadians(degrees));
        g.scale(k, k);
        r.run();
        g.setTransform(t);
    }

    static Shape oval(double x, double y, double rx, double ry) {
        return new Ellipse2D.Double(x - rx, y - ry, 2 * rx, 2 * ry);
    }

    static Shape box(double x, double y, double w, double h) {
        return new Rectangle2D.Double(x, y, w, h);
    }

    /** Kończyna: dwa koła o różnych promieniach połączone w jeden kształt. */
    static Shape limb(double x1, double y1, double r1, double x2, double y2, double r2) {
        double d = Math.hypot(x2 - x1, y2 - y1), nx = -(y2 - y1) / d, ny = (x2 - x1) / d;
        Area a = new Area(oval(x1, y1, r1, r1));
        a.add(new Area(oval(x2, y2, r2, r2)));
        a.add(new Area(poly(x1 + nx * r1, y1 + ny * r1, x2 + nx * r2, y2 + ny * r2, x2 - nx * r2, y2 - ny * r2, x1 - nx * r1, y1 - ny * r1)));
        return a;
    }

    static Path2D poly(double... p) {
        Path2D q = new Path2D.Double();
        q.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2) q.lineTo(p[i], p[i + 1]);
        q.closePath();
        return q;
    }

    /** Gładki zamknięty kontur przechodzący przez podane punkty. */
    static Path2D blob(double... p) {
        int n = p.length / 2;
        Path2D q = new Path2D.Double();
        q.moveTo(p[0], p[1]);
        for (int i = 0; i < n; i++) {
            int a = 2 * ((i + n - 1) % n), b = 2 * i, c = 2 * ((i + 1) % n), d = 2 * ((i + 2) % n);
            q.curveTo(p[b] + (p[c] - p[a]) / 6, p[b + 1] + (p[c + 1] - p[a + 1]) / 6,
                    p[c] - (p[d] - p[b]) / 6, p[c + 1] - (p[d + 1] - p[b + 1]) / 6, p[c], p[c + 1]);
        }
        q.closePath();
        return q;
    }
}
