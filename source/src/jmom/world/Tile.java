package jmom.world;

import jmom.config.Terrain;

public final class Tile {
    public Terrain terrain = Terrain.OCEAN;
    /** Nazwa minerału z mineraly.ini albo null. */
    public String mineral;
    /** Ruina, świątynia itp. ze strażą. */
    public boolean lair;

    public boolean encounter() {
        return lair || terrain.node();
    }
}
