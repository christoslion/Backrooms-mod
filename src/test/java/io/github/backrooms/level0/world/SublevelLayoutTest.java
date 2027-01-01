package io.github.backrooms.level0.world;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class SublevelLayoutTest {
    private static final int CELL = Level0Layout.CELL;
    private static final List<Sublevel> MAZES = List.of(Sublevel.ZENITH, Sublevel.REMODELED, Sublevel.ICY,
            Sublevel.INFIRMARY, Sublevel.REMINISCENCE);

    /** Walls, ice cubes and furniture must never cut anything off, including the doorways out. */
    @Test
    void everythingIsReachable() {
        for (Sublevel sublevel : MAZES) {
            for (long seed = 0; seed < 12; seed++) {
                SublevelLayout layout = new SublevelLayout(sublevel, seed * 7919L - 100);
                int min = -192, size = 384;
                boolean[] seen = new boolean[size * size];
                ArrayDeque<int[]> queue = new ArrayDeque<>();
                int[] start = layout.arrivalCell(0, 0);
                int sx = start[0] * CELL + 4 - min, sz = start[1] * CELL + 4 - min;
                assertTrue(layout.tile(sx + min, sz + min).walkable(), "blocked arrival in " + sublevel);
                queue.add(new int[] {sx, sz});
                seen[sx * size + sz] = true;
                int[][] steps = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                while (!queue.isEmpty()) {
                    int[] at = queue.poll();
                    for (int[] step : steps) {
                        int x = at[0] + step[0], z = at[1] + step[1];
                        if (x < 0 || z < 0 || x >= size || z >= size || seen[x * size + z]) continue;
                        if (!layout.tile(x + min, z + min).walkable()) continue;
                        seen[x * size + z] = true;
                        queue.add(new int[] {x, z});
                    }
                }
                for (int x = 0; x < size; x += CELL) {
                    for (int z = 0; z < size; z += CELL) {
                        SublevelLayout.Room room = layout.room((x + min) / CELL, (z + min) / CELL);
                        String where = sublevel + " " + room + " at " + (x + min) + "," + (z + min) + " seed " + seed;
                        boolean cube = room == SublevelLayout.Room.CUBE;
                        assertTrue(seen[(x + (cube ? 1 : 4)) * size + z + (cube ? 1 : 4)], "sealed " + where);
                        if (room == SublevelLayout.Room.EXIT || room == SublevelLayout.Room.STAIRS) {
                            assertTrue(seen[(x + 6) * size + z + 6], "unreachable doorway: " + where);
                            assertTrue(!layout.tile(x + min + 6, z + min + 7).walkable(), "no doorway: " + where);
                        }
                    }
                }
            }
        }
    }

    @Test
    void everyRoomTurnsUpSomewhere() {
        Map<Sublevel, EnumSet<SublevelLayout.Room>> found = new EnumMap<>(Sublevel.class);
        EnumSet<SublevelLayout.Room> all = EnumSet.noneOf(SublevelLayout.Room.class);
        for (Sublevel sublevel : MAZES) {
            SublevelLayout layout = new SublevelLayout(sublevel, 99);
            EnumSet<SublevelLayout.Room> rooms = EnumSet.noneOf(SublevelLayout.Room.class);
            for (int cx = -64; cx < 64; cx++) {
                for (int cz = -64; cz < 64; cz++) rooms.add(layout.room(cx, cz));
            }
            found.put(sublevel, rooms);
            all.addAll(rooms);
        }
        assertTrue(all.equals(EnumSet.allOf(SublevelLayout.Room.class)), "missing rooms, only found " + found);
    }

    /** Walks the Red Rooms from the start and expects to come out at the next copy of the start. */
    @Test
    void redRoomsAreOneSeamlessLoop() {
        int width = RedRoomsLayout.PERIOD * 3;
        boolean[] seen = new boolean[width * RedRoomsLayout.LANE * 3];
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(new int[] {RedRoomsLayout.START_U, RedRoomsLayout.LANE + RedRoomsLayout.START_V});
        int[][] steps = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        boolean around = false;
        while (!queue.isEmpty()) {
            int[] at = queue.poll();
            for (int[] step : steps) {
                int x = at[0] + step[0], z = at[1] + step[1];
                if (x < 0 || x >= width || !RedRoomsLayout.isOpen(x, z)) continue;
                assertTrue(z >= RedRoomsLayout.LANE && z < RedRoomsLayout.LANE * 2, "leaked into another lane");
                int index = x * RedRoomsLayout.LANE * 3 + z;
                if (seen[index]) continue;
                seen[index] = true;
                queue.add(new int[] {x, z});
                around |= x == RedRoomsLayout.START_U + RedRoomsLayout.PERIOD;
            }
        }
        assertTrue(around, "the last room does not lead back to the first");

        for (int x = -500; x < 900; x++) {
            int shift = RedRoomsLayout.wrap(x + 0.5);
            assertTrue(RedRoomsLayout.wrap(x + shift + 0.5) == 0, "moved into another wrap at " + x);
            assertTrue(Math.floorDiv(x + shift, RedRoomsLayout.POCKET) == Math.floorDiv(x, RedRoomsLayout.POCKET), "left the pocket at " + x);
            for (int z = 0; z < RedRoomsLayout.LANE; z++) {
                assertTrue(RedRoomsLayout.depth(x, z) == RedRoomsLayout.depth(x + shift, z)
                        && RedRoomsLayout.hash(x, z, 1) == RedRoomsLayout.hash(x + shift, z, 1), "visible seam at " + x);
            }
        }
    }
}
