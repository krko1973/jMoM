package jmom.config;

/** Błąd w pliku konfiguracyjnym. Komunikat jest przeznaczony dla gracza. */
public final class ConfigException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ConfigException(String message) {
        super(message);
    }
}
