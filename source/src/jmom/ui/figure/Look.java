package jmom.ui.figure;

import java.awt.Color;
import java.util.EnumSet;
import java.util.Set;

/** Cechy konkretnej postaci: bohatera albo stwora. Puste kolory (null) oznaczają wygląd rasy. */
final class Look {
    enum Hair { SHORT, LONG, WILD, BALD, PONYTAIL }

    enum Beard { NONE, STUBBLE, GOATEE, MUSTACHE, FULL, LONG }

    enum Mark { EYE_PATCH, SCAR, THIRD_EYE, JEWEL, TATTOO, HEADBAND, EARRING, HALO, NECKLACE, BLACK_EYES, SNOUT }

    Color skin, hair, shirt, trousers, boots, cape, eyes, trim, hat, shield, metal;
    Hair style = Hair.SHORT;
    Beard beard = Beard.NONE;
    /** Poświata magii na lasce albo w dłoni. */
    Color power = Gear.CHAOS;
    double w, h;
    final Set<Mark> marks = EnumSet.noneOf(Mark.class);

    static Look of(int skin, int hair, Hair style) {
        Look l = new Look();
        l.skin = new Color(skin);
        l.hair = new Color(hair);
        l.style = style;
        return l;
    }

    Look size(double width, double height) {
        w = width;
        h = height;
        return this;
    }

    Look shirt(int c, int ornament) {
        shirt = new Color(c);
        trim = new Color(ornament);
        return this;
    }

    Look legs(int c, int boot) {
        trousers = new Color(c);
        boots = new Color(boot);
        return this;
    }

    Look metal(int c) {
        metal = new Color(c);
        return this;
    }

    Look cape(int c) {
        cape = new Color(c);
        return this;
    }

    Look eyes(int c) {
        eyes = new Color(c);
        return this;
    }

    Look hat(int c) {
        hat = new Color(c);
        return this;
    }

    Look shield(int c) {
        shield = new Color(c);
        return this;
    }

    Look power(int c) {
        power = new Color(c);
        return this;
    }

    Look beard(Beard b) {
        beard = b;
        return this;
    }

    Look mark(Mark... m) {
        marks.addAll(Set.of(m));
        return this;
    }

    boolean has(Mark m) {
        return marks.contains(m);
    }
}
