package jmom.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Plik tekstowy z sekcjami, wpisami „klucz = wartość” i komentarzami po znaku #. Pamięta numery linii. */
public final class IniFile {
    private record Entry(String value, int line) {}

    private final String fileName;
    private final Map<String, Section> sections = new LinkedHashMap<>();

    private IniFile(String fileName) {
        this.fileName = fileName;
    }

    public static IniFile read(Path path) {
        try {
            return parse(path.getFileName().toString(), Files.readAllLines(path));
        } catch (IOException e) {
            throw new ConfigException("Nie można odczytać pliku " + path + ": " + e.getMessage());
        }
    }

    public static IniFile parse(String fileName, List<String> lines) {
        IniFile ini = new IniFile(fileName);
        Section current = null;
        for (int i = 0; i < lines.size(); i++) {
            int number = i + 1;
            String line = lines.get(i);
            int comment = line.indexOf('#');
            if (comment >= 0) line = line.substring(0, comment);
            line = line.strip();
            if (line.isEmpty()) continue;
            if (line.startsWith("[")) {
                if (!line.endsWith("]")) throw ini.error(number, "brakuje znaku ] na końcu nazwy sekcji");
                String name = line.substring(1, line.length() - 1).strip();
                current = ini.new Section(name, number);
                if (ini.sections.putIfAbsent(name, current) != null) {
                    throw ini.error(number, "sekcja [" + name + "] występuje drugi raz");
                }
                continue;
            }
            int eq = line.indexOf('=');
            if (eq < 1) throw ini.error(number, "oczekiwano zapisu „klucz = wartość”");
            if (current == null) throw ini.error(number, "wpis przed pierwszą sekcją");
            String key = line.substring(0, eq).strip();
            if (current.entries.putIfAbsent(key, new Entry(line.substring(eq + 1).strip(), number)) != null) {
                throw ini.error(number, "klucz „" + key + "” występuje drugi raz w sekcji [" + current.name + "]");
            }
        }
        return ini;
    }

    public Collection<Section> sections() {
        return sections.values();
    }

    public boolean has(String section) {
        return sections.containsKey(section);
    }

    public Section section(String name) {
        Section s = sections.get(name);
        if (s == null) throw new ConfigException(fileName + ": brakuje sekcji [" + name + "]");
        return s;
    }

    /** Zgłasza wpisy, których gra nie zna. Najczęściej to literówki w nazwie klucza. */
    public void rejectUnknownKeys() {
        for (Section s : sections.values()) {
            for (var e : s.entries.entrySet()) {
                if (!s.used.contains(e.getKey())) {
                    throw error(e.getValue().line, "nieznany klucz „" + e.getKey() + "” w sekcji [" + s.name + "]");
                }
            }
        }
    }

    private ConfigException error(int line, String what) {
        return new ConfigException(fileName + ", linia " + line + ": " + what);
    }

    public final class Section {
        private final String name;
        private final int line;
        private final Map<String, Entry> entries = new LinkedHashMap<>();
        private final java.util.Set<String> used = new java.util.HashSet<>();

        private Section(String name, int line) {
            this.name = name;
            this.line = line;
        }

        public String name() {
            return name;
        }

        public List<String> keys() {
            return List.copyOf(entries.keySet());
        }

        public boolean has(String key) {
            return entries.containsKey(key);
        }

        public ConfigException error(String key, String what) {
            Entry e = entries.get(key);
            return IniFile.this.error(e == null ? line : e.line, "[" + name + "] " + key + ": " + what);
        }

        public String text(String key) {
            used.add(key);
            Entry e = entries.get(key);
            if (e == null) throw error(key, "brakuje tej wartości");
            if (e.value.isEmpty()) throw error(key, "wartość jest pusta");
            return e.value;
        }

        public int integer(String key, int min, int max) {
            String t = text(key);
            int v;
            try {
                v = Integer.parseInt(t);
            } catch (NumberFormatException ex) {
                throw error(key, "„" + t + "” nie jest liczbą całkowitą; dozwolone od " + min + " do " + max);
            }
            if (v < min || v > max) throw error(key, "wartość " + v + " jest poza zakresem od " + min + " do " + max);
            return v;
        }

        public int integer(String key, int min, int max, int absent) {
            return has(key) ? integer(key, min, max) : absent;
        }

        public double number(String key, double min, double max) {
            String t = text(key);
            double v;
            try {
                v = Double.parseDouble(t);
            } catch (NumberFormatException ex) {
                throw error(key, "„" + t + "” nie jest liczbą; część ułamkową oddziela kropka");
            }
            if (!(v >= min && v <= max)) throw error(key, "wartość " + t + " jest poza zakresem od " + min + " do " + max);
            return v;
        }

        public double number(String key, double min, double max, double absent) {
            return has(key) ? number(key, min, max) : absent;
        }

        public boolean yesNo(String key) {
            String t = text(key);
            return switch (t) {
                case "tak" -> true;
                case "nie" -> false;
                default -> throw error(key, "dozwolone wartości to „tak” i „nie”, a jest „" + t + "”");
            };
        }

        public List<String> list(String key) {
            if (!has(key)) return List.of();
            List<String> out = new ArrayList<>();
            for (String part : text(key).split(",")) {
                if (part.isBlank()) throw error(key, "pusta pozycja na liście");
                out.add(part.strip());
            }
            return out;
        }

        /** Lista par „nazwa:liczba”. Nazwy mogą się powtarzać. */
        public List<Weighted> weighted(String key, int min, int max) {
            List<Weighted> out = new ArrayList<>();
            for (String part : list(key)) {
                int colon = part.lastIndexOf(':');
                if (colon < 1) throw error(key, "oczekiwano zapisu „nazwa:liczba”, a jest „" + part + "”");
                int v;
                try {
                    v = Integer.parseInt(part.substring(colon + 1).strip());
                } catch (NumberFormatException ex) {
                    throw error(key, "w „" + part + "” po dwukropku musi być liczba całkowita");
                }
                if (v < min || v > max) throw error(key, "„" + part + "” jest poza zakresem od " + min + " do " + max);
                out.add(new Weighted(part.substring(0, colon).strip(), v));
            }
            return out;
        }
    }

    public record Weighted(String name, int value) {}
}
