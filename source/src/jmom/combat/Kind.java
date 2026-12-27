package jmom.combat;

/** Rodzaj ataku. Od niego zależy, które odporności i kary działają. */
enum Kind {
    MELEE, MISSILE, BOULDER, MAGIC, THROWN, FIRE_BREATH, LIGHTNING_BREATH, GAZE;

    boolean suffersFromDistance() {
        return this == MISSILE || this == BOULDER;
    }
}
