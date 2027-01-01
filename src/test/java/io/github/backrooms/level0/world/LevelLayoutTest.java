package io.github.backrooms.level0.world;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

class LevelLayoutTest {
    private static final List<Sublevel> GRIDS = List.of(Sublevel.LEVEL_1, Sublevel.LEVEL_2, Sublevel.LEVEL_3, Sublevel.LEVEL_4, Sublevel.ELECTROPOLIS);
    private static final List<Sublevel> HALLS = List.of(Sublevel.CORRIDOR, Sublevel.MALIGNANCE, Sublevel.INVERTED);
    private static final int MIN = -240, SIZE = 480;

    /** Flood fill from the arrival point. Nothing may be cut off, least of all a doorway out. */
    private static boolean[] explore(LevelLayout layout) {
        boolean[] seen = new boolean[SIZE * SIZE];
        int[] start = layout.arrival(0, 0);
        assertTrue(layout.spot(start[0], start[1]).walkable, "blocked arrival in " + layout.level);
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(start);
        seen[(start[0] - MIN) * SIZE + start[1] - MIN] = true;
        while (!queue.isEmpty()) {
            int[] at = queue.poll();
            for (int[] step : LevelLayout.SIDES) {
                int x = at[0] + step[0], z = at[1] + step[1], i = (x - MIN) * SIZE + z - MIN;
                if (x < MIN || z < MIN || x >= MIN + SIZE || z >= MIN + SIZE || seen[i] || !layout.spot(x, z).walkable) continue;
                seen[i] = true;
                queue.add(new int[] {x, z});
            }
        }
        return seen;
    }

    @Test
    void everyCellAndDoorwayIsReachable() {
        for (Sublevel level : GRIDS) {
            for (long seed = 0; seed < 8; seed++) {
                LevelLayout layout = new LevelLayout(level, seed * 7919L - 100, Feature.ALL);
                boolean[] seen = explore(layout);
                int doorways = 0;
                for (int x = MIN + 32; x < MIN + SIZE - 32; x++) {
                    for (int z = MIN + 32; z < MIN + SIZE - 32; z++) {
                        boolean centre = Math.floorMod(x, layout.size) == layout.size / 2 && Math.floorMod(z, layout.size) == layout.size / 2;
                        boolean doorway = layout.spot(x, z) == LevelLayout.Spot.THRESHOLD;
                        if (doorway) doorways++;
                        if (doorway || centre) {
                            assertTrue(seen[(x - MIN) * SIZE + z - MIN], "cut off: " + level + " " + x + "," + z + " seed " + seed);
                        }
                    }
                }
                assertTrue(doorways > 3, level + " has only " + doorways + " doorways");
            }
        }
        for (Sublevel level : HALLS) {
            LevelLayout layout = new LevelLayout(level, 5, Feature.ALL);
            boolean[] seen = explore(layout);
            int doorways = 0;
            for (int x = MIN; x < MIN + SIZE; x++) {
                for (int z = MIN; z < MIN + SIZE; z++) {
                    if (layout.spot(x, z) == LevelLayout.Spot.THRESHOLD && seen[(x - MIN) * SIZE + z - MIN]) doorways++;
                }
            }
            assertTrue(doorways >= (level == Sublevel.CORRIDOR ? 1 : 2), level + " doorways: " + doorways);
        }
    }

    /** Nobody may step off the edge of a level: open floor only ever touches floor, furniture or walls. */
    @Test
    void nothingLeaks() {
        for (Sublevel level : HALLS) {
            LevelLayout layout = new LevelLayout(level, 5, Feature.ALL);
            for (int x = -40; x < 900; x++) {
                for (int z = -40; z < 40; z++) {
                    if (!layout.spot(x, z).walkable) continue;
                    for (int[] side : LevelLayout.SIDES) {
                        assertTrue(layout.spot(x + side[0], z + side[1]) != LevelLayout.Spot.VOID, level + " leaks at " + x + "," + z);
                    }
                }
            }
        }
    }

    @Test
    void everythingTurnsUpAndEveryExitWorks() {
        Set<LevelLayout.Room> rooms = EnumSet.noneOf(LevelLayout.Room.class);
        Set<Sublevel> reached = new HashSet<>();
        boolean garden = false, locked = false;
        for (Sublevel level : GRIDS) {
            LevelLayout layout = new LevelLayout(level, 99, Feature.ALL);
            for (int cx = -60; cx < 60; cx++) {
                for (int cz = -60; cz < 60; cz++) {
                    rooms.add(layout.room(cx, cz));
                    garden |= layout.isGarden(cx, cz);
                    locked |= layout.isLocked(cx, cz);
                    if (layout.room(cx, cz) == LevelLayout.Room.EXIT) reached.add(layout.exit(cx, cz));
                }
            }
        }
        assertTrue(rooms.equals(EnumSet.allOf(LevelLayout.Room.class)), "missing rooms, only found " + rooms);
        assertTrue(garden && locked, "missing region");
        for (Sublevel level : Sublevel.values()) {
            if (level.isBeyondLevel0()) assertTrue(reached.contains(level), "nothing leads to " + level);
        }
        LevelLayout alone = new LevelLayout(Sublevel.LEVEL_2, 99, EnumSet.of(Feature.LEVEL_2));
        for (int c = 0; c < 50; c++) assertTrue(alone.exit(c, c) == null, "exit to a level that is switched off");
    }

    /** One door per level, each with a button spot and darkness behind it, and a clear way along the corridor. */
    @Test
    void theHubWorks() {
        for (HubLayout.Door door : HubLayout.Door.values()) {
            if (door == HubLayout.Door.SEALED) continue;
            int x = door.x();
            boolean north = door.z() < 0;
            assertTrue(HubLayout.door(x, north) == door, door + " is not where it says");
            int lane = north ? -HubLayout.HALF_WIDTH : HubLayout.HALF_WIDTH;
            assertTrue(HubLayout.isOpen(x, lane) && HubLayout.isOpen(x + 1, lane), door + " cannot be reached");
            assertTrue(!HubLayout.isOpen(x + 1, lane + Integer.signum(lane)), door + " has no wall for its button");
        }
        for (int x = -HubLayout.HALF_LENGTH; x <= HubLayout.HALF_LENGTH; x++) {
            int open = 0;
            for (int z = -HubLayout.HALF_WIDTH; z <= HubLayout.HALF_WIDTH; z++) {
                if (HubLayout.isOpen(x, z)) open++;
            }
            assertTrue(open >= 2, "blocked at " + x);
        }
    }
}
