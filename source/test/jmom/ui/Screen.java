package jmom.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComboBox;
import jmom.city.Unit;
import jmom.game.Game;
import jmom.world.WorldMap.Pos;

/** Obsługuje prawdziwe ekrany gry bez okna: naciska przyciski, klika w mapę i zapisuje obrazy. */
final class Screen {
    private static int failed;

    final Main app;
    final Shell shell;
    boolean closed;
    private final File folder;

    Screen(String folder) {
        Theme.install();
        this.folder = new File(folder);
        this.folder.mkdirs();
        app = new Main(() -> closed = true);
        shell = app.shell;
    }

    interface Test {
        void run() throws Exception;
    }

    /** Wykonuje cały test w wątku Swinga, tak jak działa gra. Z innego wątku układanie ekranu czasem się z nim zderzało. */
    static void run(Test test) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                test.run();
            } catch (Throwable e) {
                e.printStackTrace();
                System.exit(1);
            }
        });
    }

    static void check(String what, boolean ok) {
        if (!ok) failed++;
        System.out.println((ok ? "OK    " : "BŁĄD  ") + what);
    }

    /** Kończy program: kod 1, gdy cokolwiek zawiodło. */
    static void finish(String name) {
        System.out.println(failed == 0 ? name + ": wszystko działa." : name + ": błędy: " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    // --- przyciski i klawisze ---

    /** Przycisk o podanym napisie albo nazwie; null, gdy go nie ma. */
    JButton button(String text) {
        return button(shell, text);
    }

    private static JButton button(Container c, String text) {
        for (Component x : c.getComponents()) {
            if (x instanceof JButton b && (text.equals(b.getText()) || text.equals(b.getName()))) return b;
            if (x instanceof Container inner) {
                JButton found = button(inner, text);
                if (found != null) return found;
            }
        }
        return null;
    }

    /** Składnik o podanej nazwie; wyjątek, gdy go nie ma. */
    <T extends Component> T named(Class<T> type, String name) {
        T found = named(shell, type, name);
        if (found == null) throw new IllegalStateException("Brak składnika " + name);
        return found;
    }

    private static <T extends Component> T named(Container c, Class<T> type, String name) {
        for (Component x : c.getComponents()) {
            if (type.isInstance(x) && name.equals(x.getName())) return type.cast(x);
            if (x instanceof Container inner) {
                T found = named(inner, type, name);
                if (found != null) return found;
            }
        }
        return null;
    }

    /** Wybiera pozycję z listy rozwijanej o podanej nazwie. */
    void choose(String list, String item) {
        JComboBox<?> box = named(JComboBox.class, list);
        box.setSelectedItem(item);
        if (!item.equals(box.getSelectedItem())) throw new IllegalStateException("Na liście " + list + " nie ma pozycji " + item);
    }

    boolean shows(String text) {
        return button(text) != null;
    }

    boolean enabled(String text) {
        JButton b = button(text);
        if (b == null) throw new IllegalStateException("Brak przycisku " + text);
        return b.isEnabled();
    }

    void press(String... texts) {
        for (String text : texts) {
            if (!enabled(text)) throw new IllegalStateException("Przycisk jest nieaktywny: " + text);
            button(text).doClick();
        }
    }

    void escape() {
        shell.getActionMap().get("escape").actionPerformed(null);
    }

    /** Zamyka komunikaty, które gra pokazuje w trakcie ruchu. */
    void closeMessages() {
        while (true) {
            if (shows("Do mapy")) press("Do mapy");
            else if (shows("Dobrze")) press("Dobrze");
            else if (shows("Zatrzymaj")) press("Zatrzymaj");
            else return;
        }
    }

    // --- gra ---

    GameScreen gameScreen() {
        return field(app, "current");
    }

    Game game() {
        return field(gameScreen(), "game");
    }

    Set<Unit> chosen() {
        return field(gameScreen(), "chosen");
    }

    boolean targeting() {
        return field(gameScreen(), "targeting");
    }

    /** Klawisz G: następne kliknięcie wskazuje cel marszu. */
    void go() {
        gameScreen().getActionMap().get("go").actionPerformed(null);
    }

    void refresh() {
        try {
            var m = GameScreen.class.getDeclaredMethod("refresh");
            m.setAccessible(true);
            m.invoke(gameScreen());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Nie można odświeżyć ekranu gry", e);
        }
    }

    void select(Unit u) {
        chosen().clear();
        chosen().add(u);
        refresh();
    }

    void leftClick(Pos p) {
        mouse(MouseEvent.MOUSE_PRESSED, p, MouseEvent.BUTTON1, 1);
    }

    void doubleClick(Pos p) {
        mouse(MouseEvent.MOUSE_PRESSED, p, MouseEvent.BUTTON1, 2);
    }

    void rightClick(Pos p) {
        mouse(MouseEvent.MOUSE_PRESSED, p, MouseEvent.BUTTON3, 1);
    }

    void hover(Pos p) {
        mouse(MouseEvent.MOUSE_MOVED, p, MouseEvent.NOBUTTON, 0);
    }

    private void mouse(int event, Pos p, int button, int count) {
        MapPanel m = field(gameScreen(), "map");
        var map = game().map;
        int side = Math.min(m.getWidth() / map.width, m.getHeight() / map.height);
        int x = (m.getWidth() - side * map.width) / 2 + p.x() * side + side / 2;
        int y = (m.getHeight() - side * map.height) / 2 + p.y() * side + side / 2;
        m.dispatchEvent(new MouseEvent(m, event, 0, 0, x, y, count, false, button));
    }

    /** Odkrywa całą mapę: na każdym polu staje na chwilę oddział. */
    void revealMap() {
        Game g = game();
        var before = Set.copyOf(g.units);
        for (Pos p : g.map.positions()) g.addUnit(new Unit("Zwiadowca", 0, g.playerCities().get(0).race, p));
        g.units.removeIf(u -> !before.contains(u));
        for (var c : g.cities) c.garrison.removeIf(u -> !before.contains(u));
    }

    // --- obrazy ---

    void picture(String name) throws IOException {
        picture(name, Shell.MAX);
    }

    void picture(String name, Dimension size) throws IOException {
        shell.setSize(size);
        // Zawijane napisy ustalają wysokość dopiero po poznaniu szerokości, więc jedno układanie nie wystarcza.
        for (int i = 0; i < 4; i++) layout(shell);
        BufferedImage image = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        shell.printAll(g);
        g.dispose();
        save(name, image);
    }

    void save(String name, BufferedImage image) throws IOException {
        ImageIO.write(image, "png", new File(folder, name + ".png"));
    }

    private static void layout(Component c) {
        c.doLayout();
        if (c instanceof Container k) for (Component x : k.getComponents()) layout(x);
    }

    /** Prywatne pole ekranu, do którego gra nie daje dostępu. */
    @SuppressWarnings("unchecked")
    static <T> T field(Object owner, String name) {
        try {
            var f = owner.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return (T) f.get(owner);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Brak pola " + name, e);
        }
    }
}
