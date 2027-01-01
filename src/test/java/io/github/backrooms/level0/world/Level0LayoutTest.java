package io.github.backrooms.level0.world;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.EnumSet;

import org.junit.jupiter.api.Test;

class Level0LayoutTest {
    /** Every cell centre in a large area must be walkable from every other. */
    @Test
    void allCellCentresAreConnected() {
        int manilaRooms = 0;
        for (long seed = 0; seed < 40; seed++) {
            Level0Layout layout = new Level0Layout(seed * 7919L - 100);
            int min = -256, size = 512;
            boolean[] seen = new boolean[size * size];
            ArrayDeque<int[]> queue = new ArrayDeque<>();
            queue.add(new int[] {4 - min, 4 - min});
            seen[(4 - min) * size + 4 - min] = true;
            int[][] steps = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            while (!queue.isEmpty()) {
                int[] at = queue.poll();
                for (int[] step : steps) {
                    int x = at[0] + step[0], z = at[1] + step[1];
                    if (x < 0 || z < 0 || x >= size || z >= size || seen[x * size + z]) continue;
                    if (!walkable(layout, x + min, z + min)) continue;
                    seen[x * size + z] = true;
                    queue.add(new int[] {x, z});
                }
            }
            for (int x = 4; x < size; x += Level0Layout.CELL) {
                for (int z = 4; z < size; z += Level0Layout.CELL) {
                    if (layout.isManila(Math.floorDiv(x + min, Level0Layout.CELL), Math.floorDiv(z + min, Level0Layout.CELL))) {
                        // Its cell centres are furniture, so check a free corner of the room instead.
                        int mx = Math.floorDiv(x, 16) * 16 + 4, mz = Math.floorDiv(z, 16) * 16 + 4;
                        manilaRooms++;
                        assertTrue(seen[mx * size + mz], "sealed Manila Room at " + (mx + min) + "," + (mz + min) + " seed " + seed);
                        continue;
                    }
                    assertTrue(seen[x * size + z], "sealed cell at " + (x + min) + "," + (z + min) + " seed " + seed);
                }
            }
        }
        assertTrue(manilaRooms > 0, "no Manila Room was tested");
    }

    private static boolean walkable(Level0Layout layout, int x, int z) {
        if (layout.isWall(x, z) || layout.isPit(x, z) || layout.isThreshold(x, z)) return false;
        boolean shell = Math.floorMod(x, 16) != 0 && Math.floorMod(z, 16) != 0;
        if (!shell || !layout.isManila(Math.floorDiv(x, Level0Layout.CELL), Math.floorDiv(z, Level0Layout.CELL))) return true;
        return switch (layout.manilaTile(x, z)) {
            case CORRIDOR, FLOOR, DOOR_NORTH_SOUTH, DOOR_EAST_WEST -> true;
            default -> false;
        };
    }

    /** Each kind of room has to exist within a few minutes' walk, and its doorway must be reachable. */
    @Test
    void everySpecialRoomTurnsUp() {
        for (long seed = 0; seed < 20; seed++) {
            Level0Layout layout = new Level0Layout(seed * 104729L + 5);
            EnumSet<Level0Layout.Room> found = EnumSet.noneOf(Level0Layout.Room.class);
            for (int cx = -80; cx < 80; cx++) {
                for (int cz = -80; cz < 80; cz++) {
                    Level0Layout.Room room = layout.room(cx, cz);
                    found.add(room);
                    if (room.leadsTo == null) continue;
                    int x = cx * Level0Layout.CELL, z = cz * Level0Layout.CELL;
                    assertTrue(layout.isThreshold(x + 6, z + 7), "no doorway in " + room);
                    assertTrue(walkable(layout, x + 6, z + 6) && walkable(layout, x + 6, z + 5), "blocked doorway in " + room);
                }
            }
            for (Level0Layout.Room room : Level0Layout.Room.values()) {
                assertTrue(found.contains(room), room + " is missing within 640 blocks, seed " + seed);
            }
        }
    }

    @Test
    void arrivalsAreNeverTraps() {
        Level0Layout layout = new Level0Layout(42);
        for (int cx = -60; cx < 60; cx++) {
            for (int cz = -60; cz < 60; cz++) {
                int[] cell = layout.safeCell(cx, cz);
                int x = cell[0] * Level0Layout.CELL + 4, z = cell[1] * Level0Layout.CELL + 4;
                assertTrue(walkable(layout, x, z), "blocked arrival");
                assertTrue(layout.room(cell[0], cell[1]) != Level0Layout.Room.RED, "arrived in a red room");
            }
        }
    }
}
