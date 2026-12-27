package jmom.world;

import java.util.ArrayList;
import java.util.List;
import jmom.config.GameConfig;
import jmom.config.Terrain;

public final class WorldMap {
    public record Pos(int x, int y) {
        public int distance(Pos o) {
            return Math.max(Math.abs(x - o.x), Math.abs(y - o.y));
        }
    }

    public final int width;
    public final int height;
    private final Tile[] tiles;

    public WorldMap(int width, int height) {
        this.width = width;
        this.height = height;
        tiles = new Tile[width * height];
        for (int i = 0; i < tiles.length; i++) tiles[i] = new Tile();
    }

    public boolean inside(int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height;
    }

    public Tile at(int x, int y) {
        return tiles[y * width + x];
    }

    public Tile at(Pos p) {
        return at(p.x, p.y);
    }

    public List<Pos> positions() {
        List<Pos> out = new ArrayList<>();
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) out.add(new Pos(x, y));
        return out;
    }

    /** Osiem sąsiednich pól. */
    public List<Pos> neighbours(Pos p) {
        List<Pos> out = new ArrayList<>();
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if ((dx != 0 || dy != 0) && inside(p.x + dx, p.y + dy)) out.add(new Pos(p.x + dx, p.y + dy));
            }
        }
        return out;
    }

    /** Czy pole leży w obszarze miasta: kwadrat 5×5 bez rogów, razem 21 pól. */
    public static boolean inCatchment(Pos city, Pos p) {
        int dx = Math.abs(p.x - city.x), dy = Math.abs(p.y - city.y), r = GameConfig.CITY_RADIUS;
        return dx <= r && dy <= r && dx + dy < 2 * r;
    }

    public List<Pos> catchment(Pos city) {
        List<Pos> out = new ArrayList<>();
        int r = GameConfig.CITY_RADIUS;
        for (int y = city.y - r; y <= city.y + r; y++) {
            for (int x = city.x - r; x <= city.x + r; x++) {
                Pos p = new Pos(x, y);
                if (inside(x, y) && inCatchment(city, p)) out.add(p);
            }
        }
        return out;
    }

    public boolean touchesShore(Pos p) {
        return neighbours(p).stream().anyMatch(n -> at(n).terrain == Terrain.SHORE);
    }
}
