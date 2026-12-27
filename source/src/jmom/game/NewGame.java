package jmom.game;

import java.util.List;
import jmom.config.Race;
import jmom.config.Wizard;

/** Wybory gracza z ekranów nowej gry. */
public record NewGame(Wizard wizard, Race race, Banner banner, String difficulty, String land, String magic) {
    public static final List<String> DIFFICULTIES = List.of("Intro", "Easy", "Normal", "Hard", "Impossible");
    public static final List<String> LANDS = List.of("Small", "Medium", "Large");
    public static final List<String> MAGICS = List.of("Weak", "Normal", "Powerful");

    /** Kolory graczy z oryginału. */
    public enum Banner {
        RED("Czerwony", 0xB8372F), BLUE("Niebieski", 0x2F6FC4), GREEN("Zielony", 0x2F8A46), YELLOW("Żółty", 0xC4961F), PURPLE("Fioletowy", 0x7E48B0);

        public final String label;
        public final int rgb;

        Banner(String label, int rgb) {
            this.label = label;
            this.rgb = rgb;
        }
    }
}
