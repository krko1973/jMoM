package jmom.ui.figure;

import static jmom.ui.figure.Brush.*;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.function.Consumer;

/** Portrety 35 bohaterów, rysowane kodem jMoM według opisów z wiki Fandom. */
public final class Portraits {
    static final int W = 270, H = 310;
    private final Graphics2D g;
    private final Brush b;

    private Portraits(Graphics2D g) {
        this.g = g;
        b = new Brush(g, new Color(0x2F62B5));
    }

    private static Color a(Color c, int alpha) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha); }

    private void back(Color in, Color out) {
        g.setPaint(new RadialGradientPaint(135, 120, 210, new float[] {0, 1}, new Color[] {in, out}));
        g.fillRect(0, 0, W, H);
    }

    /** Miękki cień albo światło przycięte do kształtu. */
    private void soft(Shape clip, double x, double y, double r, Color c) {
        Shape old = g.getClip();
        g.clip(clip);
        g.setPaint(new RadialGradientPaint((float) x, (float) y, (float) r, new float[] {0, 1}, new Color[] {c, a(c, 0)}));
        g.fill(oval(x, y, r, r));
        g.setClip(old);
        // Przycinanie zostawia ostre schodki na brzegu, więc kontur rysujemy jeszcze raz.
        g.setColor(INK);
        g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(clip);
    }

    private void curve(Color c, double w, double... p) {
        Path2D q = new Path2D.Double();
        q.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 4) q.quadTo(p[i], p[i + 1], p[i + 2], p[i + 3]);
        g.setColor(c);
        g.setStroke(new BasicStroke((float) w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(q);
    }

    private Shape almond(double x, double y, double w, double h) {
        Path2D q = new Path2D.Double();
        q.moveTo(x - w, y + 1);
        q.quadTo(x, y - h * 1.5, x + w, y);
        q.quadTo(x, y + h * 1.25, x - w, y + 1);
        return q;
    }

    private void eye(double x, double y, double w, double h, Color iris) {
        Shape e = almond(x, y, w, h);
        g.setColor(new Color(0xF8F6F2));
        g.fill(e);
        Shape old = g.getClip();
        g.clip(e);
        if (iris != null) {
            g.setPaint(new RadialGradientPaint((float) x, (float) y + 2, (float) h, new float[] {0, 1}, new Color[] {light(iris, 0.4), dark(iris, 0.3)}));
            g.fill(oval(x, y, h * 0.82, h * 0.86));
            b.dot(x, y, h * 0.4, INK);
            b.dot(x - h * 0.3, y - h * 0.34, h * 0.22, Color.WHITE);
        }
        g.setColor(new Color(20, 10, 30, 60));
        g.fill(new Rectangle2D.Double(x - w, y - h * 1.5, 2 * w, h * 0.95));
        g.setClip(old);
        curve(new Color(0x2A1C22), 2.4, x - w, y + 1, x, y - h * 1.5, x + w, y);
        curve(new Color(60, 30, 30, 120), 1, x - w, y + 1, x, y + h * 1.25, x + w, y);
    }

    private Shape face(Color skin, double cx, double top, double chin, double half, double jaw) {
        double m = (top + chin) / 2;
        Shape f = blob(cx - half, m - 12, cx - half * 0.8, top + 12, cx, top, cx + half * 0.8, top + 12, cx + half, m - 12, cx + half * 0.93, m + 16, cx + jaw, chin - 14, cx + jaw * 0.36, chin, cx - jaw * 0.36, chin, cx - jaw, chin - 14, cx - half * 0.93, m + 16);
        b.part(f, skin);
        g.setColor(skin);
        Shape old = g.getClip();
        g.clip(f);
        g.fill(blob(cx - half + 2, m - 12, cx, top + 3, cx + half - 2, m - 12, cx + jaw, chin - 16, cx, chin - 3, cx - jaw, chin - 16));
        g.setClip(old);
        soft(f, cx + half * 1.05, m + 14, half * 1.1, a(dark(skin, 0.5), 150));
        soft(f, cx - half * 0.3, top + 26, half * 0.9, a(light(skin, 0.7), 130));
        soft(f, cx, chin + 6, half * 0.6, a(dark(skin, 0.4), 90));
        return f;
    }

    private void nose(double x, double y, double len, double w, Color skin) {
        Color s = a(dark(skin, 0.55), 170);
        curve(s, 1.6, x + w * 0.45, y - len, x + w * 0.5, y - len * 0.4, x + w, y - 2);
        curve(s, 1.8, x - w, y, x - w * 0.4, y + 4.5, x, y + 2.4, x + w * 0.4, y + 4.5, x + w, y);
        curve(a(Color.WHITE, 110), 2.4, x - 1, y - len * 0.7, x - 1.5, y - len * 0.4, x - 1, y - 4);
    }

    private void mouth(double x, double y, double w, double smile, Color lip) {
        g.setColor(a(lip, 210));
        Path2D q = new Path2D.Double();
        q.moveTo(x - w, y - smile);
        q.quadTo(x - w * 0.4, y - 4, x, y - 2.4);
        q.quadTo(x + w * 0.4, y - 4, x + w, y - smile);
        q.quadTo(x, y + 10 + smile, x - w, y - smile);
        g.fill(q);
        curve(dark(lip, 0.6), 1.7, x - w - 1, y - smile - 0.6, x, y + smile * 1.4, x + w + 1, y - smile - 0.6);
        curve(a(Color.WHITE, 90), 1.6, x - w * 0.3, y + 4, x, y + 5, x + w * 0.3, y + 4);
    }

    /** Pasma włosów wzdłuż krzywych. */
    private void strands(Color c, double w, double[]... all) { for (double[] p : all) curve(c, w, p); }

    private void aerie() {
        back(new Color(0xB8683A), new Color(0x3A1C2E));
        for (double[] p : new double[][] {{40, 60, 5}, {228, 44, 6}, {30, 150, 3.4}, {244, 130, 4}, {70, 26, 3}, {196, 22, 3}}) { b.glow(p[0], p[1], p[2] * 2.6, new Color(0xFFD070)); }
        Color hair = new Color(0xF2D062), skin = new Color(0xF8D8BC), orange = new Color(0xE8822A), yellow = new Color(0xF6C23A);
        b.part(blob(78, 130, 76, 86, 100, 54, 135, 44, 172, 54, 194, 86, 192, 134, 196, 172, 178, 188, 135, 180, 92, 188, 74, 172), dark(hair, 0.22));
        b.part(blob(114, 180, 156, 180, 160, 224, 135, 240, 110, 224), dark(skin, 0.12));
        b.part(blob(24, 330, 34, 262, 66, 232, 104, 220, 135, 242, 166, 220, 204, 232, 236, 262, 246, 330), orange);
        b.part(poly(104, 212, 135, 268, 92, 252, 74, 226), yellow);
        b.part(poly(166, 212, 135, 268, 178, 252, 196, 226), yellow);
        b.part(oval(135, 262, 8, 8), new Color(0x4FB0E8));
        strands(a(dark(orange, 0.5), 150), 2, new double[] {60, 262, 66, 290, 62, 312}, new double[] {208, 262, 204, 290, 208, 312}, new double[] {112, 272, 110, 292, 114, 312});
        Shape f = face(skin, 135, 72, 196, 48, 30);
        soft(f, 106, 162, 18, new Color(240, 120, 100, 95));
        soft(f, 164, 162, 18, new Color(240, 120, 100, 80));
        eye(114, 140, 14, 10.5, new Color(0x3F86D8));
        eye(156, 140, 14, 10.5, new Color(0x3F86D8));
        curve(dark(hair, 0.4), 3, 99, 121, 112, 114, 126, 120);
        nose(135, 164, 16, 5, skin);
        mouth(135, 178, 11, 2.4, new Color(0xD8706A));
        // Maska na pół twarzy.
        Color mask = new Color(0xF4F1EA);
        Path2D right = new Path2D.Double();
        right.moveTo(137, 104); right.quadTo(168, 96, 190, 114); right.quadTo(192, 146, 176, 170); right.quadTo(158, 172, 148, 158); right.quadTo(140, 142, 137, 104);
        right.setWindingRule(Path2D.WIND_EVEN_ODD);
        right.append(almond(159, 139, 13.5, 10), false);
        b.part(right, mask);
        curve(GOLD, 2.6, 139, 107, 168, 100, 187, 116);
        curve(GOLD, 2, 187, 118, 189, 146, 175, 167);
        curve(GOLD, 1.8, 146, 126, 160, 117, 175, 126);
        b.part(poly(166, 104, 171, 110, 166, 118, 161, 110), new Color(0xE0562E));
        // Grzywka.
        b.part(blob(82, 128, 80, 90, 104, 60, 138, 50, 170, 62, 190, 90, 190, 124, 180, 104, 168, 90, 160, 106, 148, 88, 136, 108, 122, 88, 110, 110, 98, 96, 92, 112), hair);
        strands(a(dark(hair, 0.45), 150), 1.6, new double[] {134, 54, 112, 66, 98, 92}, new double[] {138, 54, 128, 70, 122, 86}, new double[] {142, 54, 154, 68, 160, 100}, new double[] {146, 54, 172, 66, 182, 100});
        strands(a(Color.WHITE, 130), 2.4, new double[] {118, 62, 100, 74, 92, 94}, new double[] {150, 62, 160, 70, 166, 84});
        // Wąż na ramieniu.
        Color snake = new Color(0x4FA84A);
        for (double[] w : new double[][] {{13, 0}, {9, 1}}) curve(w[1] == 0 ? dark(snake, 0.75) : snake, w[0], 238, 300, 252, 262, 222, 250, 192, 240, 202, 222, 210, 208, 226, 206);
        b.part(blob(216, 208, 222, 196, 238, 196, 250, 204, 244, 213, 228, 215), snake);
        b.dot(234, 202, 2.6, new Color(0xFFE050)); b.dot(234.6, 202, 1.1, INK);
        curve(new Color(0xE04040), 1.6, 248, 206, 256, 206, 260, 202); curve(new Color(0xE04040), 1.6, 254, 206, 258, 208, 260, 210);
    }

    private void torin() {
        back(new Color(0xE8DDB8), new Color(0x4A5A86));
        for (int i = 0; i < 18; i++) {
            double t = i * Math.PI / 9;
            g.setColor(new Color(255, 250, 220, 46));
            g.fill(poly(135, 110, 135 + 300 * Math.cos(t - 0.06), 110 + 300 * Math.sin(t - 0.06), 135 + 300 * Math.cos(t + 0.06), 110 + 300 * Math.sin(t + 0.06)));
        }
        Color hair = new Color(0x6A4528), skin = new Color(0xE8B78E), steel = new Color(0xB8C4D2);
        b.part(blob(70, 120, 78, 66, 108, 40, 135, 36, 164, 40, 194, 66, 200, 120, 206, 180, 208, 226, 170, 222, 100, 222, 62, 226, 64, 180), dark(hair, 0.25));
        b.part(blob(108, 180, 162, 180, 170, 232, 135, 248, 100, 232), dark(skin, 0.16));
        b.part(blob(14, 340, 40, 256, 100, 232, 135, 250, 170, 232, 230, 256, 256, 340), steel);
        b.part(blob(96, 238, 102, 214, 135, 236, 168, 214, 174, 238, 135, 268), light(steel, 0.25));
        curve(GOLD, 3, 99, 236, 135, 266, 171, 236);
        for (int s : new int[] {-1, 1}) {
            double x = 135 + s * 88;
            b.part(blob(x - 46, 290, x - 42, 258, x - 8, 238, x + 26, 244, x + 44, 268, x + 46, 294, x, 284), steel);
            b.part(blob(x - 46, 318, x - 44, 288, x, 276, x + 44, 288, x + 46, 318), dark(steel, 0.08));
            curve(GOLD, 3, x - 44, 289, x, 276, x + 44, 291);
        }
        b.glow(135, 286, 22, new Color(0x4FB8FF));
        b.part(poly(135, 272, 147, 286, 135, 302, 123, 286), new Color(0x4FB8FF));
        Shape f = face(skin, 135, 62, 200, 50, 36);
        eye(113, 132, 14, 8, null);
        eye(157, 132, 14, 8, null);
        b.glow(113, 132, 17, new Color(0xE8F6FF)); b.glow(157, 132, 17, new Color(0xE8F6FF));
        curve(new Color(0x2A1C22), 2.4, 99, 133, 113, 120, 127, 132); curve(new Color(0x2A1C22), 2.4, 143, 132, 157, 120, 171, 133);
        curve(dark(hair, 0.3), 5, 96, 118, 112, 109, 127, 118); curve(dark(hair, 0.3), 5, 143, 118, 158, 109, 174, 118);
        nose(135, 160, 26, 8, skin);
        mouth(135, 178, 15, 0.6, new Color(0xB0705C));
        soft(f, 135, 192, 24, a(dark(hair, 0.2), 70));
        // Trzecie oko.
        b.glow(135, 92, 26, new Color(0x4FB8FF));
        AffineTransform t = g.getTransform();
        g.rotate(Math.PI / 2, 135, 92);
        eye(135, 92, 13, 8, new Color(0x2F9CF0));
        g.setTransform(t);
        b.part(blob(135, 52, 118, 62, 100, 82, 90, 112, 88, 150, 82, 186, 82, 218, 66, 222, 64, 170, 70, 110, 82, 64, 108, 40, 134, 38), hair);
        b.part(blob(135, 52, 152, 62, 170, 82, 180, 112, 182, 150, 188, 186, 188, 218, 204, 222, 206, 170, 200, 110, 188, 64, 162, 40, 136, 38), hair);
        for (int s : new int[] {-1, 1}) {
            strands(a(dark(hair, 0.5), 170), 1.8, new double[] {135 + s * 8, 46, 135 + s * 46, 66, 135 + s * 54, 130, 135 + s * 58, 170, 135 + s * 62, 212}, new double[] {135 + s * 14, 42, 135 + s * 58, 66, 135 + s * 62, 130, 135 + s * 64, 170, 135 + s * 67, 206});
            strands(a(light(hair, 0.6), 130), 2.4, new double[] {135 + s * 16, 50, 135 + s * 42, 66, 135 + s * 50, 104});
        }
    }

    private void warrax() {
        back(new Color(0x8A2A1E), new Color(0x1C0C14));
        for (double[] p : new double[][] {{30, 300, 60}, {240, 300, 60}, {135, 40, 70}}) b.glow(p[0], p[1], p[2], new Color(0xC23A1A));
        g.setColor(new Color(60, 10, 14, 120)); g.fillRect(0, 0, W, H);
        Color red = new Color(0xB42A2A), dark = new Color(0x7A1A20), cloak = new Color(0x5E3488);
        b.part(blob(2, 340, 18, 244, 74, 208, 135, 226, 196, 208, 252, 244, 268, 340), cloak);
        b.part(blob(36, 340, 56, 256, 100, 226, 135, 238, 170, 226, 214, 256, 234, 340), red);
        curve(GOLD, 3, 66, 262, 135, 316, 204, 262);
        b.part(oval(135, 284, 13, 13), GOLD); b.part(oval(135, 284, 7.5, 7.5), new Color(0xFF7A2A));
        for (int s : new int[] {-1, 1}) {
            double x = 135 + s * 84;
            b.part(blob(x - 38, 286, x - 32, 248, x, 230, x + 32, 248, x + 38, 286, x, 274), red);
            b.part(poly(x - 9, 240, x + s * 10, 196, x + 11, 240), BONE);
            b.part(poly(x + s * 14 - 7, 250, x + s * 42, 216, x + s * 14 + 9, 258), BONE);
            // Wielki róg.
            b.part(blob(135 + s * 40, 92, 135 + s * 72, 88, 135 + s * 98, 62, 135 + s * 98, 14, 135 + s * 116, 58, 135 + s * 108, 100, 135 + s * 76, 122, 135 + s * 44, 122), BONE);
            for (int i = 0; i < 4; i++) curve(a(dark(BONE, 0.6), 170), 1.8, 135 + s * (58 + i * 13), 92 - i * 7, 135 + s * (64 + i * 14), 104 - i * 5, 135 + s * (62 + i * 15), 119 - i * 8);
        }
        Shape helm = blob(84, 140, 84, 92, 108, 62, 135, 54, 162, 62, 186, 92, 186, 140, 178, 186, 154, 222, 135, 230, 116, 222, 92, 186);
        b.part(helm, red);
        soft(helm, 180, 160, 60, new Color(30, 0, 10, 170));
        soft(helm, 112, 86, 34, new Color(255, 170, 140, 130));
        b.part(poly(128, 46, 135, 22, 142, 46, 143, 124, 135, 146, 127, 124), dark(red, 0.2));
        b.part(poly(94, 122, 127, 138, 126, 158, 100, 148), INK);
        b.part(poly(176, 122, 143, 138, 144, 158, 170, 148), INK);
        for (int s : new int[] {-1, 1}) {
            b.glow(135 + s * 21, 143, 20, new Color(0xFFB030));
            b.dot(135 + s * 21, 143, 3.6, Color.WHITE);
            curve(GOLD, 3, 135 + s * 46, 118, 135 + s * 22, 128, 135 + s * 7, 138);
        }
        for (int i = -2; i <= 2; i++) b.part(blob(135 + i * 12 - 3, 172 + Math.abs(i) * -2, 135 + i * 12 + 3, 172 + Math.abs(i) * -2, 135 + i * 10 + 2.4, 206 - Math.abs(i) * 5, 135 + i * 10 - 2.4, 206 - Math.abs(i) * 5), INK);
        curve(dark(dark, 0.4), 2, 96, 164, 135, 176, 174, 164);
        for (int s : new int[] {-1, 1}) b.part(poly(135 + s * 46, 172, 135 + s * 68, 186, 135 + s * 40, 192), BONE);
    }

    private void mystic() {
        back(new Color(0x2A5A62), new Color(0x0C1220));
        for (double[] p : new double[][] {{36, 70, 26}, {232, 96, 30}, {52, 210, 22}, {216, 34, 18}}) { g.setPaint(new RadialGradientPaint((float) p[0], (float) p[1], (float) p[2], new float[] {0, 1}, new Color[] {new Color(70, 215, 230, 90), new Color(70, 215, 230, 0)})); g.fill(oval(p[0], p[1], p[2], p[2])); }
        Color blue = new Color(0x2F559E);
        b.part(blob(8, 340, 26, 262, 74, 226, 135, 236, 196, 226, 244, 262, 262, 340), dark(blue, 0.1));
        Shape hood = blob(62, 214, 60, 140, 78, 78, 112, 38, 140, 22, 166, 42, 194, 82, 210, 144, 208, 214, 176, 250, 135, 264, 94, 250);
        b.part(hood, blue);
        soft(hood, 200, 170, 70, new Color(6, 8, 30, 170));
        soft(hood, 104, 80, 44, new Color(170, 200, 255, 120));
        strands(a(dark(blue, 0.6), 190), 2.4, new double[] {138, 30, 100, 70, 80, 130, 72, 176, 82, 228}, new double[] {142, 30, 180, 74, 194, 134, 200, 180, 190, 226});
        Shape hole = blob(88, 190, 84, 142, 98, 98, 135, 70, 172, 98, 186, 142, 182, 190, 160, 224, 135, 234, 110, 224);
        b.part(hole, dark(blue, 0.45));
        Shape deep = blob(95, 186, 92, 144, 104, 106, 135, 82, 166, 106, 178, 144, 175, 186, 156, 216, 135, 224, 114, 216);
        g.setPaint(new RadialGradientPaint(135, 150, 76, new float[] {0, 1}, new Color[] {new Color(0x14222E), new Color(0x05070F)}));
        g.fill(deep);
        // Ledwie widoczne rysy.
        curve(new Color(80, 215, 225, 60), 2, 130, 142, 131, 164, 126, 172, 132, 178, 139, 174);
        curve(new Color(80, 215, 225, 45), 2, 120, 194, 135, 190, 150, 194);
        curve(new Color(80, 215, 225, 40), 2.4, 104, 168, 108, 192, 124, 208);
        for (int s : new int[] {-1, 1}) {
            double x = 135 + s * 20;
            b.glow(x, 148, 25, new Color(0x2AD8E8));
            g.setColor(new Color(0xE6FFFF));
            g.fill(poly(x - s * 11, 153, x, 143, x + s * 13, 141, x + s * 4, 153));
        }
        b.part(oval(135, 268, 21, 21), GOLD);
        b.part(oval(135, 268, 16, 16), dark(blue, 0.45));
        curve(new Color(0xFFE08A), 4, 128.5, 263, 129, 256.5, 135, 256.5, 142.5, 257, 141, 264, 135, 267, 135, 272);
        b.dot(135, 278.5, 2.5, new Color(0xFFE08A));
    }

    // --- części wspólne ---

    private static Color c(int rgb) {
        return new Color(rgb);
    }

    private void neck(Color skin) {
        b.part(blob(108, 178, 162, 178, 170, 232, 135, 250, 100, 232), dark(skin, 0.16));
    }

    private void cape(Color c) {
        b.part(blob(2, 340, 14, 252, 66, 212, 135, 232, 204, 212, 256, 252, 268, 340), c);
    }

    private static Shape torso() {
        return blob(18, 344, 32, 266, 74, 234, 110, 224, 135, 244, 160, 224, 196, 234, 238, 266, 252, 344);
    }

    private void robe(Color c, Color trim) {
        b.part(torso(), c);
        b.part(poly(106, 216, 135, 280, 96, 262, 76, 232), trim);
        b.part(poly(164, 216, 135, 280, 174, 262, 194, 232), trim);
        for (int s : new int[] {-1, 1}) strands(a(dark(c, 0.55), 160), 2, new double[] {135 + s * 74, 262, 135 + s * 68, 290, 135 + s * 72, 314}, new double[] {135 + s * 26, 276, 135 + s * 22, 296, 135 + s * 25, 314});
    }

    private void leather(Color c, Color trim) {
        robe(c, dark(c, 0.3));
        for (int i = 0; i < 4; i++) for (int s : new int[] {-1, 1}) b.part(oval(135 + s * (50 + i * 16), 282 - (i % 2) * 14, 3.4, 3.4), trim);
    }

    private void bare(Color skin) {
        b.part(torso(), skin);
        for (int s : new int[] {-1, 1}) {
            strands(a(dark(skin, 0.5), 170), 2.2, new double[] {135 + s * 12, 256, 135 + s * 40, 248, 135 + s * 70, 252}, new double[] {135 + s * 4, 300, 135 + s * 36, 318, 135 + s * 66, 292}, new double[] {135 + s * 78, 312, 135 + s * 74, 294, 135 + s * 82, 276});
        }
        curve(a(dark(skin, 0.5), 150), 2, 135, 262, 134, 285, 135, 312);
    }

    private void plate(Color metal, Color trim) {
        b.part(blob(14, 340, 40, 256, 100, 232, 135, 250, 170, 232, 230, 256, 256, 340), metal);
        b.part(blob(96, 238, 102, 214, 135, 236, 168, 214, 174, 238, 135, 268), light(metal, 0.25));
        curve(trim, 3, 99, 236, 135, 266, 171, 236);
        for (int s : new int[] {-1, 1}) {
            double x = 135 + s * 88;
            b.part(blob(x - 46, 290, x - 42, 258, x - 8, 238, x + 26, 244, x + 44, 268, x + 46, 294, x, 284), metal);
            b.part(blob(x - 46, 318, x - 44, 288, x, 276, x + 44, 288, x + 46, 318), dark(metal, 0.08));
            curve(trim, 3, x - 44, 289, x, 276, x + 44, 291);
        }
    }

    private void mail(Color cloth, Color trim) {
        Color steel = c(0x8E98A6);
        Shape t = torso();
        b.part(t, steel);
        Shape old = g.getClip();
        g.clip(t);
        for (int y = 0; y < 13; y++) for (int x = 0; x < 34; x++) curve(a(dark(steel, 0.65), 170), 1.1, 8 + x * 8 + y % 2 * 4, 226 + y * 7, 12 + x * 8 + y % 2 * 4, 233 + y * 7, 16 + x * 8 + y % 2 * 4, 226 + y * 7);
        g.setClip(old);
        b.part(blob(70, 344, 76, 262, 92, 246, 135, 284, 178, 246, 194, 262, 200, 344), cloth);
        curve(trim, 3, 82, 258, 100, 262, 135, 286, 170, 262, 188, 258);
    }

    private void longHair(Color hair) {
        b.part(blob(70, 120, 78, 66, 108, 40, 135, 36, 164, 40, 194, 66, 200, 120, 206, 180, 212, 238, 172, 236, 98, 236, 58, 238, 64, 180), dark(hair, 0.25));
        for (int s : new int[] {-1, 1}) strands(a(dark(hair, 0.6), 150), 1.8, new double[] {135 + s * 58, 120, 135 + s * 60, 180, 135 + s * 66, 230}, new double[] {135 + s * 50, 160, 135 + s * 52, 200, 135 + s * 54, 232});
    }

    /** Włosy z przedziałkiem, opadające po bokach twarzy do wysokości end. */
    private void parted(Color hair, double end) {
        for (int s : new int[] {-1, 1}) {
            b.part(blob(135, 54, 135 + s * 18, 62, 135 + s * 36, 82, 135 + s * 46, 112, 135 + s * 49, 140, 135 + s * 55, (140 + end) / 2, 135 + s * 56, end, 135 + s * 72, end + 4, 135 + s * 73, (140 + end) / 2, 135 + s * 66, 108, 135 + s * 53, 64, 135 + s * 27, 40, 135 - s, 38), hair);
            strands(a(dark(hair, 0.5), 170), 1.8, new double[] {135 + s * 8, 46, 135 + s * 46, 66, 135 + s * 55, 126, 135 + s * 59, (128 + end) / 2, 135 + s * 62, end - 4}, new double[] {135 + s * 14, 42, 135 + s * 58, 66, 135 + s * 62, 124, 135 + s * 65, (128 + end) / 2, 135 + s * 67, end - 8});
            strands(a(light(hair, 0.6), 120), 2.4, new double[] {135 + s * 16, 50, 135 + s * 42, 66, 135 + s * 50, 104});
        }
    }

    private void shortHair(Color hair) {
        b.part(blob(80, 138, 74, 104, 88, 64, 118, 44, 152, 42, 184, 62, 196, 100, 190, 138, 183, 116, 172, 94, 150, 88, 120, 92, 98, 98, 88, 118), hair);
        strands(a(dark(hair, 0.5), 160), 1.8, new double[] {150, 48, 116, 56, 92, 92}, new double[] {152, 50, 130, 64, 118, 88}, new double[] {156, 50, 172, 66, 182, 100});
        strands(a(light(hair, 0.6), 110), 2.4, new double[] {130, 52, 108, 62, 96, 82});
    }

    /** Rozwiane kosmyki; wind przesuwa końce w lewo. */
    private void wildHair(Color hair, double wind) {
        double[][] tips = {{52, 196}, {38, 156}, {34, 112}, {48, 68}, {82, 34}, {122, 16}, {164, 20}, {202, 44}, {224, 84}, {226, 128}, {212, 170}};
        Path2D q = new Path2D.Double();
        q.moveTo(92, 206);
        for (int i = 0; i < tips.length; i++) {
            double t = Math.toRadians(150 + i * 24);
            double ex = tips[i][0] - wind * (i < 5 ? 1 : 0.5), ey = tips[i][1];
            q.quadTo((ex + 135) / 2 - 6, (ey + 120) / 2 + 22, ex, ey);
            q.quadTo((ex + 135) / 2, (ey + 120) / 2 - 8, 135 + 62 * Math.cos(t), 118 + 66 * Math.sin(t));
        }
        q.lineTo(178, 206);
        q.closePath();
        b.part(q, dark(hair, 0.12));
    }

    private void ears(Color skin, double half) {
        for (int s : new int[] {-1, 1}) {
            b.part(oval(135 + s * (half + 1), 146, 7, 13), dark(skin, 0.08));
            curve(a(dark(skin, 0.6), 150), 1.4, 135 + s * (half + 3), 138, 135 + s * (half + 7), 146, 135 + s * (half + 2), 153);
        }
    }

    private void elfEars(Color skin, double half) {
        for (int s : new int[] {-1, 1}) {
            b.part(poly(135 + s * (half - 4), 130, 135 + s * (half + 16), 122, 135 + s * (half + 40), 98, 135 + s * (half + 22), 142, 135 + s * (half - 3), 162), dark(skin, 0.06));
            curve(a(dark(skin, 0.6), 150), 1.5, 135 + s * (half + 3), 146, 135 + s * (half + 16), 134, 135 + s * (half + 28), 112);
        }
    }

    /** Twarz: woman wybiera drobniejsze rysy, mood obniża (groźny) albo unosi brwi, smile unosi kąciki ust. */
    private void head(Color skin, boolean woman, Color iris, Color brow, double mood, double smile, Runnable beard) {
        double half = woman ? 47 : 51, chin = woman ? 196 : 203, dx = woman ? 21 : 22;
        Shape f = face(skin, 135, 66, chin, half, woman ? 29 : 38);
        if (woman) for (int s : new int[] {-1, 1}) soft(f, 135 + s * 29, 163, 18, new Color(230, 100, 90, 80));
        if (beard != null) beard.run();
        for (int s : new int[] {-1, 1}) {
            double x = 135 + s * dx;
            eye(x, 137, woman ? 14 : 13, woman ? 9.6 : 7.4, iris);
            curve(dark(brow, 0.3), woman ? 3 : 5, x - s * 15, 121 + mood, x, 112 - mood * 0.3, x + s * 17, 120 - mood * 0.5);
            if (woman) curve(c(0x2A1C22), 2, x + s * 13, 137, x + s * 16, 134, x + s * 19, 131);
        }
        nose(135, 163, woman ? 18 : 26, woman ? 5 : 8, skin);
        mouth(135, woman ? 177 : 181, woman ? 12 : 15, smile, woman ? c(0xC8545A) : dark(mix(skin, c(0xA04038), 0.5), 0.05));
    }

    private void wrinkles(Color skin) {
        Color w = a(dark(skin, 0.5), 130);
        strands(w, 1.6, new double[] {106, 96, 135, 90, 164, 96}, new double[] {112, 86, 135, 81, 158, 86});
        for (int s : new int[] {-1, 1}) strands(w, 1.5, new double[] {135 + s * 13, 164, 135 + s * 24, 172, 135 + s * 24, 184}, new double[] {135 + s * 12, 149, 135 + s * 22, 153, 135 + s * 32, 149}, new double[] {135 + s * 38, 138, 135 + s * 42, 141, 135 + s * 45, 146});
    }

    private void fullBeard(Color hair, double end) {
        b.part(blob(83, 140, 92, 164, 110, 172, 135, 168, 160, 172, 178, 164, 187, 140, 190, 182, 176, (190 + end) / 2, 135, end, 94, (190 + end) / 2, 80, 182), hair);
        for (int i = -3; i <= 3; i++) curve(a(dark(hair, 0.45), 150), 1.8, 135 + i * 13, 194 - Math.abs(i) * 4, 135 + i * 13, (200 + end) / 2 - Math.abs(i) * 4, 135 + i * 7, end - 8 - Math.abs(i) * 9);
    }

    private void moustache(Color hair, double curl) {
        for (int s : new int[] {-1, 1}) b.part(blob(135, 169, 135 + s * 14, 168, 135 + s * 27, 178 - curl * 0.2, 135 + s * (31 + curl * 0.5), 188 - curl, 135 + s * 21, 184, 135 + s * 8, 177, 135, 176), hair);
    }

    private void goatee(Color hair) {
        b.part(blob(118, 192, 135, 189, 152, 192, 150, 210, 135, 222, 120, 210), hair);
        for (int s : new int[] {-1, 1}) curve(hair, 4, 135 + s * 3, 172, 135 + s * 20, 172, 135 + s * 20, 184, 135 + s * 20, 192, 135 + s * 14, 197);
        strands(a(dark(hair, 0.5), 150), 1.4, new double[] {128, 196, 128, 206, 131, 215}, new double[] {141, 196, 142, 206, 138, 215});
    }

    private void feather(double x, double y, double angle, double length, Color c) {
        b.turn(x, y, angle, 1, () -> {
            double w = length * 0.17;
            b.part(blob(0, 0, -w, -length * 0.35, -w * 0.8, -length * 0.75, 0, -length, w * 0.8, -length * 0.75, w, -length * 0.35), c);
            curve(a(dark(c, 0.5), 180), 1.6, 0, 2, 1, -length / 2, 0, -length * 0.92);
            for (int i = 1; i < 5; i++) for (int s : new int[] {-1, 1}) curve(a(dark(c, 0.4), 120), 1, 0, -length * i * 0.17, s * w * 0.5, -length * (i * 0.17 + 0.05), s * w * 0.75, -length * (i * 0.17 + 0.09));
        });
    }

    /** Hełm z odkrytą twarzą; cheeks: osłony policzków. */
    private void helmet(Color metal, Color trim, boolean cheeks) {
        if (cheeks) for (int s : new int[] {-1, 1}) b.part(blob(135 + s * 57, 108, 135 + s * 38, 112, 135 + s * 41, 146, 135 + s * 32, 182, 135 + s * 46, 188, 135 + s * 59, 150), metal);
        b.part(blob(76, 116, 78, 76, 104, 46, 135, 38, 166, 46, 192, 76, 194, 116, 164, 106, 135, 103, 106, 106), metal);
        b.part(blob(74, 122, 76, 106, 104, 96, 135, 93, 166, 96, 194, 106, 196, 122, 164, 110, 135, 107, 106, 110), trim);
        for (int i = -3; i <= 3; i++) b.dot(135 + i * 17, 100 + Math.abs(i) * 2.4, 2, dark(trim, 0.6));
        curve(a(Color.WHITE, 130), 4, 94, 84, 102, 60, 124, 50);
    }

    private void turban(Color c, boolean spike) {
        b.part(blob(184, 92, 204, 104, 210, 150, 204, 208, 188, 214, 186, 160), dark(c, 0.2));
        if (spike) b.part(poly(126, 46, 135, 14, 144, 46), c(0xB4BECB));
        b.part(blob(74, 114, 70, 78, 96, 44, 138, 32, 180, 46, 202, 82, 197, 116, 166, 101, 135, 96, 104, 102), c);
        strands(a(dark(c, 0.5), 180), 2.4, new double[] {76, 96, 120, 60, 188, 56}, new double[] {82, 108, 130, 74, 198, 80}, new double[] {80, 74, 120, 44, 164, 42}, new double[] {112, 100, 156, 84, 198, 100});
        strands(a(Color.WHITE, 110), 3, new double[] {90, 76, 116, 54, 146, 48});
    }

    private void gem(double x, double y, double r, Color c) {
        b.part(oval(x, y, r + 3.4, r + 4), GOLD);
        b.part(oval(x, y, r, r + 0.6), c);
        b.dot(x - r * 0.3, y - r * 0.35, r * 0.28, Color.WHITE);
    }

    private void hoop(double x, double y, double r, Color c) {
        g.setColor(dark(c, 0.7));
        g.setStroke(new BasicStroke(5));
        g.draw(oval(x, y, r, r));
        g.setColor(c);
        g.setStroke(new BasicStroke(3));
        g.draw(oval(x, y, r, r));
    }

    private void band(Color c, double width) {
        curve(dark(c, 0.7), width + 2.4, 85, 112, 135, 96, 185, 112);
        curve(c, width, 85, 112, 135, 96, 185, 112);
    }

    private void patch(int side) {
        double x = 135 + side * 22;
        curve(INK, 3.4, 135 - side * 48, 104, 135, 116, x, 128, 135 + side * 40, 134, 135 + side * 51, 140);
        b.part(blob(x - 17, 128, x, 122, x + 17, 128, x + 13, 146, x, 153, x - 13, 146), c(0x2A2430));
    }

    private void scar(double x, double top, double bottom) {
        curve(c(0x8E3A34), 3, x - 4, top, x + 3, (top + bottom) / 2, x, bottom);
        for (int i = 1; i < 5; i++) curve(c(0x8E3A34), 1.6, x - 5, top + (bottom - top) * i / 5, x, top + (bottom - top) * i / 5 - 1, x + 6, top + (bottom - top) * i / 5 - 2);
    }

    private void bolt(double x, double y, double turn, double k) {
        b.glow(x, y, 26 * k, c(0x9CB8FF));
        b.turn(x, y, turn, k, () -> b.rod(c(0xF4F8FF), 3, 6, -30, -8, -5, 6, -3, -7, 28));
    }

    private void staffTop(double x, double y, Color power) {
        b.rod(WOOD, 7, x, y + 20, x + 3, 320);
        b.glow(x, y, 34, power);
        curve(GOLD, 6, x, y + 22, x - 20, y + 10, x - 11, y - 14);
        curve(GOLD, 6, x, y + 22, x + 20, y + 10, x + 11, y - 14);
        b.part(oval(x, y - 1, 9, 9), power);
    }

    // --- chwała 0 ---

    private void brax() {
        back(c(0x9A6A3A), c(0x2E1A18));
        Color skin = c(0xE8AE86), beard = c(0xF2EFE8);
        robe(c(0xB8322E), GOLD);
        ears(skin, 55);
        for (int s : new int[] {-1, 1}) b.part(blob(135 + s * 48, 88, 135 + s * 74, 84, 135 + s * 92, 60, 135 + s * 92, 22, 135 + s * 106, 58, 135 + s * 98, 94, 135 + s * 74, 110, 135 + s * 50, 108), BONE);
        face(skin, 135, 74, 206, 56, 44);
        fullBeard(beard, 296);
        eye(112, 137, 15, 11.5, c(0x4A7AA8));
        eye(158, 138, 13, 7.5, c(0x4A7AA8));
        curve(beard, 9, 92, 120, 108, 106, 127, 120);
        curve(beard, 9, 143, 126, 160, 120, 178, 124);
        b.part(blob(121, 162, 126, 148, 135, 144, 144, 148, 150, 162, 135, 170), light(c(0xD88A6A), 0.1));
        moustache(beard, 0);
        g.setColor(c(0x5A2420));
        g.fill(blob(120, 186, 135, 183, 150, 186, 135, 198));
        for (int i = 0; i < 4; i++) b.tooth(122 + i * 7, 185, 128 + i * 7, 185, 125 + i * 7, 190);
        helmet(c(0xA8B2BE), GOLD, false);
        hoop(195, 172, 10, GOLD);
    }

    private void gunther() {
        back(c(0x7A9AB8), c(0x22324A));
        Color skin = c(0xE2A878), hair = c(0xE0B858);
        longHair(hair);
        neck(skin);
        bare(skin);
        head(skin, false, c(0x3F78C8), hair, 5, -1.5, () -> fullBeard(hair, 244));
        moustache(hair, 0);
        helmet(c(0xB4BECB), GOLD, false);
        for (int s : new int[] {-1, 1}) for (int i = 3; i >= 0; i--) feather(135 + s * 56, 104 - i * 3, s * (8 + i * 17), 88 - i * 11, c(0xF6F4EE));
        for (int i = -5; i <= 5; i++) b.part(oval(135 + i * 13, 276 - i * i * 1.1, 8, 7), GOLD);
        gem(135, 286, 8, c(0xC03A2E));
    }

    private void zaldron() {
        back(c(0x5A6A9A), c(0x1C2038));
        for (double[] p : new double[][] {{36, 52, 5}, {228, 70, 6}, {58, 130, 3}, {214, 26, 3}, {240, 160, 4}}) b.glow(p[0], p[1], p[2] * 2, c(0xBCD4FF));
        Color skin = c(0xE8C0A0), grey = c(0xC4C6CC);
        neck(skin);
        robe(c(0x3A5FA8), c(0xDDE4F0));
        ears(skin, 51);
        for (int s : new int[] {-1, 1}) b.part(blob(135 + s * 48, 112, 135 + s * 62, 118, 135 + s * 64, 146, 135 + s * 54, 168, 135 + s * 48, 140), grey);
        head(skin, false, c(0x6A8AB8), grey, -2, 1.5, () -> fullBeard(grey, 304));
        wrinkles(skin);
        moustache(grey, 0);
        for (int s : new int[] {-1, 1}) curve(grey, 8, 135 + s * 8, 122, 135 + s * 22, 110, 135 + s * 42, 120);
    }

    private void bshan() {
        back(c(0xD8A860), c(0x6A3A30));
        Color skin = c(0xC98F5F), hair = c(0x2E2420);
        neck(skin);
        robe(c(0x3468B8), c(0x24488A));
        ears(skin, 51);
        head(skin, false, c(0x5A3A20), hair, 3, 1.5, null);
        moustache(hair, 14);
        for (int s : new int[] {-1, 1}) curve(hair, 3.4, 135 + s * 33, 178, 135 + s * 46, 174, 135 + s * 41, 163);
        b.part(blob(125, 194, 135, 191, 145, 194, 141, 212, 135, 222, 129, 212), hair);
        turban(c(0x7A6690), true);
        gem(135, 278, 11, c(0xE8A23A));
    }

    private void rakir() {
        back(c(0x7A9A5A), c(0x24341E));
        Color skin = c(0xC98F63), hair = c(0x241E20);
        longHair(hair);
        neck(skin);
        bare(skin);
        head(skin, false, c(0x6A4A2A), hair, 5, -1, null);
        parted(hair, 236);
        band(c(0xB8563A), 6);
        curve(LEATHER, 3, 100, 246, 135, 286, 170, 246);
        for (int i = -1; i < 2; i++) b.tooth(130 + i * 13, 266 - Math.abs(i) * 5, 140 + i * 13, 266 - Math.abs(i) * 5, 135 + i * 13, 286 - Math.abs(i) * 5);
        // Sokół na ramieniu.
        b.part(blob(214, 262, 206, 226, 212, 194, 228, 184, 242, 196, 246, 228, 236, 262), c(0xE8DCC4));
        b.part(blob(230, 192, 246, 200, 256, 236, 250, 282, 238, 262, 230, 226), c(0x7A5232));
        for (int i = 0; i < 6; i++) b.dot(218 + i % 2 * 9, 218 + i * 6, 2, c(0x7A5232));
        b.part(oval(224, 186, 16, 14), c(0x7A5232));
        b.part(poly(211, 184, 200, 190, 206, 199, 214, 194), GOLD);
        b.dot(219, 184, 3.4, c(0xFFD040));
        b.dot(218.6, 184, 1.7, INK);
    }

    private void valana() {
        back(c(0xC88A4A), c(0x4A2430));
        Color skin = c(0xF6D4B8), hair = c(0xC8452A);
        longHair(hair);
        neck(skin);
        robe(c(0x4EA644), GOLD);
        head(skin, true, c(0x3E9A5A), hair, -1, 4, null);
        parted(hair, 226);
        for (double[] p : new double[][] {{112, 156}, {118, 160}, {106, 160}, {152, 160}, {158, 156}, {164, 160}}) b.dot(p[0], p[1], 1.2, c(0xC88A62));
        // Lutnia.
        b.turn(214, 282, 24, 1, () -> {
            b.part(box(-6, -96, 12, 90), LEATHER);
            b.part(blob(-9, -96, 9, -96, 14, -122, -4, -126), LEATHER);
            b.part(oval(0, 26, 36, 42), c(0xC98A42));
            b.part(oval(0, 14, 11, 11), INK);
            for (int i = -1; i < 2; i++) b.line(BONE, 1.2, i * 3, -98, i * 3, 40);
        });
    }

    private void bahgtru() {
        back(c(0xA8A0D0), c(0x3A2A4A));
        Color skin = c(0xE2A698), brow = c(0x8E8E90);
        b.part(blob(88, 180, 182, 180, 194, 236, 135, 254, 76, 236), dark(skin, 0.2));
        robe(c(0x74408E), GOLD);
        elfEars(skin, 58);
        Shape f = blob(76, 134, 86, 98, 110, 76, 135, 71, 160, 76, 184, 98, 194, 134, 200, 178, 188, 212, 162, 226, 135, 230, 108, 226, 82, 212, 70, 178);
        b.part(f, skin);
        soft(f, 202, 164, 60, a(dark(skin, 0.6), 150));
        soft(f, 112, 98, 36, a(light(skin, 0.6), 130));
        for (int s : new int[] {-1, 1}) soft(f, 135 + s * 44, 176, 26, a(c(0xD0605A), 90));
        for (int s : new int[] {-1, 1}) {
            double x = 135 + s * 27;
            b.part(blob(x - 16, 130, x, 122, x + 16, 130, x, 142), dark(skin, 0.6));
            b.glow(x, 132, 12, c(0xFF3A2A));
            b.dot(x, 132, 3, c(0xFFE0B0));
            b.part(blob(135 + s * 6, 126, 135 + s * 10, 114, 135 + s * 34, 106, 135 + s * 54, 117, 135 + s * 34, 119), brow);
            curve(a(dark(skin, 0.6), 140), 1.8, x - 11, 146, x, 151, x + 12, 145);
        }
        // Szeroki, zadarty ryj.
        for (int i = 0; i < 3; i++) curve(a(dark(skin, 0.6), 150), 1.8, 122, 136 - i * 7, 135, 132 - i * 7, 148, 136 - i * 7);
        Shape snout = blob(103, 168, 108, 149, 122, 141, 135, 139, 148, 141, 162, 149, 167, 168, 158, 182, 135, 186, 112, 182);
        b.part(snout, mix(skin, c(0xE07A78), 0.35));
        soft(snout, 124, 150, 20, a(Color.WHITE, 110));
        for (int s : new int[] {-1, 1}) b.part(blob(135 + s * 7, 168, 135 + s * 11, 156, 135 + s * 20, 157, 135 + s * 22, 168, 135 + s * 14, 175), c(0x4A1A22));
        g.setColor(c(0x4A1A1A));
        g.fill(blob(96, 198, 135, 191, 174, 198, 135, 208));
        for (int i = 0; i < 6; i++) b.tooth(108 + i * 9.4, 204, 114.6 + i * 9.4, 204, 111 + i * 9.4, 197);
        b.tooth(93, 206, 107, 207, 96, 174);
        b.tooth(177, 206, 163, 207, 174, 174);
        curve(a(dark(skin, 0.6), 170), 2.4, 92, 205, 135, 217, 178, 205);
        curve(c(0xA04A48), 2, 160, 84, 168, 92, 170, 102);
    }

    private void serena() {
        back(c(0x9CC4E0), c(0x4A5A86));
        Color skin = c(0xF4D0B0), hair = c(0x2A242E), beret = c(0x5A3A34);
        b.part(blob(84, 96, 135, 60, 186, 96, 194, 140, 190, 186, 170, 200, 100, 200, 80, 186, 76, 140), dark(hair, 0.2));
        neck(skin);
        robe(c(0x7E4AA0), GOLD);
        head(skin, true, c(0x5A4A9A), hair, -2, 3, null);
        for (int s : new int[] {-1, 1}) {
            b.part(blob(135 + s * 14, 84, 135 + s * 34, 92, 135 + s * 45, 114, 135 + s * 46, 150, 135 + s * 44, 186, 135 + s * 60, 190, 135 + s * 63, 150, 135 + s * 60, 104, 135 + s * 42, 74), hair);
            strands(a(light(hair, 0.5), 130), 2, new double[] {135 + s * 42, 92, 135 + s * 56, 120, 135 + s * 54, 176});
            hoop(135 + s * 45, 194, 6, GOLD);
        }
        Shape hat = blob(78, 100, 56, 80, 62, 50, 98, 30, 146, 26, 188, 42, 200, 72, 192, 98, 164, 86, 135, 82, 104, 86);
        b.part(hat, beret);
        soft(hat, 104, 48, 40, a(light(beret, 0.6), 130));
        soft(hat, 190, 84, 44, a(dark(beret, 0.6), 160));
        b.part(blob(80, 102, 104, 86, 135, 81, 166, 86, 190, 101, 188, 108, 164, 95, 135, 91, 106, 95, 82, 109), dark(beret, 0.35));
        curve(dark(beret, 0.4), 4, 134, 28, 136, 22, 141, 19);
        for (int i = -3; i <= 3; i++) b.part(oval(135 + i * 9, 236 - i * i * 1.7, 4.2, 4.2), c(0xC8506A));
        b.glow(135, 284, 24, c(0xFFF0B0));
        gem(135, 284, 8, c(0xF4F0D0));
    }

    private void shuri() {
        back(c(0x9ABA7A), c(0x2E4A3A));
        Color skin = c(0xC48A5A), hair = c(0xEBCB6A);
        for (int i = 0; i < 3; i++) {
            b.rod(WOOD, 3, 214 + i * 11, 250, 224 + i * 13, 164 + i * 7);
            feather(224 + i * 13, 178 + i * 7, 10, 26, c(0xE8E4DA));
        }
        wildHair(hair, 0);
        neck(skin);
        robe(c(0x86B8E0), c(0xE8F0F8));
        head(skin, true, c(0x4A8A5A), dark(hair, 0.3), 2, 2, null);
        shortHair(hair);
        band(c(0x2F62B5), 8);
        curve(LEATHER, 7, 66, 316, 130, 290, 206, 240);
    }

    private void theria() {
        back(c(0x4A5A7A), c(0x141824));
        Color skin = c(0xF4D4BC), hair = c(0x8CC8EC);
        longHair(hair);
        neck(skin);
        leather(c(0x2C5A98), c(0xD0D8E4));
        head(skin, true, c(0x4A6AC8), dark(hair, 0.35), 3, 3, null);
        parted(hair, 230);
        // Sztylet w pogotowiu.
        b.turn(222, 268, 14, 1, () -> {
            b.part(poly(-7, -14, 7, -14, 5, -64, 0, -82, -5, -64), STEEL);
            b.line(Color.WHITE, 1.6, 0, -18, 0, -72);
            b.part(box(-15, -14, 30, 6), GOLD);
            b.part(box(-5, -8, 10, 30), LEATHER);
        });
    }

    // --- chwała 5 ---

    private void greyfairer() {
        back(c(0x8AB06A), c(0x20381E));
        Color skin = c(0xE8B78E), hair = c(0xB08A4A), blue = c(0x2F6AC8);
        longHair(hair);
        neck(skin);
        robe(c(0x8658A4), c(0x6E9A4A));
        head(skin, false, c(0x4E9A4A), hair, 0, 1.5, () -> goatee(hair));
        parted(hair, 232);
        // Tatuaż przez prawe oko.
        strands(blue, 3, new double[] {104, 98, 116, 108, 111, 122}, new double[] {112, 148, 118, 158, 108, 172}, new double[] {112, 158, 102, 158, 98, 150}, new double[] {110, 106, 100, 108, 98, 118});
        for (int i = 0; i < 11; i++) {
            double t = -1.35 + i * 0.27;
            b.turn(135 + 62 * Math.sin(t), 112 - 40 * Math.cos(t), t * 48 + (i % 2 == 0 ? -24 : 24), 1, () -> {
                b.part(blob(0, 8, -9, -5, 0, -26, 9, -5), c(0x5DA03E));
                b.line(c(0x2E5A22), 1.4, 0, 5, 0, -20);
            });
        }
    }

    private void taki() {
        back(c(0xD8C0A0), c(0x5A4A6A));
        Color skin = c(0xF6E6D8), hair = c(0x3A7AD8);
        b.part(blob(128, 44, 142, 26, 176, 22, 212, 52, 224, 118, 214, 176, 202, 128, 186, 78, 160, 54), hair);
        strands(a(dark(hair, 0.5), 170), 2, new double[] {146, 38, 190, 44, 212, 140}, new double[] {150, 46, 184, 60, 206, 120});
        neck(skin);
        robe(c(0xC8643A), c(0xE8B84A));
        b.part(blob(6, 304, 18, 254, 54, 232, 88, 246, 94, 280, 50, 274), c(0x9AA6B4));
        curve(GOLD, 3, 14, 296, 48, 270, 92, 278);
        ears(skin, 51);
        head(skin, false, c(0x4A6A9A), dark(hair, 0.2), 1, 0.5, null);
        g.setColor(a(hair, 40));
        g.fill(blob(90, 104, 104, 78, 135, 68, 166, 78, 180, 104, 135, 92));
        for (int i = 0; i < 3; i++) {
            Color[] bands = {c(0xD0483A), c(0xF0C040), c(0x3E9A5A)};
            curve(bands[i], 4, 86, 116 - i * 4.4, 135, 101 - i * 4.4, 184, 116 - i * 4.4);
        }
        b.part(blob(108, 112, 110, 92, 135, 87, 160, 92, 162, 112, 135, 107), c(0xB4BECB));
        for (double x : new double[] {116, 154}) b.dot(x, 102, 2, c(0x59616E));
        b.part(oval(141, 42, 9, 6), GOLD);
    }

    private void reywind() {
        back(c(0x8A6A9A), c(0x2A2038));
        Color skin = c(0xE0AE86), steel = c(0x8A95A6);
        cape(c(0x7A2A34));
        neck(skin);
        plate(steel, c(0xD02A3A));
        head(skin, false, c(0x4A6A8A), c(0x5A3E28), 4, 0, null);
        helmet(steel, dark(steel, 0.25), true);
        // Biały ptak z rubinem na czole.
        for (int s : new int[] {-1, 1}) b.part(blob(135 + s * 3, 92, 135 + s * 20, 76, 135 + s * 46, 66, 135 + s * 38, 80, 135 + s * 42, 88, 135 + s * 28, 92, 135 + s * 28, 100, 135 + s * 8, 104), c(0xF6F4EE));
        b.part(blob(127, 104, 128, 84, 135, 70, 142, 84, 143, 104, 135, 118), c(0xF6F4EE));
        b.part(oval(135, 72, 7, 7), c(0xF6F4EE));
        b.part(poly(132, 76, 138, 76, 135, 84), GOLD);
        b.part(oval(135, 97, 6, 7), c(0xE0243A));
        b.dot(133, 94, 1.8, Color.WHITE);
        b.glow(238, 210, 32, c(0xB878FF));
    }

    private void malleus() {
        back(c(0xD8622A), c(0x3A0E18));
        Color skin = c(0xEAA486), hair = c(0xC8281E);
        for (double[] p : new double[][] {{34, 80, 24}, {238, 66, 28}, {28, 190, 18}, {244, 176, 20}}) b.glow(p[0], p[1], p[2], c(0xFF8A2A));
        wildHair(hair, 0);
        cape(c(0x6A3A90));
        neck(skin);
        robe(c(0x9A2430), GOLD);
        head(skin, false, c(0xFF3A1A), hair, 7, -1, () -> fullBeard(hair, 250));
        moustache(hair, 0);
        for (int s : new int[] {-1, 1}) {
            b.glow(135 + s * 22, 137, 13, c(0xFF4A2A));
            gem(135 + s * 60, 250, 7, c(0xFFB040));
        }
        shortHair(hair);
    }

    private void tumu() {
        back(c(0xD8B878), c(0x4A3A2E));
        Color skin = c(0x6E4630);
        neck(skin);
        robe(c(0xA6D49A), c(0x86B87A));
        ears(skin, 51);
        for (int i = 0; i < 4; i++) {
            curve(dark(GOLD, 0.7), 11, 99 - i * 2, 212 + i * 9, 135, 232 + i * 9, 171 + i * 2, 212 + i * 9);
            curve(light(GOLD, 0.15), 8, 99 - i * 2, 212 + i * 9, 135, 232 + i * 9, 171 + i * 2, 212 + i * 9);
        }
        head(skin, false, c(0x2E1A10), c(0x1E1612), 4, -0.5, null);
        turban(c(0x8CC4EA), false);
        b.rod(WOOD, 6, 238, 330, 234, 120);
        b.part(poly(224, 122, 234, 70, 245, 122, 234, 134), STEEL);
    }

    // --- chwała 10 ---

    private void jaer() {
        back(c(0xA8D4EC), c(0x3A5A8A));
        for (int i = 0; i < 5; i++) curve(new Color(255, 255, 255, 90), 3, 262, 40 + i * 52, 200, 20 + i * 52, 150, 44 + i * 52, 90, 70 + i * 52, 10, 40 + i * 52);
        Color skin = c(0xF6D8BC), hair = c(0xF0D070);
        wildHair(hair, 24);
        cape(c(0xC0322E));
        neck(skin);
        robe(c(0xD8E4F0), GOLD);
        elfEars(skin, 49);
        head(skin, false, c(0x4A9AD8), hair, 1, 1, null);
        b.part(blob(135, 64, 112, 74, 94, 96, 86, 126, 72, 150, 62, 128, 70, 84, 100, 46, 140, 38, 178, 52, 200, 92, 196, 132, 186, 112, 172, 84), hair);
        strands(a(dark(hair, 0.45), 160), 1.8, new double[] {150, 46, 100, 56, 74, 130}, new double[] {154, 52, 110, 62, 82, 126}, new double[] {158, 52, 184, 74, 192, 116});
        for (int s : new int[] {-1, 1}) b.part(blob(135, 100, 135 + s * 10, 90, 135 + s * 25, 86, 135 + s * 18, 98, 135 + s * 8, 106), c(0xE8F4FF));
        b.part(blob(131, 104, 131, 92, 135, 84, 139, 92, 139, 104, 135, 114), c(0x4FB8FF));
    }

    private void marcus() {
        back(c(0x8AB08A), c(0x1E3A2A));
        Color skin = c(0xE8B78E), hair = c(0xC23E1E), green = c(0x4E8038);
        cape(c(0x2F5AA0));
        neck(skin);
        robe(green, dark(green, 0.3));
        ears(skin, 51);
        for (int s : new int[] {-1, 1}) b.part(blob(135 + s * 46, 104, 135 + s * 60, 108, 135 + s * 62, 142, 135 + s * 52, 160, 135 + s * 47, 136), hair);
        head(skin, false, c(0x4E8A4A), hair, 1, 3, () -> fullBeard(hair, 238));
        moustache(hair, 4);
        feather(180, 86, 36, 104, c(0xF6F4EE));
        b.part(blob(72, 112, 86, 70, 122, 40, 160, 38, 190, 66, 200, 108, 168, 96, 135, 92, 104, 98), green);
        b.part(blob(66, 118, 72, 104, 104, 92, 135, 88, 168, 92, 200, 102, 214, 112, 172, 108, 135, 104, 100, 110), dark(green, 0.25));
    }

    /** Rycerz rasy Draconian, a za nim Doom Drake, na którym lata; ogniem zieje smok. */
    private void fang() {
        back(c(0xE0A060), c(0x3A1E3A));
        b.at(86, 262, 2.3, 2.3, () -> {
            Beasts drake = new Beasts(b);
            drake.wild = true;
            drake.dragon(c(0x7A4A9A), false);
        });
        b.turn(240, 97, 96, 1, () -> new Gear(b).flame(1.5));
        g.translate(-24, 0);
        Color skin = c(0x4E9A6A), steel = c(0xB4BECB);
        cape(c(0x2F62B5));
        neck(skin);
        for (int i = 0; i < 3; i++) curve(a(dark(skin, 0.6), 150), 1.8, 112, 210 + i * 8, 135, 219 + i * 8, 158, 210 + i * 8);
        plate(steel, GOLD);
        // Płetwy zamiast uszu.
        for (int s : new int[] {-1, 1}) {
            b.part(poly(135 + s * 46, 126, 135 + s * 82, 108, 135 + s * 72, 130, 135 + s * 84, 142, 135 + s * 68, 148, 135 + s * 72, 166, 135 + s * 46, 160), dark(skin, 0.15));
            curve(a(dark(skin, 0.6), 160), 1.6, 135 + s * 48, 140, 135 + s * 62, 136, 135 + s * 76, 140);
        }
        Shape f = blob(82, 126, 90, 88, 112, 70, 135, 66, 158, 70, 180, 88, 188, 126, 182, 158, 166, 190, 148, 208, 135, 211, 122, 208, 104, 190, 88, 158);
        b.part(f, skin);
        soft(f, 190, 150, 56, a(dark(skin, 0.6), 150));
        soft(f, 112, 100, 34, a(light(skin, 0.6), 120));
        for (int s : new int[] {-1, 1}) for (int i = 0; i < 5; i++) curve(a(dark(skin, 0.5), 150), 1.5, 135 + s * (34 + i % 2 * 8), 156 + i * 6, 135 + s * (38 + i % 2 * 8 - i), 162 + i * 6, 135 + s * (42 + i % 2 * 6 - i * 2), 156 + i * 6);
        // Krótki pysk, bardziej ludzki niż smoczy.
        b.part(blob(112, 172, 121, 152, 135, 140, 149, 152, 158, 172, 151, 188, 135, 192, 119, 188), light(skin, 0.12));
        for (int s : new int[] {-1, 1}) {
            double x = 135 + s * 23;
            b.glow(x, 136, 15, c(0xFF3A2A));
            eye(x, 136, 13, 7.6, c(0xE82A1E));
            b.part(blob(x - 1.4, 136, x, 129.6, x + 1.4, 136, x, 142.4), INK);
            curve(dark(skin, 0.5), 5.4, x - s * 16, 130, x, 119, x + s * 18, 119);
            b.dot(135 + s * 6, 160, 2.6, INK);
        }
        curve(dark(skin, 0.75), 2.4, 110, 178, 122, 184, 135, 180, 148, 184, 160, 178);
        for (int s : new int[] {-1, 1}) {
            b.tooth(135 + s * 13 - 3, 181, 135 + s * 13 + 3, 181, 135 + s * 13, 191);
            b.tooth(135 + s * 21 - 2, 179.6, 135 + s * 21 + 2, 179.6, 135 + s * 21, 186);
        }
        for (int s : new int[] {-1, 1}) b.part(blob(135 + s * 36, 78, 135 + s * 54, 58, 135 + s * 58, 16, 135 + s * 74, 52, 135 + s * 58, 88), BONE);
        helmet(steel, GOLD, false);
        b.part(poly(127, 98, 135, 52, 143, 98, 135, 122), GOLD);
    }

    private void morgana() {
        back(c(0x5A4A8A), c(0x120E20));
        b.glow(212, 62, 52, c(0xC8C8FF));
        g.setColor(c(0xF4F2E4));
        g.fill(oval(212, 62, 26, 26));
        Color skin = c(0xF8E0CC), hair = c(0xF0D880);
        longHair(hair);
        cape(c(0x4A2A62));
        neck(skin);
        robe(c(0x2E2838), c(0x7A4AB0));
        head(skin, true, c(0x8A4AD8), dark(hair, 0.4), 4, 3, null);
        parted(hair, 236);
        hoop(86, 186, 11, c(0xD8E0EA));
        hoop(184, 186, 11, c(0xD8E0EA));
        gem(135, 282, 8, c(0x9A4CFF));
    }

    private void aureus() {
        back(c(0xFFE8A0), c(0x8A5A1E));
        Color gold = c(0xF0C860);
        cape(c(0xB8862A));
        neck(gold);
        plate(c(0xE8BC4E), c(0xFFF4C8));
        ears(gold, 51);
        head(gold, false, c(0xD89A1E), c(0xC8962E), 0, 1, null);
        shortHair(c(0xF8DC7A));
        for (double[] p : new double[][] {{102, 92, 13}, {182, 254, 15}, {60, 262, 11}, {212, 66, 9}, {44, 96, 8}}) {
            double x = p[0], y = p[1], r = p[2], q = r * 0.16;
            g.setColor(new Color(255, 255, 255, 220));
            g.fill(poly(x, y - r, x + q, y - q, x + r, y, x + q, y + q, x, y + r, x - q, y + q, x - r, y, x - q, y - q));
        }
    }

    // --- chwała 20 ---

    private void ninja() {
        Color cloth = c(0x4A3426), skin = c(0xE8C090);
        b.rod(LEATHER, 9, 196, 236, 226, 160);
        b.part(oval(218, 180, 14, 7), GOLD);
        b.part(torso(), cloth);
        b.part(poly(100, 226, 135, 296, 88, 262, 74, 236), dark(cloth, 0.3));
        b.part(poly(170, 226, 135, 296, 182, 262, 196, 236), dark(cloth, 0.3));
        curve(dark(cloth, 0.6), 9, 74, 316, 136, 290, 204, 240);
        Shape f = blob(82, 130, 84, 84, 108, 56, 135, 48, 162, 56, 186, 84, 188, 130, 182, 176, 160, 212, 135, 222, 110, 212, 88, 176);
        b.part(f, cloth);
        soft(f, 190, 150, 56, new Color(10, 4, 10, 170));
        soft(f, 110, 84, 30, new Color(220, 180, 140, 90));
        b.part(blob(90, 138, 98, 122, 135, 124, 172, 122, 180, 138, 172, 154, 135, 152, 98, 154), skin);
        for (int s : new int[] {-1, 1}) {
            eye(135 + s * 22, 139, 14, 6.4, c(0x3A2418));
            curve(c(0x1E1612), 4, 135 + s * 7, 131, 135 + s * 22, 125, 135 + s * 40, 125);
        }
        strands(a(dark(cloth, 0.6), 190), 2, new double[] {92, 168, 135, 176, 178, 168}, new double[] {98, 188, 135, 198, 172, 188}, new double[] {90, 112, 135, 104, 180, 112}, new double[] {135, 158, 137, 172, 135, 184});
        for (int s : new int[] {-1, 1}) b.rod(GOLD, 4.4, 135 - s * 13, 74, 135 + s * 13, 98);
    }

    /** Shin Bo jest niewidzialny: 0 pokazuje go w całości, 1 rozpływa go w dymie, 2 zostawia obrys i oczy. */
    private void shinBo(int version) {
        back(c(0x5A5A6A), c(0x12121A));
        g.setColor(new Color(240, 230, 200, 60));
        g.fill(oval(66, 72, 34, 34));
        if (version == 0) {
            ninja();
            return;
        }
        // Obraz w rozdzielczości ekranu, żeby cienki obrys się nie strzępił.
        double k = Math.max(0.5, g.getTransform().getScaleX());
        int w = (int) Math.ceil(W * k), h = (int) Math.ceil(H * k), reach = Math.max(1, (int) Math.round(k));
        BufferedImage solid = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB), faint = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D d = solid.createGraphics();
        hints(d);
        d.scale(k, k);
        new Portraits(d).ninja();
        d.dispose();
        for (int y = reach; y < h - reach; y++) {
            for (int x = reach; x < w - reach; x++) {
                int p = solid.getRGB(x, y), alpha = p >>> 24;
                if (alpha < 8) continue;
                int near = Math.min(Math.min(solid.getRGB(x - reach, y) >>> 24, solid.getRGB(x + reach, y) >>> 24), Math.min(solid.getRGB(x, y - reach) >>> 24, solid.getRGB(x, y + reach) >>> 24));
                double edge = (alpha - Math.min(alpha, near)) / 255.0, px = x / k, py = y / k;
                // Falująca granica: z lewej cały, z prawej już tylko obrys.
                double seen = version == 2 ? 0 : Math.clamp((150 - px + (py - 150) * 0.16 + 11 * Math.sin(py * 0.11) + 5 * Math.sin(py * 0.31)) / 46 + 0.4, 0, 1);
                boolean eyes = version == 2 && Math.pow((px - 135) / 45, 4) + Math.pow((py - 138) / 16, 4) < 1;
                if (eyes) seen = 0.85;
                Color out = mix(mix(new Color(p), c(0xD8E4F4), 0.5 * (1 - seen)), Color.WHITE, edge * (1 - seen));
                double strength = seen + (1 - seen) * (0.14 + 0.6 * edge);
                faint.setRGB(x, y, (int) (alpha * strength) << 24 | out.getRGB() & 0xFFFFFF);
            }
        }
        g.drawImage(faint, new AffineTransform(1 / k, 0, 0, 1 / k, 0, 0), null);
        if (version == 1) for (double[] p : new double[][] {{176, 96, 34}, {196, 150, 40}, {180, 210, 36}, {214, 262, 44}, {160, 284, 30}, {220, 100, 26}}) {
            g.setPaint(new RadialGradientPaint((float) p[0], (float) p[1], (float) p[2], new float[] {0, 1}, new Color[] {new Color(200, 210, 230, 66), new Color(200, 210, 230, 0)}));
            g.fill(oval(p[0], p[1], p[2], p[2]));
        }
    }

    private void spyder() {
        back(c(0xB88A5A), c(0x3A2230));
        Color skin = c(0xE8B78E), hair = c(0x7A6450), hat = c(0x2F62B5);
        longHair(hair);
        neck(skin);
        robe(c(0x8E4AB8), c(0xE8D8F0));
        head(skin, false, c(0x6A5A3A), hair, 1, 4, () -> goatee(hair));
        parted(hair, 226);
        curve(dark(hair, 0.3), 5, 143, 114, 160, 102, 176, 114);
        feather(178, 84, 58, 116, c(0xFF8AB8));
        b.part(blob(84, 96, 88, 56, 116, 32, 156, 32, 184, 56, 188, 96, 135, 84), hat);
        b.part(blob(36, 112, 60, 92, 100, 88, 135, 84, 174, 86, 214, 88, 240, 104, 190, 108, 135, 104, 84, 110), hat);
        curve(GOLD, 5, 86, 88, 135, 74, 186, 86);
    }

    private void shalla() {
        back(c(0xC8A070), c(0x4A2A2A));
        Color skin = c(0xF0C8A6), hair = c(0xB8965A), steel = c(0xC4CEDA);
        longHair(hair);
        neck(skin);
        plate(steel, GOLD);
        head(skin, true, c(0x4A8A6A), dark(hair, 0.3), 5, 0.5, null);
        for (int i = 0; i < 15; i++) {
            double t = Math.toRadians(-84 + i * 12);
            b.turn(135 + 62 * Math.sin(t) * 0.9, 74 - 38 * Math.cos(t), Math.toDegrees(t), 1, () -> b.part(blob(-7, 6, -8, -24, 0, -34, 8, -24, 7, 6), c(0xC8322E)));
        }
        helmet(steel, GOLD, true);
    }

    private void yramrag() {
        back(c(0x5A5A9A), c(0x141028));
        bolt(36, 86, 14, 1.25);
        bolt(240, 112, -16, 1.3);
        Color skin = c(0xE0B898), hair = c(0xF4F4F6);
        wildHair(hair, 0);
        neck(skin);
        robe(c(0x6E3E98), c(0xD8C8FF));
        head(skin, false, c(0x7A8AE8), c(0xD8D8DE), 6, -1.5, null);
        wrinkles(skin);
        shortHair(hair);
        // Brak prawego oka, blizna przez powiekę.
        b.part(blob(97, 137, 113, 126, 129, 137, 113, 148), dark(skin, 0.14));
        curve(dark(skin, 0.65), 2.6, 100, 138, 113, 145, 126, 138);
        scar(110, 104, 174);
    }

    // --- chwała 40 ---

    private void dethStryke() {
        back(c(0x7A7A86), c(0x1E1E28));
        Color skin = c(0xD8A888), steel = c(0x7C8492), blue = c(0x24407E);
        for (int i = 0; i < 4; i++) feather(150 + i * 9, 58 + i * 6, 14 + i * 22, 92 - i * 7, i % 2 == 0 ? blue : light(blue, 0.12));
        neck(skin);
        plate(steel, dark(steel, 0.35));
        strands(a(dark(steel, 0.7), 190), 2, new double[] {40, 262, 50, 268, 54, 280}, new double[] {206, 256, 216, 268, 214, 278}, new double[] {116, 286, 128, 294, 132, 306}, new double[] {70, 300, 78, 304, 80, 312});
        head(skin, false, c(0x5A7088), c(0x4A4240), 7, -2, null);
        g.setColor(a(c(0x4A4240), 80));
        g.fill(blob(88, 164, 112, 170, 135, 168, 158, 170, 182, 164, 172, 192, 152, 203, 118, 203, 98, 192));
        mouth(135, 181, 15, -2, c(0xA0685A));
        nose(135, 163, 26, 8, skin);
        patch(1);
        scar(162, 152, 186);
        helmet(steel, dark(steel, 0.25), true);
    }

    private void elana() {
        back(c(0xF4ECD0), c(0x8A9AC0));
        b.glow(135, 110, 128, c(0xFFF4C8));
        Color skin = c(0xFBE4D0), hair = c(0xF8ECB8), blue = c(0x3A7AE8);
        longHair(hair);
        neck(skin);
        robe(c(0xF2EFE8), c(0xC8D8F0));
        head(skin, true, blue, dark(hair, 0.35), -2, 3, null);
        parted(hair, 236);
        curve(c(0x9CB4D8), 3, 88, 104, 135, 100, 182, 104);
        b.part(poly(135, 92, 142, 103, 135, 117, 128, 103), blue);
        for (int s : new int[] {-1, 1}) b.part(poly(135 + s * 46, 180, 135 + s * 50, 188, 135 + s * 46, 199, 135 + s * 42, 188), blue);
        curve(c(0x9CB4D8), 3, 104, 236, 135, 264, 166, 236);
        gem(135, 262, 7, blue);
    }

    private void roland() {
        back(c(0xD8D0B0), c(0x4A5A7A));
        Color skin = c(0xE8B78E), hair = c(0x6A4528);
        neck(skin);
        mail(c(0xF0EDE6), GOLD);
        ears(skin, 51);
        head(skin, false, c(0x4A78A8), hair, 1, 1.5, () -> goatee(hair));
        moustache(hair, 0);
        shortHair(hair);
        b.part(blob(196, 330, 198, 250, 232, 240, 268, 250, 270, 330), c(0x2F62B5));
        curve(c(0xB4BECB), 5, 198, 320, 199, 252, 234, 241, 262, 250, 270, 250);
        b.line(GOLD, 8, 236, 250, 236, 320);
        b.line(GOLD, 8, 206, 280, 272, 280);
    }

    private void mortu() {
        back(c(0x5A3A6A), c(0x0E0A16));
        Color plate = c(0x3E3E4A);
        cape(c(0x24202C));
        plate(plate, c(0x8A8A9A));
        for (int s : new int[] {-1, 1}) {
            // Zwinięty róg barana, od skroni na zewnątrz.
            double x = 135 + s * 44, y = 78, r = 16;
            for (int i = 0; i < 17; i++) {
                double t = Math.toRadians(-80 + i * 27), size = 32 - i * 1.3;
                double nx = 135 + s * (78 + size * Math.cos(t)), ny = 104 + size * Math.sin(t);
                double nr = 15 - i * 0.72;
                b.part(limb(x, y, r, nx, ny, nr), i % 2 == 0 ? BONE : dark(BONE, 0.12));
                x = nx;
                y = ny;
                r = nr;
            }
        }
        Shape helm = blob(86, 140, 86, 92, 108, 62, 135, 52, 162, 62, 184, 92, 184, 140, 178, 190, 156, 222, 135, 232, 114, 222, 92, 190);
        b.part(helm, plate);
        soft(helm, 182, 160, 60, new Color(0, 0, 8, 190));
        soft(helm, 112, 86, 30, new Color(200, 200, 230, 120));
        b.part(poly(128, 54, 142, 54, 142, 128, 135, 222, 128, 128), dark(plate, 0.3));
        b.part(blob(92, 138, 128, 132, 129, 146, 96, 152), INK);
        b.part(blob(178, 138, 142, 132, 141, 146, 174, 152), INK);
        for (int s : new int[] {-1, 1}) {
            b.glow(135 + s * 23, 142, 12, c(0xFF4A2A));
            for (int i = 0; i < 4; i++) b.dot(135 + s * (17 + i % 2 * 9), 172 + i * 10, 3, INK);
        }
    }

    private void ravashack() {
        back(c(0x4A6A4A), c(0x100E1A));
        for (double[] p : new double[][] {{36, 90, 30}, {238, 150, 36}, {48, 212, 24}}) {
            g.setPaint(new RadialGradientPaint((float) p[0], (float) p[1], (float) p[2], new float[] {0, 1}, new Color[] {new Color(140, 255, 106, 100), new Color(140, 255, 106, 0)}));
            g.fill(oval(p[0], p[1], p[2], p[2]));
        }
        Color skin = c(0xC8C4A8), hair = c(0xF2F2F0);
        longHair(hair);
        cape(c(0x3A2256));
        neck(skin);
        robe(c(0x5A3480), c(0x2E1C44));
        head(skin, false, c(0x7AD84A), hair, 8, -2.5, () -> fullBeard(hair, 290));
        wrinkles(skin);
        moustache(hair, 0);
        for (int s : new int[] {-1, 1}) {
            b.glow(135 + s * 22, 137, 11, c(0x8CFF6A));
            b.dot(135 + s * 22, 137, 2, INK);
            curve(hair, 9, 135 + s * 7, 128, 135 + s * 20, 110, 135 + s * 44, 112);
        }
        parted(hair, 234);
        staffTop(238, 200, c(0x8CFF6A));
    }

    private void alorra() {
        back(c(0xA8D8B8), c(0x3A4A6A));
        Color skin = c(0xF6DCC8), hair = c(0x9AD4F4);
        curve(dark(GOLD, 0.6), 9, 214, 20, 268, 150, 220, 310);
        curve(GOLD, 6, 214, 20, 268, 150, 220, 310);
        b.line(BONE, 1.4, 214, 20, 220, 310);
        longHair(hair);
        neck(skin);
        robe(c(0xF08CB8), c(0xFFE4F0));
        parted(hair, 234);
        elfEars(skin, 47);
        head(skin, true, null, dark(hair, 0.35), 0, 2, null);
        for (int s : new int[] {-1, 1}) {
            Shape e = almond(135 + s * 21, 137, 15, 12.5);
            g.setColor(c(0x14101C));
            g.fill(e);
            b.dot(135 + s * 21 - 4, 131, 3.2, Color.WHITE);
            b.dot(135 + s * 21 + 5, 141, 1.5, new Color(255, 255, 255, 170));
        }
        b.part(blob(86, 132, 80, 92, 104, 52, 135, 42, 166, 52, 190, 92, 184, 132, 174, 96, 135, 66, 96, 96), hair);
        strands(a(dark(hair, 0.45), 160), 1.8, new double[] {135, 46, 104, 58, 90, 112}, new double[] {135, 46, 166, 58, 180, 112}, new double[] {135, 48, 120, 58, 106, 80}, new double[] {135, 48, 150, 58, 164, 80});
    }

    private void harold() {
        back(c(0xA8A890), c(0x3A3A4A));
        Color skin = c(0xE0AE8A), hair = c(0xA8A4A0);
        neck(skin);
        mail(c(0xC02E2A), GOLD);
        ears(skin, 51);
        for (int s : new int[] {-1, 1}) b.part(blob(135 + s * 47, 108, 135 + s * 58, 112, 135 + s * 59, 142, 135 + s * 51, 158, 135 + s * 47, 134), hair);
        head(skin, false, c(0x5A7A9A), hair, 2, 1, null);
        wrinkles(skin);
        moustache(hair, -6);
        helmet(c(0xB4BECB), c(0x7C8694), false);
        b.part(box(131, 94, 8, 46), c(0xB4BECB));
    }

    // --- wybór ---

    private static final Map<String, Consumer<Portraits>> ALL = Map.ofEntries(
            Map.entry("Brax the Dwarf", Portraits::brax),
            Map.entry("Gunther the Barbarian", Portraits::gunther),
            Map.entry("Zaldron the Sage", Portraits::zaldron),
            Map.entry("B'Shan the Dervish", Portraits::bshan),
            Map.entry("Rakir the Beastmaster", Portraits::rakir),
            Map.entry("Valana the Bard", Portraits::valana),
            Map.entry("Bahgtru the Orc Warrior", Portraits::bahgtru),
            Map.entry("Serena the Healer", Portraits::serena),
            Map.entry("Shuri the Huntress", Portraits::shuri),
            Map.entry("Theria the Thief", Portraits::theria),
            Map.entry("Greyfairer the Druid", Portraits::greyfairer),
            Map.entry("Taki the War Monk", Portraits::taki),
            Map.entry("Reywind the Warrior Mage", Portraits::reywind),
            Map.entry("Malleus the Magician", Portraits::malleus),
            Map.entry("Tumu the Assassin", Portraits::tumu),
            Map.entry("Jaer the Wind Mage", Portraits::jaer),
            Map.entry("Marcus the Ranger", Portraits::marcus),
            Map.entry("Fang the Draconian", Portraits::fang),
            Map.entry("Morgana the Witch", Portraits::morgana),
            Map.entry("Aureus the Golden One", Portraits::aureus),
            Map.entry("Spyder the Rogue", Portraits::spyder),
            Map.entry("Shalla the Amazon", Portraits::shalla),
            Map.entry("Yramrag the Warlock", Portraits::yramrag),
            Map.entry("Mystic X the Unknown", Portraits::mystic),
            Map.entry("Aerie the Illusionist", Portraits::aerie),
            Map.entry("Deth Stryke the Swordsman", Portraits::dethStryke),
            Map.entry("Elana the Priestess", Portraits::elana),
            Map.entry("Roland the Paladin", Portraits::roland),
            Map.entry("Mortu the Black Knight", Portraits::mortu),
            Map.entry("Ravashack the Necromancer", Portraits::ravashack),
            Map.entry("Alorra the Elven Archer", Portraits::alorra),
            Map.entry("Sir Harold the Knight", Portraits::harold),
            Map.entry("Warrax the Chaos Warrior", Portraits::warrax),
            Map.entry("Torin the Chosen", Portraits::torin),
            Map.entry("Shin Bo the Ninja", p -> p.shinBo(1)));

    static boolean has(String hero) {
        return ALL.containsKey(hero);
    }

    /** Portret bohatera w prostokącie o szerokości width; wysokość wynosi width * H / W. */
    public static void paint(Graphics2D g, String hero, double x, double y, double width) {
        paint(g, ALL.get(hero), x, y, width);
    }

    /** Trzy propozycje portretu niewidzialnego Shin Bo, do wyboru. */
    static void paintShinBo(Graphics2D g, int version, double x, double y, double width) {
        paint(g, p -> p.shinBo(version), x, y, width);
    }

    private static void paint(Graphics2D g, Consumer<Portraits> what, double x, double y, double width) {
        Graphics2D d = (Graphics2D) g.create();
        d.translate(x, y);
        d.scale(width / W, width / W);
        d.clip(new Rectangle2D.Double(0, 0, W, H));
        hints(d);
        what.accept(new Portraits(d));
        d.dispose();
    }

    private static void hints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
    }
}
