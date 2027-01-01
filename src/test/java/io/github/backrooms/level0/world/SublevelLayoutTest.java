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
    private static final List<Sublevel> MAZES = List.of(Sublevel.ZENITH, Sublevel.INFIRMARY, Sublevel.REMINISCENCE);

    /** Walls and furniture must never cut anything off, including the doorways out. */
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
                        assertTrue(seen[(x + 4) * size + z + 4], "sealed " + where);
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

    /** Each level has one door in the Hub, each door is wide enough, and the arrival point is clear. */
    @Test
    void theHubHasEveryDoorOnce() {
        EnumSet<HubLayout.Door> found = EnumSet.noneOf(HubLayout.Door.class);
        for (int index = -3; index <= 3; index++) {
            for (boolean north : new boolean[] {true, false}) {
                int x = index * HubLayout.SPACING;
                HubLayout.Door door = HubLayout.door(x, north);
                assertTrue(found.add(door) || door == HubLayout.Door.SEALED, door + " appears twice");
                assertTrue(HubLayout.doorOffset(x) == 0 && HubLayout.isOpen(x + 2, 0), "door outside the tunnel");
            }
        }
        assertTrue(found.equals(EnumSet.allOf(HubLayout.Door.class)), "missing doors, only found " + found);
        assertTrue(HubLayout.isOpen(0, 0) && HubLayout.ceiling(HubLayout.HALF_WIDTH) >= 8, "no room to arrive");
    }
}
