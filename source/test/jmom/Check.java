package jmom;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import jmom.config.ConfigException;
import jmom.config.GameConfig;

/** Wspólna obsługa testów logiki: uruchamianie, porównania i błędne wpisy w konfiguracji. */
public final class Check {
    public static final Path CONFIG = Path.of("konfiguracja");
    private static int failed;

    public interface Body {
        void run() throws Exception;
    }

    private Check() {}

    public static void test(String name, Body body) {
        try {
            body.run();
            System.out.println("OK    " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("BŁĄD  " + name + ": " + t);
            if (!(t instanceof AssertionError)) t.printStackTrace(System.out);
        }
    }

    /** Kończy program: kod 1, gdy cokolwiek zawiodło. */
    public static void finish(String name) {
        System.out.println(failed == 0 ? name + ": wszystkie testy przeszły." : name + ": nieudane testy: " + failed);
        if (failed > 0) System.exit(1);
    }

    public static void eq(String what, Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) throw new AssertionError(what + ": oczekiwano " + expected + ", jest " + actual);
    }

    public static void yes(String what, boolean ok) {
        if (!ok) throw new AssertionError(what);
    }

    /** Konfiguracja po zamianie jednego wpisu musi zostać odrzucona z podanym komunikatem. */
    public static void rejects(String file, String entry, String changed, String message) throws IOException {
        Path dir = Files.createTempDirectory("jmom");
        try {
            for (Path f : list(CONFIG)) Files.copy(f, dir.resolve(f.getFileName()));
            Path target = dir.resolve(file);
            String before = Files.readString(target);
            yes("wpis istnieje: " + entry, before.contains(entry));
            Files.writeString(target, before.replaceFirst(java.util.regex.Pattern.quote(entry), java.util.regex.Matcher.quoteReplacement(changed)));
            try {
                GameConfig.load(dir);
            } catch (ConfigException ex) {
                yes("komunikat: " + ex.getMessage(), ex.getMessage().contains(message));
                return;
            }
            throw new AssertionError("przyjęto błędny wpis: " + changed);
        } finally {
            for (Path f : list(dir)) Files.delete(f);
            Files.delete(dir);
        }
    }

    private static List<Path> list(Path dir) throws IOException {
        try (var files = Files.list(dir)) {
            return files.toList();
        }
    }
}
