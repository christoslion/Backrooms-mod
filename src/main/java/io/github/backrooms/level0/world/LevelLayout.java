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
 * Levels 1 to 4 are grids of cells whose connections come from a {@link Level0Layout} with another
 * seed, which guarantees that every cell can be reached. In return nothing solid may stand on a
 * cell's centre cross. Levels 1.1, 1.3, 1.5 and 3.5 are laid out by hand.
 */
public final class LevelLayout {
    public enum Room {
        OPEN, EXIT, HALL,
        STORES, LOUNGE,                                   // 2 and 2.1
        GENERATORS, BOILERS, ASSEMBLY, SANCTUM, CAGE,     // 3
        CUBICLES, BREAK_ROOM, RECORDS                     // 4
    }

    /** What a column contains between floor and ceiling. */
    public enum Spot {
        VOID(false), FLOOR(true), WALL(false), PILLAR(false), FRAME(false), THRESHOLD(true),
        LOCKED_DOOR(false), MACHINE(false), WINDOW(false), BARS(false), PYLON(false), LADDER(false),
        CRATE(false), TROLLEY(false), DRUM(false), TOOLBOX(false), LOCKER(false), REBAR(false),
        GENERATOR(false), STATUE(false), DESK(false), COMPUTER(false), CHAIR(false), FALLEN_CHAIR(false),
        CABINET(false), VENDING_MACHINE(false), WATER_COOLER(false), PARTITION_X(false), PARTITION_Z(false),
        PUDDLE(true), SLUDGE(true), PLANT(true), RUIN(false);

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
    static final int[] SECTORS = {160, 360, 600};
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

    public LevelLayout(Sublevel level, long seed, Set<Feature> features) {
        this.level = level;
        this.features = features;
        this.maze = Level0Layout.bare(seed ^ (0x6A09E667F3BCC909L * level.salt));
        this.size = switch (level) {
            case LEVEL_2 -> 10;
            case LEVEL_4 -> 12;
            case ELECTROPOLIS -> BLOCK;
            default -> 16;
        };
        this.from = size / 2 - 1;
        this.to = size / 2 + 1;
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
        return level == Sublevel.LEVEL_1 && features.contains(Feature.CONCRETE_GARDEN)
                && percent(Math.floorDiv(cx, 5), Math.floorDiv(cz, 5), 1) < 14;
    }

    /** Level 2.1 is a region of Level 2. Assumption: the wiki's single stairwell became its open edge. */
    public boolean isLocked(int cx, int cz) {
        return level == Sublevel.LEVEL_2 && features.contains(Feature.LOCKED)
                && percent(Math.floorDiv(cx, 8), Math.floorDiv(cz, 8), 1) < 18;
    }

    /** Which of the journal's places a column belongs to. */
    public Feature place(int x, int z) {
        return isGarden(cell(x), cell(z)) ? Feature.CONCRETE_GARDEN : isLocked(cell(x), cell(z)) ? Feature.LOCKED : level.feature;
    }

    public Room room(int cx, int cz) {
        int r = percent(cx, cz, 2);
        switch (level) {
            case LEVEL_1 -> {
                return r < 6 ? Room.EXIT : Room.OPEN;
            }
            case LEVEL_2 -> {
                if (r < 6) return Room.EXIT;
                if (isLocked(cx, cz)) return r < 35 ? Room.STORES : r < 65 ? Room.LOUNGE : Room.OPEN;
                return r < 18 ? Room.STORES : Room.OPEN;
            }
            case LEVEL_3 -> {
                return r < 6 ? Room.EXIT : r < 20 ? Room.GENERATORS : r < 32 ? Room.BOILERS : r < 46 ? Room.ASSEMBLY
                        : r < 50 ? Room.SANCTUM : r < 60 ? Room.CAGE : Room.OPEN;
            }
            case LEVEL_4 -> {
                if (r < 6) return Room.EXIT;
                if (maze.room(cx, cz) == Level0Layout.Room.HALL) return Room.HALL;
                return r < 22 ? Room.CUBICLES : r < 29 ? Room.BREAK_ROOM : r < 37 ? Room.RECORDS : Room.OPEN;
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
            case LEVEL_1 -> Arrays.asList(null, Sublevel.LEVEL_2, Sublevel.LEVEL_2, Sublevel.CORRIDOR, Sublevel.MALIGNANCE, Sublevel.INVERTED);
            case LEVEL_2 -> List.of(Sublevel.LEVEL_1, Sublevel.LEVEL_3, Sublevel.LEVEL_3, Sublevel.LEVEL_4);
            case LEVEL_3 -> List.of(Sublevel.LEVEL_2, Sublevel.LEVEL_4, Sublevel.LEVEL_4, Sublevel.ELECTROPOLIS);
            case LEVEL_4 -> List.of(Sublevel.LEVEL_2, Sublevel.LEVEL_3, Sublevel.HUB);
            case ELECTROPOLIS -> List.of(Sublevel.LEVEL_3);
            default -> List.of(Sublevel.LEVEL_1);
        };
    }

    /** Where the doorway in this cell leads: null for Level 0. Skips every level that is switched off. */
    public @Nullable Sublevel exit(int cx, int cz) {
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
            default -> {
                int[] cell = Level0Layout.nearestCell(cell(x), cell(z), (cx, cz) -> room(cx, cz) == Room.EXIT && !isGarden(cx, cz) && !isLocked(cx, cz));
                int offset = level == Sublevel.ELECTROPOLIS ? size - 5 : size / 2;
                yield new int[] {cell[0] * size + offset, cell[1] * size + offset};
            }
        };
    }

    // ------------------------------------------------------------------ columns

    public Spot spot(int x, int z) {
        return switch (level) {
            case LEVEL_1 -> warehouse(x, z);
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

    private boolean isWet(int x, int z) {
        return percent(x >> 2, z >> 2, 6) < 14 && percent(x, z, 7) < 70;
    }

    private Spot warehouse(int x, int z) {
        int cx = cell(x), cz = cell(z), lx = Math.floorMod(x, size), lz = Math.floorMod(z, size);
        boolean garden = isGarden(cx, cz);
        if (lx == 0 && lz == 0) return Spot.PILLAR;
        if (lx == 0 || lz == 0) {
            Spot edge = edge(cx, cz, lx == 0, lx == 0 ? lz : lx, 55, 2);
            // The garden's walls have been falling down for a long time.
            return edge == Spot.WALL && garden && hash(x, z, 8) % 3 == 0 ? Spot.RUIN : edge;
        }
        if (room(cx, cz) == Room.EXIT) {
            Spot doorway = doorway(lx, lz);
            if (doorway != null) return doorway;
        }
        if ((lx == 4 || lx == 12) && (lz == 4 || lz == 12)) return Spot.PILLAR;
        int roll = percent(x, z, 9);
        if (garden) return roll < 38 ? Spot.PLANT : roll < 40 && !onCross(lx, lz) && room(cx, cz) != Room.EXIT ? Spot.RUIN : Spot.FLOOR;
        if (!onCross(lx, lz)) {
            int props = percent(cx, cz, 10);
            if (props < 30 && lx <= 3 && lz <= 3 && roll < 34) return Spot.CRATE;
            if (props >= 30 && props < 36 && lx == 2 && lz == 13) return Spot.TROLLEY;
            if (props >= 36 && props < 50 && lx == 13 && lz == 4) return Spot.REBAR;
            if (props >= 50 && props < 56 && lx == 1 && lz <= 2) return Spot.DRUM;
        }
        return isWet(x, z) ? Spot.PUDDLE : Spot.FLOOR;
    }

    // ------------------------------------------------------------------ Levels 2 and 3: carved out of solid rock

    /** How far a cell's own open space stays away from the cell's edge. */
    private int margin(int cx, int cz) {
        Room room = room(cx, cz);
        if (level == Sublevel.LEVEL_2) return room == Room.OPEN ? from : 1;
        if (room == Room.EXIT || room == Room.SANCTUM || room == Room.ASSEMBLY) return 1;
        return room == Room.OPEN ? 1 + hash(cx, cz, 11) % 6 : 1 + hash(cx, cz, 11) % 3;
    }

    private boolean inBox(int cx, int cz, int lx, int lz) {
        int margin = margin(cx, cz);
        return lx >= margin && lx <= size - margin && lz >= margin && lz <= size - margin && lx != 0 && lz != 0;
    }

    private boolean isCarved(int x, int z) {
        int cx = cell(x), cz = cell(z), lx = Math.floorMod(x, size), lz = Math.floorMod(z, size);
        if (inBox(cx, cz, lx, lz)) return true;
        boolean alongX = lz >= from && lz <= to, alongZ = lx >= from && lx <= to;
        if (alongX && alongZ) return true;
        if (alongX) return lx < from ? maze.westOpen(cx, cz) : maze.westOpen(cx + 1, cz);
        if (alongZ) return lz < from ? maze.northOpen(cx, cz) : maze.northOpen(cx, cz + 1);
        return false;
    }

    private Spot tunnels(int x, int z) {
        int cx = cell(x), cz = cell(z), lx = Math.floorMod(x, size), lz = Math.floorMod(z, size);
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
            default -> rim && roll < 3 ? Spot.CRATE : Spot.FLOOR;
        };
    }

    private Spot office(int x, int z) {
        int cx = cell(x), cz = cell(z), lx = Math.floorMod(x, size), lz = Math.floorMod(z, size);
        if (lx == 0 && lz == 0) return Spot.WALL;
        if (lx == 0 || lz == 0) {
            boolean west = lx == 0;
            int offset = west ? lz : lx;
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
        if (onCross(lx, lz)) return Spot.FLOOR;
        int roll = percent(x, z, 9);
        switch (room) {
            case CUBICLES -> {
                int quarter = percent(cx * 2 + (lx > to ? 1 : 0), cz * 2 + (lz > to ? 1 : 0), 15);
                if (quarter >= 80) return Spot.FLOOR;
                int px = lx > to ? size - lx : lx, pz = lz > to ? size - lz : lz;
                if (px == 4) return Spot.PARTITION_Z;
                if (pz == 1) return px == 2 ? quarter < 50 ? Spot.COMPUTER : Spot.DESK : px == 1 && quarter < 25 ? Spot.CABINET : Spot.FLOOR;
                return pz == 2 && px == 2 ? quarter % 3 == 0 ? Spot.FALLEN_CHAIR : Spot.CHAIR : Spot.FLOOR;
            }
            case BREAK_ROOM -> {
                if (lz == 1) return lx == 2 || lx == 3 && percent(cx, cz, 16) < 40 ? Spot.VENDING_MACHINE : lx == 9 ? Spot.WATER_COOLER : Spot.FLOOR;
                return roll < 8 ? Spot.CHAIR : Spot.FLOOR;
            }
            case RECORDS -> {
                return (lx == 1 || lx == size - 1) && roll < 60 ? Spot.CABINET : Spot.FLOOR;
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

    private Spot corridor(int x, int z) {
        int side = Math.abs(z);
        if (x < -4 || side > 3) return Spot.VOID;
        if (x == -4 || side == 3) return Spot.WALL;
        if (x == -3) return z == 0 ? Spot.THRESHOLD : Spot.FRAME;
        // Supplies get rarer the deeper you go.
        int chance = switch (sector(x)) {
            case 1 -> 50;
            case 2 -> 30;
            case 3 -> 15;
            default -> 5;
        };
        return side == 2 && x > 4 && x % 3 == 0 && hash(x, z, 9) % 1000 < chance ? Spot.CRATE : Spot.FLOOR;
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
            case LEVEL_1 -> 7;
            case LEVEL_2 -> 4;
            case LEVEL_3 -> inBox(cx, cz, Math.floorMod(x, size), Math.floorMod(z, size))
                    ? room(cx, cz) == Room.SANCTUM ? 9 : 4 + hash(cx, cz, 22) % 5 : isCrawlspace(x, z) ? 3 : 4;
            case CORRIDOR -> switch (sector(x)) {
                case 1 -> 4;
                case 2 -> 5;
                case 3 -> 8;
                default -> 4;
            };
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
            case LEVEL_1 -> centre || lz == middle && lx == 0 && percent(cx, cz, 25) < 50 && spot(x, z).walkable;
            case LEVEL_2 -> centre && (exit || percent(cx, cz, 25) < 55);
            case LEVEL_3 -> centre && (exit || percent(cx, cz, 25) < 38);
            case LEVEL_4 -> lz == middle && (lx == 3 || lx == 9) && (exit || percent(cx * 2 + lx / 5, cz, 25) < 70);
            case CORRIDOR -> z == 0 && x >= 0 && switch (sector(x)) {
                case 1 -> x % 6 == 2;
                case 2 -> x % 10 == 2;
                case 3 -> x % 40 == 2;
                default -> x % 14 == 2;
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
