package io.github.backrooms.level0.world;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.EnumSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class Level0LayoutTest {
    private static final int CELL = Level0Layout.CELL;

    private static Level0Layout layout(long seed) {
        return new Level0Layout(seed, Feature.ALL);
    }

    /** Every room in a large area must be walkable from every other, zones and all. */
    @Test
    void everythingIsConnected() {
        int manilaRooms = 0, doorways = 0;
        EnumSet<Level0Layout.ZoneType> zones = EnumSet.noneOf(Level0Layout.ZoneType.class);
        for (long seed = 0; seed < 12; seed++) {
            Level0Layout layout = layout(seed * 7919L - 100);
            int min = -512, size = 1024;
            boolean[] seen = new boolean[size * size];
            ArrayDeque<int[]> queue = new ArrayDeque<>();
            int[] start = layout.safeCell(0, 0);
            int sx = start[0] * CELL + 4 - min, sz = start[1] * CELL + 4 - min;
            queue.add(new int[] {sx, sz});
            seen[sx * size + sz] = true;
            int[][] steps = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            while (!queue.isEmpty()) {
                int[] at = queue.poll();
                for (int[] step : steps) {
                    int x = at[0] + step[0], z = at[1] + step[1];
                    if (x < 0 || z < 0 || x >= size || z >= size || seen[x * size + z]) continue;
                    if (!layout.isWalkable(x + min, z + min)) continue;
                    seen[x * size + z] = true;
                    queue.add(new int[] {x, z});
                }
            }
            // Rooms at the very edge may only be reachable from outside the tested area.
            for (int x = CELL * 2; x < size - CELL * 2; x += CELL) {
                for (int z = CELL * 2; z < size - CELL * 2; z += CELL) {
                    int cx = (x + min) / CELL, cz = (z + min) / CELL;
                    Level0Layout.Room room = layout.room(cx, cz);
                    zones.add(layout.zone(cx, cz).type());
                    String where = room + " at " + (x + min) + "," + (z + min) + " seed " + seed;
                    if (room == Level0Layout.Room.MANILA) {
                        // Its cell centres are furniture, so check a free corner of the room instead.
                        manilaRooms++;
                        assertTrue(seen[(Math.floorDiv(x, 16) * 16 + 4) * size + Math.floorDiv(z, 16) * 16 + 4], "sealed " + where);
                        continue;
                    }
                    int offset = room == Level0Layout.Room.CUBE ? 1 : 4;
                    assertTrue(seen[(x + offset) * size + z + offset], "sealed " + where);
                    if (room.leadsTo != null) {
                        doorways++;
                        assertTrue(layout.decor(x + min + 6, z + min + 7) == Tile.THRESHOLD, "no doorway: " + where);
                        assertTrue(seen[(x + 6) * size + z + 6], "unreachable doorway: " + where);
                    }
                    if (room == Level0Layout.Room.STAIRWELL) assertTrue(seen[(x + 6) * size + z + 5], "unreachable ladder: " + where);
                }
            }
        }
        assertTrue(manilaRooms > 0 && doorways > 0 && zones.size() == Level0Layout.ZoneType.values().length, "the test missed something");
    }

    @Test
    void everySpecialRoomTurnsUp() {
        // Sub-levels are rare these days, and doorways are more common further out.
        for (long seed = 0; seed < 4; seed++) {
            Level0Layout layout = layout(seed * 104729L + 5);
            EnumSet<Level0Layout.Room> found = EnumSet.noneOf(Level0Layout.Room.class);
            for (int cx = -400; cx < 400; cx++) {
                for (int cz = -400; cz < 400; cz++) found.add(layout.room(cx, cz));
            }
            for (Level0Layout.Room room : Level0Layout.Room.values()) {
                assertTrue(found.contains(room), room + " is missing within 3200 blocks, seed " + seed);
            }
        }
    }

    /** Switching a feature off removes exactly that feature. */
    @Test
    void featuresCanBeSwitchedOff() {
        for (Feature off : Feature.values()) {
            Set<Feature> features = EnumSet.allOf(Feature.class);
            features.remove(off);
            Level0Layout all = layout(77), some = new Level0Layout(77, features);
            for (int cx = -128; cx < 128; cx++) {
                for (int cz = -128; cz < 128; cz++) {
                    Level0Layout.Room room = some.room(cx, cz);
                    Level0Layout.ZoneType zone = some.zone(cx, cz).type();
                    assertTrue(room.leadsTo == null || room.leadsTo.feature != off, off + " still has doorways");
                    assertTrue(zone.feature != off, off + " still has zones");
                    assertTrue(off != Feature.MANILA_ROOM || room != Level0Layout.Room.MANILA, "still has a Manila Room");
                    Level0Layout.ZoneType before = all.zone(cx, cz).type();
                    assertTrue(zone == before || before.feature == off, "switching off " + off + " changed a " + before + " zone");
                }
            }
        }
    }

    @Test
    void arrivalsAreNeverTraps() {
        Level0Layout layout = layout(42);
        for (int cx = -100; cx < 100; cx++) {
            for (int cz = -100; cz < 100; cz++) {
                int[] cell = layout.safeCell(cx, cz);
                assertTrue(layout.isWalkable(cell[0] * CELL + 4, cell[1] * CELL + 4), "blocked arrival");
                assertTrue(layout.zone(cell[0], cell[1]).type() == Level0Layout.ZoneType.NONE, "arrived inside a zone");
            }
        }
    }

    /** Being moved by one period must not change anything a player can see, and must never put them in a wall. */
    @Test
    void theRedRoomsRepeatSeamlessly() {
        int zones = 0;
        for (long seed = 0; seed < 30; seed++) {
            Level0Layout layout = layout(seed * 31 + 3);
            for (int tile = 0; tile < 16; tile++) {
                Level0Layout.Zone zone = null;
                for (int i = 0; i < 32 * 32 && zone == null; i++) {
                    Level0Layout.Zone at = layout.zone(tile * 32 + i % 32, i / 32);
                    if (at.type() == Level0Layout.ZoneType.RED) zone = at;
                }
                if (zone == null) continue;
                zones++;
                int x0 = zone.cx() * CELL, z0 = zone.cz() * CELL, period = RedRoomsLayout.PERIOD_BLOCKS;
                // The outermost cell is the faded edge, which is out of sight when players are moved.
                for (int x = CELL; x < period * 3 - CELL; x++) {
                    for (int z = CELL; z < period * 3 - CELL; z++) {
                        int mx = period + x % period, mz = period + z % period;
                        boolean same = layout.isWall(x0 + x, z0 + z) == layout.isWall(x0 + mx, z0 + mz)
                                && layout.decor(x0 + x, z0 + z) == layout.decor(x0 + mx, z0 + mz)
                                && layout.isLight(x0 + x, z0 + z) == layout.isLight(x0 + mx, z0 + mz)
                                && layout.columnHash(x0 + x, z0 + z, 51) == layout.columnHash(x0 + mx, z0 + mz, 51);
                        assertTrue(same, "visible seam at " + x + "," + z + " seed " + seed);
                    }
                }
            }
        }
        assertTrue(zones > 5, "the test found no red zones");
        for (int local = 0; local < RedRoomsLayout.PERIOD_BLOCKS * 3; local++) {
            int moved = local + RedRoomsLayout.wrap(local);
            assertTrue(!RedRoomsLayout.isCore(local) || moved == local, "moved while still in the middle");
            if (local >= 16 && local < RedRoomsLayout.PERIOD_BLOCKS * 3 - 16) {
                assertTrue(RedRoomsLayout.wrap(moved) == 0, "moved twice from " + local);
            }
        }
    }
}
