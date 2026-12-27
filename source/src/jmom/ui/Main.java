package jmom.ui;

import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import java.util.concurrent.ThreadLocalRandom;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import jmom.config.ConfigException;
import jmom.config.GameConfig;
import jmom.config.Plane;
import jmom.game.Game;
import jmom.game.Phase;
import jmom.world.IslandGenerator;
import jmom.world.WorldMap;

/** Przejścia między ekranami: start, konfigurator, gra i menu pod klawiszem Escape. */
public final class Main {
    final Shell shell = new Shell();
    private final Runnable exit;
    private GameConfig config;
    private WorldMap background;
    private GameScreen current;

    Main(Runnable exit) {
        this.exit = exit;
        if (load()) {
            background = IslandGenerator.generate(config, Plane.ARCANUS, "Large", ThreadLocalRandom.current().nextLong());
            start();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            JFrame window = new JFrame("jMoM");
            Main main = new Main(() -> System.exit(0));
            window.setIconImages(AppIcon.all());
            window.setContentPane(main.shell);
            window.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            window.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    main.close();
                }
            });
            // Ramkę rysuje system i to on przesuwa okno, także między monitorami.
            main.shell.setPreferredSize(fit(window.getGraphicsConfiguration().getBounds().getSize()));
            window.pack();
            window.setMinimumSize(Shell.MIN);
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }

    /** Pełne 1920 × 1080, jeśli obok zmieści się jeszcze ramka i panel systemu. Na mniejszym ekranie 88% jego boków. */
    static Dimension fit(Dimension screen) {
        if (screen.width >= Shell.MAX.width + 40 && screen.height >= Shell.MAX.height + 120) return Shell.MAX;
        return new Dimension(Math.min(Shell.MAX.width, screen.width * 88 / 100), Math.min(Shell.MAX.height, screen.height * 88 / 100));
    }

    /** Przycisk zamykania w ramce okna: w trakcie gry pyta, tak jak „Wyjście” w menu. */
    void close() {
        if (current == null) exit.run();
        else confirmExit();
    }

    /** Czyta pliki konfiguracyjne. Przy błędzie pokazuje, co poprawić, i pozwala spróbować ponownie. */
    private boolean load() {
        try {
            GameConfig loaded = GameConfig.load(Path.of("konfiguracja"));
            Phase.order(loaded.phaseNames);
            config = loaded;
            return true;
        } catch (ConfigException e) {
            Shell.Option leave = config == null ? new Shell.Option("Wyjście", exit) : new Shell.Option("Wróć", () -> { });
            if (config == null) shell.show(new javax.swing.JPanel(), () -> { });
            shell.ask("Błąd w pliku konfiguracyjnym", e.getMessage(), leave);
            return false;
        }
    }

    private void start() {
        shell.show(StartScreen.create(background, this::newGame, exit), () -> { });
    }

    /** Pliki konfiguracyjne są czytane na nowo przy każdej nowej grze. */
    private void newGame() {
        if (!load()) return;
        Runnable cancel = current == null ? this::start : this::resume;
        new Configurator(shell, config, background, cancel, choice -> {
            Game game = new Game(config, choice, ThreadLocalRandom.current().nextInt(1, 1_000_000));
            current = new GameScreen(game, shell, this::gameMenu);
            resume();
        }).open();
    }

    private void resume() {
        shell.show(current, this::gameMenu);
    }

    private void gameMenu() {
        shell.openOverlay(Shell.menu(new Shell.Option("Wróć do gry", shell::closeOverlay), new Shell.Option("Nowa gra", this::newGame),
                new Shell.Option("Wczytaj grę", null), new Shell.Option("Wyjście", this::confirmExit)));
    }

    private void confirmExit() {
        shell.ask("Wyjść z gry?", "Zapisywania jeszcze nie ma, więc ta rozgrywka przepadnie.",
                new Shell.Option("Zostań", () -> { }), new Shell.Option("Wyjdź", exit));
    }
}
