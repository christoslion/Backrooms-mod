package io.github.backrooms.level0.world;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;

/**
 * Decides what stands in each column of Levels 1 to 4 and their sub-levels. No Minecraft imports,
 * so it is unit tested. Everything is ordinary solid geometry: nothing loops, overlaps or moves you.
 *
 * Level 1 is a {@link GarageLayout}. Levels 2 to 4 are grids of cells whose connections come from a {@link Level0Layout} with another
 * seed, which guarantees that every cell can be reached. In return nothing solid may stand on a
 * cell's centre cross, except in rooms that leave a walkway around their edge. Doorways and outposts
 * are where {@link Sites} puts them. Levels 1.1, 1.3, 1.5 and 3.5 are laid out by hand.
 */
public final class LevelLayout {
    public enum Room {
        OPEN, EXIT, HALL, OUTPOST,
        STORES, LOUNGE, SHAFT,                                                  // 2 and 2.1
        GENERATORS, BOILERS, ASSEMBLY, SANCTUM, CAGE, TRANSFORMERS, CONTROL,    // 3
        CUBICLES, BREAK_ROOM, RECORDS, CONFERENCE, SERVERS, COPY_ROOM, WELL, ABYSS, GALLERY     // 4
    }

    /** What a column contains between floor and ceiling. */
    public enum Spot {
        VOID(false), FLOOR(true), WALL(false), PILLAR(false), FRAME(false), THRESHOLD(true),
        LOCKED_DOOR(false), MACHINE(false), WINDOW(false), BARS(false), PYLON(false), LADDER(false),
        CRATE(false), TROLLEY(false), DRUM(false), TOOLBOX(false), LOCKER(false), REBAR(false),
        GENERATOR(false), STATUE(false), DESK(false), COMPUTER(false), CHAIR(false), FALLEN_CHAIR(false),
        CABINET(false), VENDING_MACHINE(false), WATER_COOLER(false), PARTITION_X(false), PARTITION_Z(false),
        PUDDLE(true), SLUDGE(true), PLANT(true), RUIN(false),
        PIT(false), CATWALK(true), PIT_LADDER(false), SHAFT_PIPE(false),          // 2
        TRANSFORMER(false), CONTROL_DESK(false),                                  // 3
        TABLE(false), RACK(false), SHELF(false), COPIER(false),                   // 4
        SAFE_WINDOW(false), HAUNTED_WINDOW(false), OPEN_WINDOW(false), FOG(false), FRAGMENT(false), BRIDGE(true), BRIDGE_RAIL(false),
        COUNTER(false);                   // outposts

        public final boolean walkable;

        Spot(boolean walkable) {
            this.walkable = walkable;
        }
    }

    /** What runs along the ceiling. */
    public enum Line { NONE, PIPE, CONDUIT }

    /** Steps to the north, east, south and west. */
    static final int[][] SIDES = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

    // Level 1.1 starts at x = 0 and never ends.
    static final int[] SECTORS = {160, 360, 600, 900};
    /** Half the width of each sector, and how high it is. */
    private static final int[] SECTOR_HALF = {2, 3, 4, 5, 7}, SECTOR_HEIGHT = {4, 5, 8, 6, 12};
    /** Level 4: one vast open space at most per this many cells. */
    private static final int ABYSS_TILE = 34;
    /** From here on the floor has holes, and the walls a little later. */
    static final int HOLES_FROM = 360, GAPS_FROM = 600;
    // Level 1.3: a main hallway along x with eight rooms on either side.
    static final int WARD = 12, WARDS = 8, WARD_DEPTH = 12;
    // Level 1.5 repeats every so many blocks, with a wide dark part in the middle of each stretch.
    static final int INVERTED_PERIOD = 128, DARK_FROM = 44, DARK_TO = 83, DARK_HALF = 14;
    // Level 3.5: city blocks.
    static final int BLOCK = 32, STREET = 10;

    public final Sublevel level;
    /** Blocks per cell, for the levels that have cells. */
    public final int size;
    private final Level0Layout maze;
    private final Set<Feature> features;
    /** The centre cross of a cell covers these offsets. */
    private final int from, to;
    /** Only Level 1 has one. */
    public final @Nullable GarageLayout garage;
    private final @Nullable Sites sites, regions;
    private final @Nullable Outpost outpost;
    private final int[] outpostCell;

    /** As the seed has it, without anything that players have changed. */
    public LevelLayout(Sublevel level, long seed, Set<Feature> features) {
        this(level, seed, features, Placement.SEEDED);
    }

    public LevelLayout(Sublevel level, long seed, Set<Feature> features, Placement placement) {
        this.level = level;
        this.features = features;
        this.maze = Level0Layout.bare(seed ^ (0x6A09E667F3BCC909L * level.salt));
        this.size = switch (level) {
            case LEVEL_1 -> GarageLayout.MODULE;
            case LEVEL_2 -> 10;
            case LEVEL_4 -> 12;
            case ELECTROPOLIS -> BLOCK;
            default -> 16;
        };
        this.from = size / 2 - 1;
        this.to = size / 2 + 1;
        this.garage = level == Sublevel.LEVEL_1 ? new GarageLayout(maze, features, placement) : null;
        Sites.Hash hash = (x, z, salt) -> maze.hash(x, z, 400 + salt);
        this.outpost = level == Sublevel.LEVEL_2 && features.contains(Feature.EL3A) ? Outpost.EL3A
                : level == Sublevel.LEVEL_4 && features.contains(Feature.OFFICE_MARKET) ? Outpost.OFFICE_MARKET : null;
        this.outpostCell = outpost == null ? new int[2] : placement.outpost(outpost, Sites.suggest(hash, outpost, size));
        this.regions = level != Sublevel.LEVEL_2 ? null : new Sites(hash, placement, features, size, (cx, cz) -> false, null, List.of(), List.of());
        this.sites = switch (level) {
            case LEVEL_1 -> garage.sites();
            case LEVEL_2 -> new Sites(hash, placement, features, size, this::isOutpost, Sublevel.LEVEL_3,
                    List.of(Sublevel.LEVEL_1), List.of(Sublevel.LEVEL_4));
            case LEVEL_3 -> new Sites(hash, placement, features, size, this::isOutpost, Sublevel.LEVEL_4,
                    List.of(Sublevel.LEVEL_2), List.of(Sublevel.ELECTROPOLIS));
            // Without Level 5, the Hub stands in for it.
            case LEVEL_4 -> new Sites(hash, placement, features, size, (cx, cz) -> isOutpost(cx, cz) || isNearAbyss(cx, cz),
                    features.contains(Feature.LEVEL_5) ? Sublevel.LEVEL_5 : Sublevel.HUB, List.of(Sublevel.LEVEL_3, Sublevel.LEVEL_2), List.of());
            default -> null;
        };
    }

    public boolean isOutpost(int cx, int cz) {
        return outpost != null && cx >= outpostCell[0] && cz >= outpostCell[1]
                && cx < outpostCell[0] + outpost.cells && cz < outpostCell[1] + outpost.cells;
    }

    public @Nullable Outpost outpostAt(int x, int z) {
        return garage != null ? garage.outpost(cell(x), cell(z)) : isOutpost(cell(x), cell(z)) ? outpost : null;
    }

    /** Doorways of this level, or null where they are laid out by hand. */
    public @Nullable Sites sites() {
        return sites;
    }

    public int hash(int x, int z, int salt) {
        return maze.hash(x, z, 200 + salt);
    }

    private int percent(int x, int z, int salt) {
        return hash(x, z, salt) % 100;
    }

    int cell(int block) {
        return Math.floorDiv(block, size);
    }

    // ------------------------------------------------------------------ regions and rooms

    /** Level 1.2 is a region of Level 1: the concrete simply turns into grass. */
    public boolean isGarden(int cx, int cz) {
        return garage != null && garage.isGarden(cx, cz);
    }

    /** Level 2.1 is a region of Level 2. Assumption: the wiki's single stairwell became its open edge. */
    public boolean isLocked(int cx, int cz) {
        if (regions == null || isOutpost(cx, cz)) return false;
        int[] centre = regions.region(Feature.LOCKED, cx, cz, LOCKED_TILE, LOCKED_MARGIN, 54);
        if (centre == null) return false;
        int dx = cx - centre[0], dz = cz - centre[1];
        return dx * dx + dz * dz <= 20 + hash(cx, cz, 1) % 14;
    }

    private static final int LOCKED_TILE = 640, LOCKED_MARGIN = 6;

    /** The cell in the middle of the closest region that is called this, or null if there is none. */
    int @Nullable [] nearestRegion(Feature what, int cx, int cz) {
        if (what == Feature.CONCRETE_GARDEN && garage != null) return garage.nearestGarden(cx, cz);
        return what == Feature.LOCKED && regions != null ? regions.nearestRegion(what, cx, cz, LOCKED_TILE, LOCKED_MARGIN, 54) : null;
    }

    /** Which of the journal's places a block belongs to. Level 1's garden and outposts are on its main floor. */
    public Feature place(int x, int y, int z) {
        if (garage != null && y < BASE_Y) return level.feature;
        Outpost here = garage != null && y >= BASE_Y + GarageLayout.STOREY ? null : outpostAt(x, z);
        if (here != null) return here.feature;
        return isGarden(cell(x), cell(z)) ? Feature.CONCRETE_GARDEN : isLocked(cell(x), cell(z)) ? Feature.LOCKED : level.feature;
    }

    /** The y of the main floor, the same as the generators' FLOOR_Y. */
    private static final int BASE_Y = 32;

    private boolean isExit(int cx, int cz) {
        return sites != null && sites.at(cx, cz) != null;
    }

    public Room room(int cx, int cz) {
        int r = percent(cx, cz, 2);
        switch (level) {
            case LEVEL_1 -> {
                return isExit(cx, cz) ? Room.EXIT : garage.outpost(cx, cz) != null ? Room.OUTPOST : Room.OPEN;
            }
            case LEVEL_2 -> {
                if (isOutpost(cx, cz)) return Room.OUTPOST;
                if (isExit(cx, cz)) return Room.EXIT;
                if (isLocked(cx, cz)) return r < 30 ? Room.STORES : r < 65 ? Room.LOUNGE : Room.OPEN;
                return r < 12 ? Room.STORES : r < 24 ? Room.SHAFT : Room.OPEN;
            }
            case LEVEL_3 -> {
                if (isExit(cx, cz)) return Room.EXIT;
                return r < 12 ? Room.GENERATORS : r < 23 ? Room.BOILERS : r < 35 ? Room.ASSEMBLY : r < 39 ? Room.SANCTUM
                        : r < 46 ? Room.CAGE : r < 58 ? Room.TRANSFORMERS : r < 68 ? Room.CONTROL : Room.OPEN;
            }
            case LEVEL_4 -> {
                if (isOutpost(cx, cz)) return Room.OUTPOST;
                if (isAbyss(cx, cz)) return Room.ABYSS;
                if (isNearAbyss(cx, cz)) return Room.GALLERY;
                if (isExit(cx, cz)) return Room.EXIT;
                if (maze.room(cx, cz) == Level0Layout.Room.HALL) return Room.HALL;
                if (isWell(cx, cz)) return Room.WELL;
                // Departments: neighbouring rooms tend to have the same purpose.
                int district = percent(cx >> 1, cz >> 1, 2), pick = r < 60 ? district : percent(cx, cz, 30);
                return pick < 26 ? Room.CUBICLES : pick < 35 ? Room.CONFERENCE : pick < 43 ? Room.BREAK_ROOM : pick < 51 ? Room.SERVERS
                        : pick < 60 ? Room.RECORDS : pick < 66 ? Room.COPY_ROOM : Room.OPEN;
            }
            case ELECTROPOLIS -> {
                return r < 15 ? Room.EXIT : Room.OPEN;
            }
            default -> {
                return Room.OPEN;
            }
        }
    }

    public static List<@Nullable Sublevel> allExits(Sublevel level) {
        return switch (level) {
            // Null is Level 0.
            case LEVEL_1 -> Arrays.asList(null, Sublevel.LEVEL_2, Sublevel.CORRIDOR, Sublevel.MALIGNANCE, Sublevel.INVERTED);
            case LEVEL_2 -> List.of(Sublevel.LEVEL_1, Sublevel.LEVEL_3, Sublevel.LEVEL_4);
            case LEVEL_3 -> List.of(Sublevel.LEVEL_2, Sublevel.LEVEL_4, Sublevel.ELECTROPOLIS);
            case LEVEL_4 -> List.of(Sublevel.LEVEL_2, Sublevel.LEVEL_3, Sublevel.LEVEL_5);
            case ELECTROPOLIS -> List.of(Sublevel.LEVEL_3);
            default -> List.of(Sublevel.LEVEL_1);
        };
    }

    /** Where the doorway in this cell leads: null for Level 0. Skips every level that is switched off. */
    public @Nullable Sublevel exit(int cx, int cz) {
        if (sites != null) {
            Sites.Exit exit = sites.at(cx, cz);
            return exit == null ? null : exit.target();
        }
        List<@Nullable Sublevel> open = new ArrayList<>(allExits(level));
        open.removeIf(target -> target != null && !features.contains(target.feature));
        if (open.isEmpty()) open = Collections.singletonList(null);
        return open.get(hash(cx, cz, 3) % open.size());
    }

    /** Where someone who enters near (x, z) arrives: always in front of a doorway out. */
    public int[] arrival(int x, int z) {
        return switch (level) {
            case CORRIDOR, MALIGNANCE -> new int[] {2, 0};
            case INVERTED -> new int[] {Math.floorDiv(x + INVERTED_PERIOD / 2, INVERTED_PERIOD) * INVERTED_PERIOD, 0};
            case ELECTROPOLIS -> {
                int[] cell = Level0Layout.nearestCell(cell(x), cell(z), (cx, cz) -> room(cx, cz) == Room.EXIT);
                yield new int[] {cell[0] * size + size - 5, cell[1] * size + size - 5};
            }
            default -> {
                int[] cell = sites.nearestReturn(cell(x), cell(z));
                int dx = garage != null ? GarageLayout.CORE_X - 2 : size / 2, dz = garage != null ? GarageLayout.CORE_Z : size / 2;
                yield new int[] {cell[0] * size + dx, cell[1] * size + dz};
            }
        };
    }

    // ------------------------------------------------------------------ columns

    public Spot spot(int x, int z) {
        return switch (level) {
            // Only the main floor, and only what matters for walking around on it.
            case LEVEL_1 -> switch (garage.spot(x, 0, z)) {
                case THRESHOLD -> Spot.THRESHOLD;
                case PILLAR -> Spot.PILLAR;
                case RAMP -> Spot.FLOOR;
                default -> garage.spot(x, 0, z).walkable ? Spot.FLOOR : Spot.WALL;
            };
            case LEVEL_2, LEVEL_3 -> tunnels(x, z);
            case LEVEL_4 -> office(x, z);
            case CORRIDOR -> corridor(x, z);
            case MALIGNANCE -> malignance(x, z);
            case INVERTED -> inverted(x, z);
            case ELECTROPOLIS -> city(x, z);
            default -> throw new IllegalStateException(level + " is laid out elsewhere");
        };
    }

    private static boolean isSolid(Spot spot) {
        return switch (spot) {
            case WALL, PILLAR, FRAME, MACHINE, LOCKED_DOOR -> true;
            default -> false;
        };
    }

    /**
     * Which way something in this column faces, as an index into {@link #SIDES}: away from the wall
     * behind it if there is one, otherwise towards open floor.
     */
    public int front(int x, int z) {
        int open = -1;
        for (int i = 0; i < 4; i++) {
            int side = (i + hash(x, z, 4)) % 4;
            if (!spot(x + SIDES[side][0], z + SIDES[side][1]).walkable) continue;
            if (isSolid(spot(x - SIDES[side][0], z - SIDES[side][1]))) return side;
            open = side;
        }
        return open < 0 ? 0 : open;
    }

    /** The side of a wall that touches this column, or -1. */
    public int wallSide(int x, int z) {
        for (int i = 0; i < 4; i++) {
            int side = (i + hash(x, z, 4)) % 4;
            if (spot(x + SIDES[side][0], z + SIDES[side][1]) == Spot.WALL) return side;
        }
        return -1;
    }

    /** The one-wide doorway in a cell's south-east corner, closed on three sides. Null elsewhere. */
    private @Nullable Spot doorway(int lx, int lz) {
        int spot = size - 2;
        if (lx == spot && lz == spot) return Spot.THRESHOLD;
        return Math.abs(lx - spot) <= 1 && (lz == spot || lz == spot + 1) ? Spot.FRAME : null;
    }

    private boolean onCross(int lx, int lz) {
        return lx >= from && lx <= to || lz >= from && lz <= to;
    }

    /** A wall between two cells. Open ones have a three to five wide gap, or are missing altogether. */
    private Spot edge(int cx, int cz, boolean west, int offset, int gone, int half) {
        boolean open = west ? maze.westOpen(cx, cz) : maze.northOpen(cx, cz);
        if (!open) return Spot.WALL;
        boolean missing = percent(cx * 2 + (west ? 1 : 0), cz, 5) < gone;
        return missing || Math.abs(offset - size / 2) <= half ? Spot.FLOOR : Spot.WALL;
    }

    // ------------------------------------------------------------------ Levels 2 and 3: carved out of solid rock

    /** How far a cell's own open space stays away from the cell's edge. */
    private int margin(int cx, int cz) {
        Room room = room(cx, cz);
        if (room == Room.OUTPOST) return 0;
        if (level == Sublevel.LEVEL_2) return room == Room.OPEN ? from : 1;
        if (room == Room.EXIT || room == Room.SANCTUM || room == Room.ASSEMBLY || room == Room.TRANSFORMERS) return 1;
        return room == Room.OPEN ? 1 + hash(cx, cz, 11) % 6 : 1 + hash(cx, cz, 11) % 3;
    }

    private boolean inBox(int cx, int cz, int lx, int lz) {
        int margin = margin(cx, cz);
        return lx >= margin && lx <= size - margin && lz >= margin && lz <= size - margin && lx != 0 && lz != 0;
    }

    private boolean isCarved(int x, int z) {
        int cx = cell(x), cz = cell(z), lx = Math.floorMod(x, size), lz = Math.floorMod(z, size);
        if (inBox(cx, cz, lx, lz) || isAlcove(cx, cz, lx, lz)) return true;
        boolean alongX = lz >= from && lz <= to, alongZ = lx >= from && lx <= to;
        if (alongX && alongZ) return true;
        if (alongX) return lx < from ? maze.westOpen(cx, cz) : maze.westOpen(cx + 1, cz);
        if (alongZ) return lz < from ? maze.northOpen(cx, cz) : maze.northOpen(cx, cz + 1);
        return false;
    }

    /** Level 2: a niche, one block wide and three deep, where the tunnel does not continue north. */
    private boolean isAlcove(int cx, int cz, int lx, int lz) {
        return level == Sublevel.LEVEL_2 && lx == size / 2 && lz < from && lz >= from - 3 && room(cx, cz) == Room.OPEN
                && !maze.northOpen(cx, cz) && percent(cx, cz, 31) < 45;
    }

    private Spot tunnels(int x, int z) {
        int cx = cell(x), cz = cell(z), lx = Math.floorMod(x, size), lz = Math.floorMod(z, size);
        if (isOutpost(cx, cz)) return outpostSpot(x, z);
        int roll = percent(x, z, 9);
        if (!isCarved(x, z)) {
            if (roll >= (level == Sublevel.LEVEL_2 ? 22 : 16)) return Spot.WALL;
            // Set into the wall, so these never narrow a tunnel.
            boolean exposed = false;
            for (int[] side : SIDES) exposed |= isCarved(x + side[0], z + side[1]);
            return !exposed ? Spot.WALL : roll < 7 ? Spot.LOCKED_DOOR : Spot.MACHINE;
        }
        Room room = room(cx, cz);
        boolean box = inBox(cx, cz, lx, lz);
        if (room == Room.SHAFT && box) return shaft(lx, lz);
        if (isAlcove(cx, cz, lx, lz)) {
            int kind = percent(cx, cz, 32);
            return lz > from - 3 ? Spot.FLOOR : kind < 35 ? Spot.CRATE : kind < 60 ? Spot.TOOLBOX : kind < 80 ? Spot.LOCKER : Spot.FALLEN_CHAIR;
        }
        if (box && room == Room.EXIT) {
            Spot doorway = doorway(lx, lz);
            if (doorway != null) return doorway;
        }
        if (box && !onCross(lx, lz)) {
            Spot prop = machineRoom(room, cx, cz, lx, lz, roll);
            if (prop != Spot.FLOOR) return prop;
        }
        // Clutter keeps to the sides of a tunnel, which leaves two lanes free.
        boolean side = lz == from || lz == to || lx == from || lx == to;
        boolean junction = lx >= from && lx <= to && lz >= from && lz <= to;
        if (!box && !junction && side && (x + z) % 3 == 0) {
            int clutter = hash(x, z, 12) % 300;
            if (clutter < 3) return Spot.TOOLBOX;
            if (clutter < 7) return Spot.DRUM;
            if (clutter < 9) return Spot.FALLEN_CHAIR;
            if (clutter < (isLocked(cx, cz) ? 26 : 12)) return Spot.LOCKER;
        }
        if (percent(x >> 1, z >> 1, 13) < 3) return level == Sublevel.LEVEL_3 && side ? Spot.SLUDGE : Spot.PUDDLE;
        return Spot.FLOOR;
    }

    private Spot machineRoom(Room room, int cx, int cz, int lx, int lz, int roll) {
        int margin = margin(cx, cz), low = margin, high = size - margin;
        boolean rim = lx == low || lx == high || lz == low || lz == high;
        return switch (room) {
            case STORES -> !rim ? Spot.FLOOR : roll < 12 ? Spot.CRATE : roll < 26 ? Spot.LOCKER : roll < 36 ? Spot.DRUM : Spot.FLOOR;
            case LOUNGE -> rim && roll < 10 ? Spot.WATER_COOLER : rim && roll < 22 ? Spot.DESK
                    : roll < 30 ? Spot.FALLEN_CHAIR : roll < 40 ? Spot.CHAIR : Spot.FLOOR;
            case GENERATORS -> lx % 3 == 1 && lz % 4 == 2 && roll < 75 ? Spot.GENERATOR : rim && roll < 6 ? Spot.CRATE : Spot.FLOOR;
            case BOILERS -> rim && roll < 34 ? Spot.DRUM : roll < 42 ? Spot.SLUDGE : Spot.FLOOR;
            case ASSEMBLY -> (lz == 4 || lz == 12) && lx >= 2 && lx <= 14 ? roll < 86 ? Spot.MACHINE : Spot.TROLLEY
                    : rim && roll < 5 ? Spot.TOOLBOX : Spot.FLOOR;
            case SANCTUM -> (lx == 3 || lx == 13) && (lz == 3 || lz == 13) ? Spot.PILLAR
                    : (lx == 5 || lx == 11) && lz == 3 ? Spot.STATUE : Spot.FLOOR;
            case CAGE -> lx == from - 1 || lx == to + 1 || lz == from - 1 || lz == to + 1 ? Spot.BARS
                    : roll < 6 ? Spot.FALLEN_CHAIR : Spot.FLOOR;
            // Four bays, each fenced off on the sides that face the walkway.
            case TRANSFORMERS -> lx == from - 1 || lx == to + 1 || lz == from - 1 || lz == to + 1 ? Spot.BARS
                    : (lx == 3 || lx == 13) && (lz == 2 || lz == 4 || lz == 12 || lz == 14) ? Spot.TRANSFORMER : Spot.FLOOR;
            // A row of desks facing the wall, with somebody's chair still in front of them.
            case CONTROL -> lz == low ? roll < 84 ? Spot.CONTROL_DESK : Spot.FLOOR : lz == low + 1 && roll < 26 ? Spot.CHAIR
                    : lz == high && roll < 40 ? Spot.LOCKER : Spot.FLOOR;
            default -> rim && roll < 3 ? Spot.CRATE : Spot.FLOOR;
        };
    }

    /** Level 2: catwalks cross over a drainage pit. A ladder in the corner leads back up. */
    private Spot shaft(int lx, int lz) {
        if (onCross(lx, lz)) return Spot.CATWALK;
        if (lx == 1 || lz == 1 || lx == size - 1 || lz == size - 1) return Spot.FLOOR;
        if (lx == 2 && lz == 2) return Spot.PIT_LADDER;
        return lx == size - 2 && lz == size - 2 || lx == size - 2 && lz == 2 ? Spot.SHAFT_PIPE : Spot.PIT;
    }

    private static boolean isPit(Spot spot) {
        return spot == Spot.PIT || spot == Spot.CATWALK || spot == Spot.PIT_LADDER || spot == Spot.SHAFT_PIPE;
    }

    /** Level 2: whether this column holds back the earth around a drainage pit. Never leaves a gap, whichever cell it is in. */
    boolean isPitWall(int x, int z) {
        if (level != Sublevel.LEVEL_2 || isPit(spot(x, z))) return false;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (isPit(spot(x + dx, z + dz))) return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------ outposts of Levels 2 and 4

    /** The blocks an outpost of this level covers: from (0, 1) up to but not including (2, 3). */
    public int[] outpostArea(Outpost outpost) {
        int[] cell = garage != null ? garage.outpostModule(outpost) : outpostCell;
        int width = outpost.cells * size;
        return new int[] {cell[0] * size, cell[1] * size, cell[0] * size + width, cell[1] * size + width};
    }

    /** Fresh blue arrows lead to the outpost: people want to be found. An index into {@link #SIDES}, or -1. */
    public int outpostTrail(int x, int z) {
        if (outpost == null || Math.floorMod(x, size) != size / 2 || Math.floorMod(z, size) != size / 2 - 1) return -1;
        if ((cell(x) + cell(z) & 1) == 0) return -1;
        int[] area = outpostArea(outpost);
        int dx = (area[0] + area[2]) / 2 - x, dz = (area[1] + area[3]) / 2 - z;
        return Math.hypot(dx, dz) <= Placement.OUTPOST_ARROWS ? side(dx, dz) : -1;
    }

    /** The side that roughly faces (dx, dz). */
    static int side(int dx, int dz) {
        return Math.abs(dx) > Math.abs(dz) ? dx > 0 ? 1 : 3 : dz > 0 ? 2 : 0;
    }

    public boolean hasOutpost(Outpost outpost) {
        return garage != null ? garage.hasOutpost(outpost) : this.outpost == outpost;
    }

    /** Who lives in this column, see {@link OutpostPlan#resident}. */
    public int resident(int x, int z) {
        Outpost here = outpostAt(x, z);
        if (here == null) return 0;
        int[] area = outpostArea(here);
        return OutpostPlan.resident(here, x - area[0], z - area[1]);
    }

    /** One big hall with a door wherever the maze has one. Everything in it keeps clear of the lines between the doors. */
    private Spot outpostSpot(int x, int z) {
        int cx = cell(x), cz = cell(z), lx = Math.floorMod(x, size), lz = Math.floorMod(z, size);
        int ax = x - outpostCell[0] * size, az = z - outpostCell[1] * size, width = outpost.cells * size;
        boolean edgeX = ax == 0 || ax == width - 1, edgeZ = az == 0 || az == width - 1;
        if (edgeX || edgeZ) {
            if (edgeX && edgeZ) return Spot.WALL;
            boolean door = edgeX ? lz >= from && lz <= to && maze.westOpen(ax == 0 ? cx : cx + 1, cz)
                    : lx >= from && lx <= to && maze.northOpen(cx, az == 0 ? cz : cz + 1);
            return door ? Spot.FLOOR : Spot.WALL;
        }
        return OutpostPlan.isWalkable(outpost, ax, az) ? Spot.FLOOR : Spot.SHELF;
    }

    /** Level 4: dead space between the rooms, open to a sky that is nothing but fog. Only ever replaces a dead end. */
    private boolean isWell(int cx, int cz) {
        if (percent(cx, cz, 35) >= 75 || maze.room(cx, cz) == Level0Layout.Room.HALL || isOutpost(cx, cz) || isExit(cx, cz)) return false;
        return ways(cx, cz) == 1 && !isNearAbyss(cx, cz);
    }

    private int ways(int cx, int cz) {
        return (maze.westOpen(cx, cz) ? 1 : 0) + (maze.westOpen(cx + 1, cz) ? 1 : 0)
                + (maze.northOpen(cx, cz) ? 1 : 0) + (maze.northOpen(cx, cz + 1) ? 1 : 0);
    }

    /**
     * Level 4: how deep a point is inside one of the vast open spaces, in blocks from its edge. Zero or less is
     * outside. They are about ten chunks across, and never round. Measured at whole cells, so that walls line up.
     */
    private double abyss(int cx, int cz) {
        if (level != Sublevel.LEVEL_4) return -1;
        int tx = Math.floorDiv(cx, ABYSS_TILE), tz = Math.floorDiv(cz, ABYSS_TILE);
        if (percent(tx, tz, 60) >= 62) return -1;
        int[] centre = abyssCentre(tx, tz);
        if (outpost != null) {
            int ox = outpostCell[0] + 2 - centre[0], oz = outpostCell[1] + 2 - centre[1];
            if (ox * ox + oz * oz < 14 * 14) return -1;
        }
        double dx = cx - centre[0], dz = cz - centre[1], angle = Math.atan2(dz, dx), turn = hash(tx, tz, 63) % 628 / 100.0;
        double radius = 6.6 + 1.1 * Math.sin(angle * 2.0 + turn) + 0.7 * Math.sin(angle * 3.0 - turn * 2.0);
        return radius - Math.hypot(dx, dz);
    }

    private int[] abyssCentre(int tx, int tz) {
        int room = ABYSS_TILE - 20;
        return new int[] {tx * ABYSS_TILE + 10 + hash(tx, tz, 61) % room, tz * ABYSS_TILE + 10 + hash(tx, tz, 62) % room};
    }

    public boolean isAbyss(int cx, int cz) {
        return abyss(cx, cz) > 0.0;
    }

    /** The cells around an open space are one continuous gallery, so that the maze stays connected around it. */
    public boolean isNearAbyss(int cx, int cz) {
        if (level != Sublevel.LEVEL_4) return false;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (isAbyss(cx + dx, cz + dz)) return true;
            }
        }
        return false;
    }

    /** One narrow bridge crosses each open space, from wall to wall. */
    private @Nullable Spot inAbyss(int x, int z, int cx, int cz) {
        int[] centre = abyssCentre(Math.floorDiv(cx, ABYSS_TILE), Math.floorDiv(cz, ABYSS_TILE));
        boolean turned = percent(centre[0], centre[1], 64) < 50;
        int across = (turned ? x - centre[0] * size : z - centre[1] * size) - size / 2;
        if (Math.abs(across) <= 1) return Spot.BRIDGE;
        if (Math.abs(across) == 2) return Spot.BRIDGE_RAIL;
        if (percent(cx, cz, 65) < 9 && abyss(cx, cz) > 1.5 && Math.abs(across) > 8) {
            // Somebody's desk is still out there.
            int lx = Math.floorMod(x, size), lz = Math.floorMod(z, size);
            if (lx >= 3 && lx <= 8 && lz >= 2 && lz <= 7 && percent(x, z, 66) < 88) return Spot.FRAGMENT;
        }
        return null;
    }

    /** How thick the fog is in the middle of an open space: 0 is clear, 1 is solid cloud. */
    double cloud(int x, int z) {
        double depth = Noise.lerp(Math.floorMod(x, size) / (double) size, abyss(cell(x), cell(z)), abyss(cell(x) + 1, cell(z)));
        return Math.clamp((depth - 2.2) / 2.5, 0.0, 1.0) * (0.45 + Noise.rough((a, b, salt) -> hash(a, b, salt), x, z, 17, 67));
    }

    /** Level 4: what is in a wall between an office and a well. The same along the whole wall. */
    private Spot windowWall(int cx, int cz, boolean west, int offset) {
        boolean great = isNearAbyss(cx, cz);
        if (great ? offset % 6 == 0 : offset < 2 || offset > size - 2 || offset == size / 2 - 2 || offset == size / 2 + 2) return Spot.WALL;
        int kind = percent(cx * 2 + (west ? 1 : 0), cz, 36);
        // Along the great galleries a few more of them are occupied.
        return kind < (isNearAbyss(cx, cz) ? 36 : 32) ? Spot.HAUNTED_WINDOW : kind < 50 ? Spot.OPEN_WINDOW : Spot.SAFE_WINDOW;
    }

    private Spot office(int x, int z) {
        int cx = cell(x), cz = cell(z), lx = Math.floorMod(x, size), lz = Math.floorMod(z, size);
        if (isOutpost(cx, cz)) return outpostSpot(x, z);
        if (lx == 0 && lz == 0) {
            boolean open = room(cx, cz) == Room.ABYSS && room(cx - 1, cz) == Room.ABYSS && room(cx, cz - 1) == Room.ABYSS && room(cx - 1, cz - 1) == Room.ABYSS;
            return open ? cloud(x, z) > 0.5 ? Spot.FOG : Spot.VOID : Spot.WALL;
        }
        if (lx == 0 || lz == 0) {
            boolean west = lx == 0;
            int offset = west ? lz : lx;
            Room here = room(cx, cz), beyond = room(west ? cx - 1 : cx, west ? cz : cz - 1);
            if (here == Room.ABYSS || beyond == Room.ABYSS) {
                Spot bridge = inAbyss(x, z, here == Room.ABYSS ? cx : west ? cx - 1 : cx, here == Room.ABYSS ? cz : west ? cz : cz - 1);
                if (here == beyond) return bridge == null ? cloud(x, z) > 0.5 ? Spot.FOG : Spot.VOID : bridge;
                return bridge == Spot.BRIDGE ? Spot.FLOOR : windowWall(cx, cz, west, offset);
            }
            if (here == Room.GALLERY && beyond == Room.GALLERY) return offset == 1 || offset == size - 1 ? Spot.WALL : Spot.FLOOR;
            if (here == Room.WELL || beyond == Room.WELL) return here == beyond || beyond == Room.OUTPOST ? Spot.WALL : windowWall(cx, cz, west, offset);
            // An outpost has walls of its own, one block further in.
            if (beyond == Room.OUTPOST) return (west ? maze.westOpen(cx, cz) : maze.northOpen(cx, cz)) && offset >= from && offset <= to ? Spot.FLOOR : Spot.WALL;
            boolean hall = room(cx, cz) == Room.HALL && room(west ? cx - 1 : cx, west ? cz : cz - 1) == Room.HALL;
            Spot edge = edge(cx, cz, west, offset, hall ? 100 : 12, 1);
            boolean window = percent(cx * 2 + (west ? 1 : 0), cz, 14) < 30 && (offset >= 2 && offset <= 3 || offset >= 9 && offset <= 10);
            return edge == Spot.WALL && window ? Spot.WINDOW : edge;
        }
        Room room = room(cx, cz);
        if (room == Room.EXIT) {
            Spot doorway = doorway(lx, lz);
            if (doorway != null) return doorway;
        }
        if (room == Room.ABYSS) {
            Spot thing = inAbyss(x, z, cx, cz);
            return thing != null ? thing : cloud(x, z) > 0.5 ? Spot.FOG : Spot.VOID;
        }
        if (room == Room.WELL) return lx >= 2 && lx <= size - 2 && lz >= 2 && lz <= size - 2 ? Spot.FOG : Spot.VOID;
        int roll = percent(x, z, 9);
        if (room == Room.CONFERENCE) {
            // One long table. People walk around it.
            boolean turned = percent(cx, cz, 37) < 50;
            int along = turned ? lz : lx, across = turned ? lx : lz;
            if (along < 3 || along > 9 || across < 4 || across > 8) return Spot.FLOOR;
            if (across == 4 || across == 8) return along % 2 == 0 && roll < 80 ? roll < 12 ? Spot.FALLEN_CHAIR : Spot.CHAIR : Spot.FLOOR;
            return Spot.TABLE;
        }
        if (onCross(lx, lz)) return Spot.FLOOR;
        int side = lx > to ? size - lx : lx, deep = lz > to ? size - lz : lz;
        switch (room) {
            case SERVERS -> {
                return (side == 2 || side == 4) && deep >= 2 && roll < 92 ? Spot.RACK : Spot.FLOOR;
            }
            case COPY_ROOM -> {
                return lz == 1 && lx % 3 == 2 ? Spot.COPIER : lz == size - 1 && roll < 50 ? Spot.CABINET : Spot.FLOOR;
            }
            case CUBICLES -> {
                int quarter = percent(cx * 2 + (lx > to ? 1 : 0), cz * 2 + (lz > to ? 1 : 0), 15);
                if (quarter >= 80) return Spot.FLOOR;
                int px = lx > to ? size - lx : lx, pz = lz > to ? size - lz : lz;
                if (px == 4) return Spot.PARTITION_Z;
                if (pz == 1) return px == 2 ? quarter < 50 ? Spot.COMPUTER : Spot.DESK : px == 1 && quarter < 25 ? Spot.CABINET : Spot.FLOOR;
                if (pz == 4 && px <= 3) return quarter < 60 ? Spot.PARTITION_X : Spot.FLOOR;
                return pz == 2 && px == 2 ? quarter % 3 == 0 ? Spot.FALLEN_CHAIR : Spot.CHAIR : Spot.FLOOR;
            }
            // Nobody works here. People come to look.
            case GALLERY -> {
                return roll == 0 ? Spot.CHAIR : roll == 1 && side == 1 ? Spot.WATER_COOLER : roll == 2 ? Spot.FALLEN_CHAIR : Spot.FLOOR;
            }
            case BREAK_ROOM -> {
                if (lz == 1) return lx == 2 || lx == 3 && percent(cx, cz, 16) < 40 ? Spot.VENDING_MACHINE : lx == 9 ? Spot.WATER_COOLER : Spot.FLOOR;
                return roll < 8 ? Spot.CHAIR : Spot.FLOOR;
            }
            case RECORDS -> {
                return side == 1 && roll < 55 ? Spot.CABINET : side == 3 && deep >= 1 && deep <= 4 ? Spot.SHELF : Spot.FLOOR;
            }
            default -> {
                return room != Room.EXIT && roll == 0 && hash(x, z, 17) % 2 == 0 ? Spot.FALLEN_CHAIR : Spot.FLOOR;
            }
        }
    }

    // ------------------------------------------------------------------ sub-levels

    /** Level 1.1's sector, 1 to 4. */
    public static int sector(int x) {
        int sector = 1;
        for (int end : SECTORS) {
            if (x >= end) sector++;
        }
        return sector;
    }

    private static int half(int x) {
        return SECTOR_HALF[sector(x) - 1];
    }

    /** Level 1.1: how far reality has come apart, from 0 to 100. */
    public static int corruption(int x) {
        return Math.clamp((x - 100) / 11, 0, 100);
    }

    /** Level 1.1: the strip of floor that always holds. It wanders from side to side, and is three blocks wide. */
    static boolean isLifeline(int x, int z) {
        if (x < HOLES_FROM) return true;
        int reach = half(x) - 2;
        double at = Math.sin(x / 19.0) * 0.7 + Math.sin(x / 7.3) * 0.3;
        return Math.abs(z - Math.round(at * reach)) <= 1;
    }

    /** Level 1.1: whether this patch of something is missing. Patches are a few blocks across. */
    public boolean isMissing(int x, int z, int what) {
        int start = what == 0 ? HOLES_FROM : SECTORS[0];
        return x > start + 8 && percent(x >> 2, z + 64 >> 1, 38 + what) < corruption(x) * 2 / 3;
    }

    private Spot corridor(int x, int z) {
        int side = Math.abs(z), half = half(x);
        if (x < -4 || side > half + 1) return Spot.VOID;
        // Where a wider sector begins, its end wall fills the difference.
        boolean shoulder = x > 0 && (side > half(x - 1) || side > half(x + 1)) && side <= half;
        if (x == -4 || side == half + 1 || shoulder) {
            boolean gap = !shoulder && x > GAPS_FROM && percent(x >> 2, Integer.signum(z), 42) < corruption(x) / 2;
            return gap ? Spot.VOID : Spot.WALL;
        }
        if (x == -3) return z == 0 ? Spot.THRESHOLD : Spot.FRAME;
        if (!isLifeline(x, z) && isMissing(x, z, 0)) return Spot.VOID;
        // Supplies get rarer the deeper you go.
        int chance = switch (sector(x)) {
            case 1 -> 50;
            case 2 -> 30;
            case 3 -> 15;
            default -> 8;
        };
        boolean free = x < HOLES_FROM || !isLifeline(x, z);
        return free && side == half && x > 4 && x % 3 == 0 && hash(x, z, 9) % 1000 < chance ? Spot.CRATE : Spot.FLOOR;
    }

    private Spot malignance(int x, int z) {
        int length = WARD * WARDS, side = Math.abs(z);
        if (x < -3 || x > length + 3 || side > 5 + WARD_DEPTH) return Spot.VOID;
        if (side <= 3) {
            if (x == -3 || x == length + 3) return Spot.WALL;
            if (x == -2 || x == length + 2) return z == 0 ? Spot.THRESHOLD : Spot.FRAME;
            return Spot.FLOOR;
        }
        if (x < 0 || x > length) return side == 4 ? Spot.WALL : Spot.VOID;
        int lx = x % WARD;
        if (side == 4) return lx >= 5 && lx <= 7 ? Spot.FLOOR : Spot.WALL;
        if (lx == 0 || side == 5 + WARD_DEPTH) return Spot.WALL;
        int roll = percent(x, z, 9);
        if (lx == 1 || lx == WARD - 1) return roll < 10 ? Spot.CRATE : roll < 24 ? Spot.LOCKER : roll < 28 ? Spot.DESK : Spot.FLOOR;
        return side == 4 + WARD_DEPTH && roll < 12 ? Spot.WATER_COOLER : Spot.FLOOR;
    }

    /** Level 1.3: the floor markings of a Detox Zone, in the middle of some rooms. */
    public boolean isDetoxLine(int x, int z) {
        int side = Math.abs(z), lx = Math.floorMod(x, WARD);
        if (level != Sublevel.MALIGNANCE || side < 8 || side > 13 || lx < 3 || lx > 9) return false;
        return percent(Math.floorDiv(x, WARD), Integer.signum(z), 18) < 45 && (side == 8 || side == 13 || lx == 3 || lx == 9);
    }

    /** Level 1.3: whether the Decay has reached this column. Here, being healed hurts. */
    public boolean isDecayed(int x, int z) {
        if (level != Sublevel.MALIGNANCE) return false;
        int wing = Math.abs(z) <= 4 ? 0 : Integer.signum(z);
        int spread = percent(Math.floorDiv(x, WARD), wing, 19);
        return spread < 55 && percent(x >> 1, z >> 1, 20) < 75 && x > 8;
    }

    /** Level 1.5: the part where the hallway opens into a large, dark space. */
    public static boolean isDark(int x) {
        int mx = Math.floorMod(x, INVERTED_PERIOD);
        return mx >= DARK_FROM && mx <= DARK_TO;
    }

    private Spot inverted(int x, int z) {
        int mx = Math.floorMod(x, INVERTED_PERIOD), side = Math.abs(z);
        boolean end = mx == DARK_FROM || mx == DARK_TO;
        if (isDark(x) && !(end && side > 2)) {
            if (side > DARK_HALF + 1) return Spot.VOID;
            if (side == DARK_HALF + 1) return Spot.WALL;
            return mx % 9 == 0 && side % 6 == 5 ? Spot.PILLAR : Spot.FLOOR;
        }
        if (end) return side <= DARK_HALF + 1 ? Spot.WALL : Spot.VOID;
        if (mx == 0 && z == 3) return Spot.THRESHOLD;
        if (side <= 2) return Spot.FLOOR;
        if (mx == 0 && z == 4) return Spot.WALL;
        if (side > 3) return Spot.VOID;
        return mx % 16 == 7 || mx % 16 == 8 ? Spot.WINDOW : Spot.WALL;
    }

    /** Level 3.5: how many storeys the building in this block has. */
    public int storeys(int cx, int cz) {
        return 2 + hash(cx, cz, 21) % 11;
    }

    public boolean isStreet(int x, int z) {
        return Math.floorMod(x, BLOCK) < STREET || Math.floorMod(z, BLOCK) < STREET;
    }

    private Spot city(int x, int z) {
        int lx = Math.floorMod(x, BLOCK), lz = Math.floorMod(z, BLOCK);
        if (isStreet(x, z)) return lx == STREET - 1 && lz == STREET - 1 ? Spot.PYLON : Spot.FLOOR;
        int last = BLOCK - 1;
        if (lz == STREET && (lx == 20 || lx == 21)) return Spot.FLOOR;
        if (lx == STREET || lz == STREET || lx == last || lz == last) return Spot.WALL;
        if (room(cell(x), cell(z)) == Room.EXIT) {
            // One block further in than usual, because the outer wall belongs to the building.
            Spot doorway = doorway(lx + 1, lz + 1);
            if (doorway != null) return doorway;
        }
        if (lx == STREET + 1 && lz == 20) return Spot.LADDER;
        if ((lx == 15 || lx == 26) && (lz == 15 || lz == 26)) return Spot.PILLAR;
        int roll = hash(x, z, 9) % 1000;
        boolean rim = lx == STREET + 1 || lx == last - 1 || lz == last - 1;
        return rim && roll < 12 ? Spot.CRATE : rim && roll < 26 ? Spot.FALLEN_CHAIR : Spot.FLOOR;
    }

    // ------------------------------------------------------------------ ceilings, lights and lines

    /** How many blocks above the floor the ceiling is. Meaningless outdoors in Level 3.5. */
    public int ceiling(int x, int z) {
        int cx = cell(x), cz = cell(z);
        return switch (level) {
            case LEVEL_1 -> GarageLayout.STOREY;
            case LEVEL_2 -> room(cx, cz) == Room.OUTPOST ? 10 : room(cx, cz) == Room.SHAFT && inBox(cx, cz, Math.floorMod(x, size), Math.floorMod(z, size)) ? 11 : 4;
            case LEVEL_3 -> inBox(cx, cz, Math.floorMod(x, size), Math.floorMod(z, size))
                    ? room(cx, cz) == Room.SANCTUM ? 9 : 4 + hash(cx, cz, 22) % 5 : isCrawlspace(x, z) ? 3 : 4;
            case CORRIDOR -> SECTOR_HEIGHT[sector(x) - 1];
            case LEVEL_4 -> room(cx, cz) == Room.OUTPOST ? 6 : isNearAbyss(cx, cz) ? 7 : 5;
            case INVERTED -> isDark(x) ? 11 : 4;
            case ELECTROPOLIS -> 6;
            default -> 5;
        };
    }

    /** Level 3: some connections are only two blocks high. */
    private boolean isCrawlspace(int x, int z) {
        int lx = Math.floorMod(x, size), cx = cell(x), cz = cell(z);
        boolean alongX = lx < from || lx > to;
        if (alongX) return percent(lx < from ? cx : cx + 1, cz, 23) < 20;
        return percent(cx, Math.floorMod(z, size) < from ? cz : cz + 1, 24) < 20;
    }

    public boolean isLight(int x, int z) {
        int cx = cell(x), cz = cell(z), lx = Math.floorMod(x, size), lz = Math.floorMod(z, size), middle = size / 2;
        boolean centre = lx == middle && lz == middle, exit = room(cx, cz) == Room.EXIT;
        return switch (level) {
            case LEVEL_1 -> garage.isLight(x, 0, z);
            case LEVEL_2 -> centre && (exit || room(cx, cz) == Room.OUTPOST || room(cx, cz) == Room.SHAFT || percent(cx, cz, 25) < 55);
            case LEVEL_3 -> centre && (exit || percent(cx, cz, 25) < 38);
            case LEVEL_4 -> lz == middle && (lx == 3 || lx == 9) && room(cx, cz) != Room.WELL && room(cx, cz) != Room.ABYSS && (exit || room(cx, cz) == Room.GALLERY && lx == 3 || room(cx, cz) == Room.OUTPOST || percent(cx * 2 + lx / 5, cz, 25) < 70);
            case CORRIDOR -> z == 0 && x >= 0 && switch (sector(x)) {
                case 1 -> x % 6 == 2;
                case 2 -> x % 10 == 2;
                case 3 -> x % 30 == 2;
                case 4 -> x % 22 == 2;
                default -> x % 48 == 2;
            };
            case MALIGNANCE -> x >= 0 && x <= WARD * WARDS && x % 6 == 0 && (z == 0 || Math.abs(z) == 11 && x % WARD == 6);
            case INVERTED -> z == 0 && !isDark(x) && Math.floorMod(x, 8) == 4;
            case ELECTROPOLIS -> !isStreet(x, z) && lx == 20 && lz == 20 && percent(cx, cz, 25) < 60;
            default -> false;
        };
    }

    /** Levels 2 and 3: pipes follow one side of the tunnels and conduits the other, in unbroken lines. */
    public Line line(int x, int z) {
        boolean tunnels = level == Sublevel.LEVEL_2 || level == Sublevel.LEVEL_3;
        if (!tunnels || !isCarved(x, z) || ceiling(x, z) != 4 || isSolid(spot(x, z)) || spot(x, z) == Spot.THRESHOLD) return Line.NONE;
        int cx = cell(x), cz = cell(z), lx = Math.floorMod(x, size), lz = Math.floorMod(z, size);
        if (lz == from && percent(0, cz, 26) < 75 || lx == from && percent(cx, 0, 27) < 75) return Line.PIPE;
        if (lz == to && percent(1, cz, 26) < 60 || lx == to && percent(cx, 1, 27) < 60) return Line.CONDUIT;
        return Line.NONE;
    }
}
