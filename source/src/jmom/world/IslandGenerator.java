package jmom.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import jmom.config.GameConfig;
import jmom.config.IniFile;
import jmom.config.Plane;
import jmom.config.Terrain;
import jmom.world.WorldMap.Pos;

/**
 * Jedna spójna wyspa. Wysokość pola to liczba przejść generatora, jak w oryginale (artykuł „Arcanus”):
 * 1 łąka (co czwarta las), 2–3 las, 4–5 wzgórze, więcej góra. Własne rozwiązanie jMoM: najpierw powstaje
 * jedna spójna wyspa, a dopiero potem osobne przejścia podnoszą teren; ich liczbę ustala swiat.ini.
 */
public final class IslandGenerator {
    private static final int WALK = 14;
    private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private final GameConfig.WorldRules rules;
    private final Plane plane;
    private final Random random;
    private final WorldMap map;
    private final int landPercent;
    private final List<Pos> land = new ArrayList<>();

    private IslandGenerator(GameConfig config, Plane plane, String size, long seed) {
        this.rules = config.world;
        this.landPercent = rules.landPercent().get(size);
        this.plane = plane;
        this.random = new Random(seed);
        this.map = new WorldMap(rules.width(), rules.height());
    }

    /** size: Small, Medium albo Large. */
    public static WorldMap generate(GameConfig config, Plane plane, String size, long seed) {
        IslandGenerator g = new IslandGenerator(config, plane, size, seed);
        g.raiseLand();
        g.regions(Terrain.DESERT, rules -> rules.deserts());
        g.regions(Terrain.SWAMP, rules -> rules.swamps());
        g.nodes();
        g.minerals();
        g.rivers();
        g.shores();
        g.lairs();
        return g.map;
    }

    /** Liczba obiektów podana dla mapy 60×40, przeliczona na tę mapę. */
    public static int scaled(GameConfig config, int forFullMap) {
        return (int) Math.round(forFullMap * config.world.width() * config.world.height() / 2400.0);
    }

    private boolean usable(int x, int y) {
        int m = rules.margin();
        return x >= m && y >= m && x < map.width - m && y < map.height - m;
    }

    private void raiseLand() {
        int m = rules.margin();
        int target = Math.min(map.width * map.height * landPercent / 100,
                (map.width - 2 * m) * (map.height - 2 * m) * 9 / 10);
        int[][] height = new int[map.width][map.height];
        int x = map.width / 2, y = map.height / 2;
        while (land.size() < target) {
            for (int i = 0; i < WALK && land.size() < target; i++) {
                if (height[x][y] == 0) {
                    height[x][y] = 1;
                    land.add(new Pos(x, y));
                }
                int[] d = SIDES[random.nextInt(4)];
                if (usable(x + d[0], y + d[1])) {
                    x += d[0];
                    y += d[1];
                }
            }
            Pos p = land.get(random.nextInt(land.size()));
            x = p.x();
            y = p.y();
        }
        for (int left = target * rules.upliftPercent() / 100; left > 0;) {
            Pos p = land.get(random.nextInt(land.size()));
            x = p.x();
            y = p.y();
            for (int i = 0; i < WALK && left > 0; i++, left--) {
                height[x][y]++;
                int[] d = SIDES[random.nextInt(4)];
                if (height[x + d[0]][y + d[1]] > 0) {
                    x += d[0];
                    y += d[1];
                }
            }
        }
        for (Pos p : land) {
            int h = height[p.x()][p.y()];
            map.at(p).terrain = h > 5 ? Terrain.MOUNTAIN : h > 3 ? Terrain.HILL
                    : h > 1 || random.nextInt(4) == 0 ? Terrain.FOREST : Terrain.GRASSLAND;
        }
    }

    private void regions(Terrain kind, java.util.function.ToIntFunction<GameConfig.WorldRules> count) {
        for (int i = count.applyAsInt(rules); i > 0; i--) {
            Pos p = land.get(random.nextInt(land.size()));
            int x = p.x(), y = p.y();
            for (int s = 0; s < rules.regionSteps(); s++) {
                Tile t = map.at(x, y);
                if (!t.terrain.water() && (kind != Terrain.SWAMP || t.terrain == Terrain.FOREST)) t.terrain = kind;
                int[] d = SIDES[random.nextInt(4)];
                if (usable(x + d[0], y + d[1])) {
                    x += d[0];
                    y += d[1];
                }
            }
        }
    }

    private void nodes() {
        int left = (int) Math.round(rules.nodes().get(plane) * map.width * map.height / 2400.0);
        var kinds = rules.nodeKinds().get(plane);
        List<Pos> places = shuffledLand();
        for (Pos p : places) {
            if (left == 0) return;
            if (nearEncounter(p, 3)) continue;
            int roll = random.nextInt(kinds.values().stream().mapToInt(i -> i).sum());
            for (var kind : kinds.entrySet()) {
                roll -= kind.getValue();
                if (roll < 0) {
                    map.at(p).terrain = kind.getKey();
                    break;
                }
            }
            left--;
        }
    }

    private void minerals() {
        for (Pos p : land) {
            Tile t = map.at(p);
            List<IniFile.Weighted> options = rules.minerals().get(plane).getOrDefault(t.terrain, List.of());
            if (options.isEmpty() || random.nextDouble() * 100 >= rules.mineralChance().get(plane)) continue;
            int pick = random.nextInt(options.stream().mapToInt(IniFile.Weighted::value).sum());
            for (var o : options) {
                pick -= o.value();
                if (pick < 0) {
                    t.mineral = o.name();
                    break;
                }
            }
        }
    }

    /** Rzeka zaczyna się przy wzgórzu lub górze i schodzi najkrótszą drogą do morza. */
    private void rivers() {
        int[][] toSea = distanceToSea();
        int left = rules.rivers();
        for (Pos start : shuffledLand()) {
            if (left == 0) return;
            if (!canBeRiver(start) || toSea[start.x()][start.y()] < rules.riverMin()) continue;
            if (map.neighbours(start).stream().noneMatch(n -> {
                Terrain t = map.at(n).terrain;
                return t == Terrain.HILL || t == Terrain.MOUNTAIN;
            })) continue;
            if (map.neighbours(start).stream().anyMatch(n -> map.at(n).terrain == Terrain.RIVER)) continue;
            List<Pos> course = new ArrayList<>();
            Pos p = start;
            while (p != null && course.size() < rules.riverMax()) {
                course.add(p);
                if (toSea[p.x()][p.y()] == 1) break;
                p = downstream(p, toSea);
            }
            if (p == null || toSea[p.x()][p.y()] != 1) continue;
            for (Pos r : course) {
                map.at(r).terrain = Terrain.RIVER;
                map.at(r).mineral = null;
            }
            left--;
        }
    }

    private boolean canBeRiver(Pos p) {
        Terrain t = map.at(p).terrain;
        return !t.water() && !t.node() && t != Terrain.MOUNTAIN && t != Terrain.RIVER;
    }

    private Pos downstream(Pos p, int[][] toSea) {
        List<Pos> options = new ArrayList<>();
        for (int[] d : SIDES) {
            Pos n = new Pos(p.x() + d[0], p.y() + d[1]);
            if (toSea[n.x()][n.y()] == toSea[p.x()][p.y()] - 1 && canBeRiver(n)) options.add(n);
        }
        return options.isEmpty() ? null : options.get(random.nextInt(options.size()));
    }

    private int[][] distanceToSea() {
        int[][] d = new int[map.width][map.height];
        List<Pos> queue = new ArrayList<>();
        for (Pos p : map.positions()) {
            if (map.at(p).terrain.water()) queue.add(p);
            else d[p.x()][p.y()] = Integer.MAX_VALUE;
        }
        for (int i = 0; i < queue.size(); i++) {
            Pos p = queue.get(i);
            for (int[] s : SIDES) {
                int x = p.x() + s[0], y = p.y() + s[1];
                if (map.inside(x, y) && d[x][y] == Integer.MAX_VALUE) {
                    d[x][y] = d[p.x()][p.y()] + 1;
                    queue.add(new Pos(x, y));
                }
            }
        }
        return d;
    }

    private void shores() {
        for (Pos p : map.positions()) {
            if (map.at(p).terrain == Terrain.OCEAN && map.neighbours(p).stream().anyMatch(n -> !map.at(n).terrain.water())) {
                map.at(p).terrain = Terrain.SHORE;
            }
        }
    }

    private void lairs() {
        int left = (int) Math.round(rules.lairs() * map.width * map.height / 2400.0);
        for (Pos p : shuffledLand()) {
            if (left == 0) return;
            Tile t = map.at(p);
            if (t.mineral != null || t.terrain == Terrain.RIVER || nearEncounter(p, 1)) continue;
            t.lair = true;
            left--;
        }
    }

    private boolean nearEncounter(Pos p, int radius) {
        return map.positions().stream().anyMatch(o -> o.distance(p) <= radius && map.at(o).encounter());
    }

    private List<Pos> shuffledLand() {
        List<Pos> out = new ArrayList<>(land);
        Collections.shuffle(out, random);
        return out;
    }
}
