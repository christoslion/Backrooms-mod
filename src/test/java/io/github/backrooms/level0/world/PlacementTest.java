package io.github.backrooms.level0.world;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

/** The rules for where things are: exits that can be relied on, sub-levels that cannot, and one of each outpost. */
class PlacementTest {
    /** Stands in for {@link WorldRecords}, which needs the game. */
    private static final class Memory implements Placement {
        final Map<String, Boolean> spots = new HashMap<>();
        final Set<Feature> found = new HashSet<>();
        int window = DEFAULT_EXIT_WINDOW;

        @Override
        public boolean exists(Feature what, int tileX, int tileZ, int roll, double distance) {
            return spots.computeIfAbsent(what + "/" + tileX + "/" + tileZ, key -> roll < Placement.chance(distance, found.contains(what)));
        }

        @Override
        public int[] outpost(Outpost outpost, int[] suggested) {
            return suggested;
        }

        @Override
        public int exitWindow() {
            return window;
        }
    }

    private record Maze(String name, int cell, Sites sites) {}

    private static List<Maze> levels(long seed, Placement placement) {
        List<Maze> levels = new ArrayList<>();
        levels.add(new Maze("Level 0", Level0Layout.CELL, new Level0Layout(seed, Feature.ALL, placement).sites()));
        for (Sublevel level : List.of(Sublevel.LEVEL_1, Sublevel.LEVEL_2, Sublevel.LEVEL_3, Sublevel.LEVEL_4)) {
            LevelLayout layout = new LevelLayout(level, seed, Feature.ALL, placement);
            levels.add(new Maze(level.name(), layout.size, layout.sites()));
        }
        return levels;
    }

    private static List<int[]> exits(Maze maze, Sites.Kind kind, int from, int to) {
        List<int[]> exits = new ArrayList<>();
        for (int cx = Math.floorDiv(from, maze.cell); cx <= Math.floorDiv(to, maze.cell); cx++) {
            for (int cz = Math.floorDiv(from, maze.cell); cz <= Math.floorDiv(to, maze.cell); cz++) {
                Sites.Exit exit = maze.sites.at(cx, cz);
                if (exit != null && exit.kind() == kind) exits.add(new int[] {cx * maze.cell, cz * maze.cell});
            }
        }
        return exits;
    }

    /** Any square of 1000 by 1000 blocks, wherever it starts, holds a whole doorway to the next level. */
    @Test
    void everySquareHasAMainExit() {
        for (int window : new int[] {1000, 200}) {
            for (long seed = 0; seed < 3; seed++) {
                Memory memory = new Memory();
                memory.window = window;
                for (Maze maze : levels(seed * 977 + 3, memory)) {
                    // A zone of Level 0 or an open space of Level 4 can be as wide as the smallest window.
                    if (window == 200 && (maze.cell == Level0Layout.CELL || maze.name.equals("LEVEL_4"))) continue;
                    int reach = window * 3;
                    List<int[]> exits = exits(maze, Sites.Kind.MAIN, -reach, reach);
                    Random random = new Random(seed);
                    for (int i = 0; i < 2000; i++) {
                        int x = random.nextInt(reach * 2 - window) - reach, z = random.nextInt(reach * 2 - window) - reach;
                        boolean inside = exits.stream().anyMatch(exit -> exit[0] >= x && exit[1] >= z
                                && exit[0] + maze.cell <= x + window && exit[1] + maze.cell <= z + window);
                        assertTrue(inside, maze.name + " has no exit within " + window + " of " + x + "," + z + " seed " + seed);
                    }
                }
            }
        }
    }

    /** Rare near the start, more common far away, and hardly ever again once found. But never impossible. */
    @Test
    void subLevelsFollowTheirRules() {
        assertTrue(Placement.chance(0, false) < Placement.chance(3000, false) && Placement.chance(3000, false) < Placement.chance(8000, false), "distance does not matter");
        assertTrue(Placement.chance(8000, true) > 0 && Placement.chance(8000, true) * 10 < Placement.chance(8000, false), "finding one does not matter");
        for (Maze[] pair : pairs()) {
            int before = exits(pair[0], Sites.Kind.RARE, 4000, 8000).size(), after = exits(pair[1], Sites.Kind.RARE, 4000, 8000).size();
            assertTrue(before > 20 && after * 5 < before, pair[0].name + ": " + before + " before, " + after + " after");
        }
        // Whatever has been generated stays where it is.
        Memory memory = new Memory();
        Maze maze = levels(5, memory).get(1);
        int before = exits(maze, Sites.Kind.RARE, 0, 4000).size();
        memory.found.addAll(Feature.ALL);
        assertTrue(before > 0 && before == exits(maze, Sites.Kind.RARE, 0, 4000).size(), "doorways moved after a discovery");
    }

    private static List<Maze[]> pairs() {
        Memory known = new Memory();
        known.found.addAll(Feature.ALL);
        List<Maze> fresh = levels(5, new Memory()), old = levels(5, known);
        // Level 4 has no sub-levels.
        return List.of(new Maze[] {fresh.get(0), old.get(0)}, new Maze[] {fresh.get(1), old.get(1)}, new Maze[] {fresh.get(2), old.get(2)}, new Maze[] {fresh.get(3), old.get(3)});
    }

    /** One of each, all of it in one piece, not too far out, and with no doorway in it. */
    @Test
    void thereIsOneOfEachOutpost() {
        for (long seed = 0; seed < 5; seed++) {
            for (Outpost outpost : Outpost.values()) {
                LevelLayout layout = new LevelLayout(outpost.level, seed * 7 + 1, Feature.ALL);
                Set<Long> cells = new HashSet<>();
                int traders = 0;
                int reach = 2400 / layout.size;
                for (int cx = -reach; cx <= reach; cx++) {
                    for (int cz = -reach; cz <= reach; cz++) {
                        if (layout.outpostAt(cx * layout.size, cz * layout.size) != outpost) continue;
                        cells.add((long) cx << 32 | cz & 0xFFFFFFFFL);
                        assertTrue(layout.sites().at(cx, cz) == null, "a doorway inside " + outpost);
                    }
                }
                assertTrue(cells.size() == outpost.cells * outpost.cells, outpost + " covers " + cells.size() + " cells, seed " + seed);
                int[] area = layout.outpostArea(outpost);
                int people = 0, guards = 0;
                for (int x = area[0]; x < area[2]; x++) {
                    for (int z = area[1]; z < area[3]; z++) {
                        int role = layout.resident(x, z);
                        if (role == 1 || role == 4) people++;
                        if (role == 3) guards++;
                        if (role == 2) traders++;
                    }
                }
                assertTrue(traders >= 2 && guards == 4 && people >= 4, outpost + ": " + traders + " traders, " + people + " others");
            }
        }
    }

    /** What "/locate structure" finds has to be the closest doorway, and looking must not use up any chances. */
    @Test
    void theClosestDoorwayIsFound() {
        Random random = new Random(3);
        for (Maze maze : levels(21, new Memory())) {
            for (Sublevel target : Sublevel.values()) {
                int cx = random.nextInt(60) - 30, cz = random.nextInt(60) - 30;
                int[] found = maze.sites.nearest(target, cx, cz);
                if (found == null) continue;
                Sites.Exit exit = maze.sites.at(found[0], found[1]);
                assertTrue(exit != null && exit.target() == target, maze.name + " has no doorway to " + target + " there");
                int reach = Math.min(300, (int) Math.hypot(found[0] - cx, found[1] - cz));
                for (int x = -reach; x <= reach; x++) {
                    for (int z = -reach; z <= reach; z++) {
                        if (Math.hypot(x, z) >= reach) continue;
                        Sites.Exit closer = maze.sites.at(cx + x, cz + z);
                        assertTrue(closer == null || closer.target() != target, maze.name + " has a closer doorway to " + target);
                    }
                }
            }
        }
    }

    /** Everything in an outpost that somebody has to get to can be reached from its gates, and it has four of them. */
    @Test
    void outpostsAreOneBuilding() {
        for (Outpost outpost : Outpost.values()) {
            LevelLayout layout = new LevelLayout(outpost.level, 2, Feature.ALL);
            int width = outpost.cells * layout.size;
            boolean[] seen = new boolean[width * width];
            List<int[]> queue = new ArrayList<>(List.of(new int[] {2, 2}));
            seen[2 * width + 2] = true;
            while (!queue.isEmpty()) {
                int[] at = queue.removeLast();
                for (int[] side : LevelLayout.SIDES) {
                    int x = at[0] + side[0], z = at[1] + side[1];
                    if (x < 0 || z < 0 || x >= width || z >= width || seen[x * width + z] || !OutpostPlan.isWalkable(outpost, x, z)) continue;
                    seen[x * width + z] = true;
                    queue.add(new int[] {x, z});
                }
            }
            int gates = 0;
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < width; z++) {
                    char letter = OutpostPlan.at(outpost, x, z);
                    if (letter == 'G') gates++;
                    assertTrue(!OutpostPlan.isWalkable(outpost, x, z) || seen[x * width + z], outpost + " cut off at " + x + "," + z + ": " + letter);
                }
            }
            assertTrue(gates == 16, outpost + " has " + gates + " blocks of gate");
        }
    }

    /** Blue arrows turn up around every outpost, and only there. */
    @Test
    void arrowsLeadToTheOutposts() {
        for (Outpost outpost : Outpost.values()) {
            LevelLayout layout = new LevelLayout(outpost.level, 8, Feature.ALL);
            int[] area = layout.outpostArea(outpost);
            int arrows = 0, towards = 0, mx = (area[0] + area[2]) / 2, mz = (area[1] + area[3]) / 2;
            for (int x = mx - 170; x <= mx + 170; x++) {
                for (int z = mz - 170; z <= mz + 170; z++) {
                    if (layout.outpostAt(x, z) != null) continue;
                    int side = layout.garage != null ? layout.garage.outpostTrail(x, 0, z) : layout.outpostTrail(x, z);
                    if (side < 0) continue;
                    arrows++;
                    int[] step = LevelLayout.SIDES[side];
                    if (Math.hypot(x + step[0] - mx, z + step[1] - mz) < Math.hypot(x - mx, z - mz)) towards++;
                }
            }
            assertTrue(arrows > 30 && towards == arrows, outpost + ": " + towards + " of " + arrows + " arrows point the right way");
        }
    }
}
