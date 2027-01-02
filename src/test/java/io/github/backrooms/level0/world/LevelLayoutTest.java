package io.github.backrooms.level0.world;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

class LevelLayoutTest {
    private static final List<Sublevel> GRIDS = List.of(Sublevel.LEVEL_2, Sublevel.LEVEL_3, Sublevel.LEVEL_4, Sublevel.ELECTROPOLIS);
    private static final List<Sublevel> HALLS = List.of(Sublevel.CORRIDOR, Sublevel.MALIGNANCE, Sublevel.INVERTED);
    private static final Set<LevelLayout.Spot> NOTHING = EnumSet.of(LevelLayout.Spot.VOID, LevelLayout.Spot.FOG, LevelLayout.Spot.FRAGMENT, LevelLayout.Spot.BRIDGE_RAIL);
    private static final int MIN = -480, SIZE = 960;
    /** The detour around one of Level 4's open spaces can be this long. */
    private static final int DETOUR = 220;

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
                for (int x = MIN + DETOUR; x < MIN + SIZE - DETOUR; x++) {
                    for (int z = MIN + DETOUR; z < MIN + SIZE - DETOUR; z++) {
                        boolean centre = Math.floorMod(x, layout.size) == layout.size / 2 && Math.floorMod(z, layout.size) == layout.size / 2;
                        boolean doorway = layout.spot(x, z) == LevelLayout.Spot.THRESHOLD;
                        if (doorway) doorways++;
                        LevelLayout.Room room = layout.room(layout.cell(x), layout.cell(z));
                        // Dead space has no floor, and meeting rooms have their table in the middle.
                        if (centre && (room == LevelLayout.Room.WELL || room == LevelLayout.Room.ABYSS)) continue;
                        if (centre && room == LevelLayout.Room.CONFERENCE) {
                            assertTrue(seen[(x - 5 - MIN) * SIZE + z - 5 - MIN], "cut off: " + room + " " + x + "," + z + " seed " + seed);
                            continue;
                        }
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
            // Level 1.1 comes apart on purpose after that: see theCorridorAlwaysHolds.
            for (int x = -40; x < (level == Sublevel.CORRIDOR ? LevelLayout.HOLES_FROM : 900); x++) {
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
        for (Sublevel level : Sublevel.values()) {
            if (!level.hasLayout() || HALLS.contains(level)) continue;
            LevelLayout layout = new LevelLayout(level, 99, Feature.ALL);
            for (int cx = -160; cx < 160; cx++) {
                for (int cz = -160; cz < 160; cz++) {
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
            if (level.hasLayout()) assertTrue(reached.contains(level), "nothing leads to " + level);
        }
        LevelLayout alone = new LevelLayout(Sublevel.LEVEL_2, 99, EnumSet.of(Feature.LEVEL_2));
        for (int c = 0; c < 50; c++) assertTrue(alone.exit(c, c) == null, "exit to a level that is switched off");
    }

    /** However far down Level 1.1 somebody goes, there is always a strip of floor that leads on, and back. */
    @Test
    void theCorridorAlwaysHolds() {
        for (long seed = 0; seed < 6; seed++) {
            LevelLayout layout = new LevelLayout(Sublevel.CORRIDOR, seed * 31, Feature.ALL);
            int length = 4000, width = 21, holes = 0;
            boolean[] seen = new boolean[length * width];
            ArrayDeque<int[]> queue = new ArrayDeque<>(List.of(new int[] {0, 0}));
            int furthest = 0;
            while (!queue.isEmpty()) {
                int[] at = queue.poll();
                furthest = Math.max(furthest, at[0]);
                for (int[] step : LevelLayout.SIDES) {
                    int x = at[0] + step[0], z = at[1] + step[1];
                    if (x < 0 || x >= length || Math.abs(z) > width / 2) continue;
                    if (layout.spot(x, z) == LevelLayout.Spot.VOID) holes++;
                    int i = x * width + z + width / 2;
                    if (seen[i] || !layout.spot(x, z).walkable) continue;
                    seen[i] = true;
                    queue.add(new int[] {x, z});
                }
            }
            assertTrue(furthest == length - 1, "the floor ends at " + furthest + " seed " + seed);
            assertTrue(holes > 200, "nothing is missing");
        }
    }

    /** Windows of Level 4 are between an office and nothing, and the dangerous ones are the exception. */
    @Test
    void windowsLookOutOnNothing() {
        LevelLayout layout = new LevelLayout(Sublevel.LEVEL_4, 4, Feature.ALL);
        int safe = 0, haunted = 0, open = 0;
        for (int x = -600; x < 600; x++) {
            for (int z = -600; z < 600; z++) {
                LevelLayout.Spot spot = layout.spot(x, z);
                if (spot == LevelLayout.Spot.SAFE_WINDOW) safe++;
                else if (spot == LevelLayout.Spot.HAUNTED_WINDOW) haunted++;
                else if (spot == LevelLayout.Spot.OPEN_WINDOW) open++;
                else continue;
                boolean void_ = false;
                for (int[] side : LevelLayout.SIDES) void_ |= NOTHING.contains(layout.spot(x + side[0], z + side[1]));
                assertTrue(void_, "a window onto a wall at " + x + "," + z);
            }
        }
        assertTrue(haunted > 50 && open > 50 && safe > haunted, safe + " safe, " + haunted + " haunted, " + open + " open");
    }

    /** One door per level, each with a button spot and darkness behind it, and a clear way along the corridor. */
    @Test
    void theHubWorks() {
        Set<Sublevel> reached = EnumSet.noneOf(Sublevel.class);
        for (HubLayout.Door door : HubLayout.Door.all()) {
            int x = door.x(), inward = door.north() ? 1 : -1;
            assertTrue(HubLayout.door(x, door.north()) == door, door + " is not where it says");
            assertTrue(HubLayout.isOpen(x, door.z() + inward * 2) && HubLayout.isOpen(x + 1, door.z() + inward * 2), door + " cannot be reached");
            assertTrue(!HubLayout.isOpen(x + 1, door.z() + inward), door + " has no wall for its button");
            assertTrue(java.nio.file.Files.exists(java.nio.file.Path.of("src/main/resources/assets/backrooms_level0/textures/block/level_sign_" + door.symbol() + ".png")), door + " has no symbol");
            if (door.destination() != null) assertTrue(reached.add(door.destination()), door + " is there twice");
        }
        // Every dimension has a door, now and in the future. Level ! and Level 974 are connected to nothing.
        for (Sublevel sublevel : Sublevel.values()) {
            boolean apart = sublevel == Sublevel.HUB || sublevel == Sublevel.KITTYS_HOUSE || sublevel == Sublevel.LEVEL_RUN;
            if (sublevel.host() == null) assertTrue(reached.contains(sublevel) != apart, sublevel + " and the Hub");
        }
        for (int x = HubLayout.west(); x < HubLayout.east(); x++) {
            int along = 0;
            for (int z = HubLayout.MIDDLE - 60; z <= HubLayout.MIDDLE + 60; z++) if (HubLayout.isOpen(x, z) && HubLayout.isOpen(x + 1, z)) along++;
            assertTrue(along >= HubLayout.HALF_WIDTH * 2, "too narrow at " + x);
        }
        // Nobody sees the far end from the middle.
        assertTrue(Math.abs(HubLayout.across(HubLayout.east(), HubLayout.MIDDLE)) > HubLayout.HALF_WIDTH, "straight");
    }

    /** Level 4's open spaces are about ten chunks across, and can be walked around and across. */
    @Test
    void theOpenSpacesAreVast() {
        LevelLayout layout = new LevelLayout(Sublevel.LEVEL_4, 11, Feature.ALL);
        int widest = 0, bridges = 0, cells = 0;
        for (int cz = -100; cz < 100; cz++) {
            int run = 0;
            for (int cx = -100; cx < 100; cx++) {
                run = layout.isAbyss(cx, cz) ? run + 1 : 0;
                if (run > 0) cells++;
                widest = Math.max(widest, run * layout.size);
                if (layout.isAbyss(cx, cz) && layout.spot(cx * 12 + 6, cz * 12 + 6) == LevelLayout.Spot.BRIDGE) bridges++;
            }
        }
        assertTrue(widest >= 144 && widest <= 220, "widest " + widest);
        assertTrue(bridges > 20 && cells > 1000, bridges + " bridge cells, " + cells + " open cells");
    }

    /** No drainage pit may open into the void, whichever cell its neighbours belong to. */
    @Test
    void pitsAreLined() {
        LevelLayout layout = new LevelLayout(Sublevel.LEVEL_2, 3, Feature.ALL);
        Set<LevelLayout.Spot> pit = EnumSet.of(LevelLayout.Spot.PIT, LevelLayout.Spot.CATWALK, LevelLayout.Spot.PIT_LADDER, LevelLayout.Spot.SHAFT_PIPE);
        int lined = 0;
        for (int x = -300; x < 300; x++) {
            for (int z = -300; z < 300; z++) {
                if (!pit.contains(layout.spot(x, z))) continue;
                for (int[] side : LevelLayout.SIDES) {
                    int nx = x + side[0], nz = z + side[1];
                    assertTrue(pit.contains(layout.spot(nx, nz)) || layout.isPitWall(nx, nz), "open pit at " + x + "," + z);
                    lined++;
                }
            }
        }
        assertTrue(lined > 1000, "no pits");
    }
}
