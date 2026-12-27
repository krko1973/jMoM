package jmom.game;

import java.util.ArrayList;
import java.util.List;
import jmom.config.ConfigException;

/** Automatyczne fazy tury. Kolejność ustala tura.ini. */
public enum Phase {
    CZARY_GLOBALNE("Czary globalne"), MAPA_I_ZDARZENIA("Mapa i zdarzenia"), RUCH_AI("Ruch czarodziejów AI"),
    GOSPODARKA("Gospodarka"), WOJSKO("Wojsko"), OFERTY("Oferty");

    public final String label;

    Phase(String label) {
        this.label = label;
    }

    public static List<Phase> order(List<String> names) {
        List<Phase> out = new ArrayList<>();
        for (String n : names) {
            Phase p;
            try {
                p = valueOf(n);
            } catch (IllegalArgumentException e) {
                throw new ConfigException("tura.ini: nieznana faza „" + n + "”");
            }
            if (out.contains(p)) throw new ConfigException("tura.ini: faza „" + n + "” występuje dwa razy");
            out.add(p);
        }
        return out;
    }
}
