package io.github.backrooms.level0.world;

/**
 * Decides what stands in each column of a sublevel. No Minecraft imports, so it is unit tested.
 * It borrows the walls of a {@link Level0Layout} with a different seed, and so inherits its
 * guarantee: doorways connect everything, as long as nothing is built on a cell's centre cross.
 * Ice cubes are the exception: they fill the centre but leave a walkway around the edge.
 */
public final class SublevelLayout {
    private static final int CELL = Level0Layout.CELL;
    /** Level 0.7 has one way out per square of this many cells. */
    private static final int HOME_SPACING = 32;

    public enum Tile {
        FLOOR, WALL, WINDOW, BROKEN_WALL, FRAME, THRESHOLD, STAIRS_DOWN,
        DOOR_NORTH_SOUTH, DOOR_EAST_WEST, PLATE,
        BARREL, BED_FOOT_WEST, BED_HEAD_WEST, BED_FOOT_EAST, BED_HEAD_EAST,
        COUNTER, STOVE, SINK, TOILET, BARS, HAY, CROP, WATER, RUBBLE, COBWEB, LUMBER,
        LADDER, LADDER_POST, ICE, SNOW;

        /** Whether a player can walk through the column. */
        public boolean walkable() {
            return switch (this) {
                case FLOOR, DOOR_NORTH_SOUTH, DOOR_EAST_WEST, PLATE, SNOW -> true;
                default -> false;
            };
        }
    }

    public enum Room {
        PLAIN, EXIT, HALL,
        BEDROOM, KITCHEN, GYM, GREENHOUSE, WRECK,       // 0.1
        BATHROOM, STAIRWELL, CONSTRUCTION,              // 0.2
        CUBE, DRIFT,                                    // 0.3
        WARD, DEBRIS, STAIRS,                           // 0.5
        HOME                                            // 0.7
    }

    /** Past versions of the Backrooms that Level 0.7 is stitched together from. */
    public enum Era { FADED, CLASSIC, CONCRETE, TILED }

    public enum Climate { NORMAL, HOT, COLD }

    public final Sublevel sublevel;
    private final Level0Layout maze;

    public SublevelLayout(Sublevel sublevel, long seed) {
        this.sublevel = sublevel;
        this.maze = new Level0Layout(seed ^ (0x6A09E667F3BCC909L * (sublevel.ordinal() + 1)));
    }

    public int hash(int x, int z, int salt) {
        return maze.hash(x, z, 100 + salt);
    }

    private int percent(int x, int z, int salt) {
        return hash(x, z, salt) % 100;
    }

    private static int cell(int block) {
        return Math.floorDiv(block, CELL);
    }

    /** Big open halls come from the maze itself, because their walls are missing. */
    public boolean isHall(int cx, int cz) {
        return maze.room(cx, cz) == Level0Layout.Room.HALL;
    }

    /** Level 0.5: 6x6-cell zones where the flooded passages give way to the hospital. */
    public boolean isHospital(int cx, int cz) {
        return percent(Math.floorDiv(cx, 6), Math.floorDiv(cz, 6), 1) < 40;
    }

    /** Level 0.7: every 4x4-cell zone belongs to one era. */
    public Era era(int cx, int cz) {
        return Era.values()[hash(cx >> 2, cz >> 2, 2) % Era.values().length];
    }

    /** Level 0.1: 5x5-cell zones where the temperature control has failed. */
    public Climate climate(int cx, int cz) {
        if (sublevel != Sublevel.ZENITH || room(cx, cz) == Room.EXIT) return Climate.NORMAL;
        int r = percent(Math.floorDiv(cx, 5), Math.floorDiv(cz, 5), 3);
        return r < 10 ? Climate.HOT : r < 20 ? Climate.COLD : Climate.NORMAL;
    }

    public Room room(int cx, int cz) {
        if (sublevel == Sublevel.REMINISCENCE) {
            return Math.floorMod(cx, HOME_SPACING) == 0 && Math.floorMod(cz, HOME_SPACING) == 0 ? Room.HOME : Room.PLAIN;
        }
        if (isHall(cx, cz)) return Room.HALL;
        int r = percent(cx, cz, 4);
        if (r < 4) return Room.EXIT;
        return switch (sublevel) {
            case ZENITH -> r < 20 ? Room.BEDROOM : r < 34 ? Room.KITCHEN : r < 46 ? Room.GYM
                    : r < 62 ? Room.GREENHOUSE : r < 78 ? Room.WRECK : Room.PLAIN;
            case REMODELED -> r < 16 ? Room.BATHROOM : r < 30 ? Room.STAIRWELL : r < 42 ? Room.CONSTRUCTION : Room.PLAIN;
            case ICY -> r < 40 ? Room.CUBE : r < 65 ? Room.DRIFT : Room.PLAIN;
            case INFIRMARY -> !isHospital(cx, cz) ? Room.PLAIN
                    : r < 9 ? Room.STAIRS : r < 55 ? Room.WARD : r < 80 ? Room.DEBRIS : Room.PLAIN;
            default -> Room.PLAIN;
        };
    }

    /** Where someone who enters near this cell should arrive: always next to a way back out. */
    public int[] arrivalCell(int cx, int cz) {
        if (sublevel == Sublevel.REMINISCENCE) {
            return new int[] {Math.floorDiv(cx + HOME_SPACING / 2, HOME_SPACING) * HOME_SPACING,
                    Math.floorDiv(cz + HOME_SPACING / 2, HOME_SPACING) * HOME_SPACING};
        }
        return Level0Layout.nearestCell(cx, cz, (x, z) -> room(x, z) == Room.EXIT);
    }

    public Tile tile(int x, int z) {
        int cx = cell(x), cz = cell(z);
        int lx = Math.floorMod(x, CELL), lz = Math.floorMod(z, CELL);
        if (Level0Layout.isBorder(x, z)) return border(x, z, cx, cz, lx, lz);

        boolean crossX = lx >= 3 && lx <= 5, crossZ = lz >= 3 && lz <= 5;
        Room room = room(cx, cz);
        if (room == Room.CUBE) return lx >= 2 && lx <= 6 && lz >= 2 && lz <= 6 ? Tile.ICE : Tile.FLOOR;
        if (crossX || crossZ) {
            boolean plate = lz == 4 && (lx == 1 && hasDoor(cx, cz, true) || lx == 7 && hasDoor(cx + 1, cz, true))
                    || lx == 4 && (lz == 1 && hasDoor(cx, cz, false) || lz == 7 && hasDoor(cx, cz + 1, false));
            return plate ? Tile.PLATE : Tile.FLOOR;
        }

        // From here on (lx, lz) is in one of the four 2x2 corners.
        int spot = hash(x, z, 5);
        switch (room) {
            case EXIT, STAIRS -> {
                if (Level0Layout.isThresholdSpot(lx, lz)) return room == Room.EXIT ? Tile.THRESHOLD : Tile.STAIRS_DOWN;
                if (Level0Layout.isThresholdFrame(lx, lz)) return Tile.FRAME;
            }
            case BEDROOM, WARD -> {
                boolean bedRow = lz == 1 || lz == 7 && room == Room.WARD;
                if (bedRow && percent(cx, cz * 2 + (lz == 1 ? 0 : 1), 6) < 75) {
                    return switch (lx) {
                        case 1 -> Tile.BED_HEAD_WEST;
                        case 2 -> Tile.BED_FOOT_WEST;
                        case 6 -> Tile.BED_FOOT_EAST;
                        default -> Tile.BED_HEAD_EAST;
                    };
                }
                if (lx == 1 && lz == 6 && percent(cx, cz, 7) < 40) return Tile.BARREL;
                if (room == Room.WARD && spot % 9 == 0) return Tile.COBWEB;
            }
            case KITCHEN -> {
                if (lz == 1) return lx == 1 ? Tile.STOVE : lx == 6 ? Tile.SINK : Tile.COUNTER;
                if (lx == 7 && lz == 7 && percent(cx, cz, 7) < 60) return Tile.BARREL;
            }
            case GYM -> {
                if (lz == 1) return Tile.BARS;
                if (lz == 7) return Tile.HAY;
            }
            case GREENHOUSE -> {
                return lx == 1 || lx == 7 ? Tile.CROP : Tile.WATER;
            }
            case WRECK, DEBRIS, CONSTRUCTION -> {
                if (lx == 7 && lz == 1 && percent(cx, cz, 7) < 25) return Tile.BARREL;
                if (spot % 3 == 0) return room == Room.CONSTRUCTION ? Tile.LUMBER : Tile.RUBBLE;
                if (room == Room.DEBRIS && spot % 5 == 0) return Tile.COBWEB;
            }
            case BATHROOM -> {
                if (lz == 1) return lx == 1 ? Tile.TOILET : lx == 6 ? Tile.SINK : Tile.FLOOR;
            }
            case STAIRWELL -> {
                if (lx == 6 && lz == 6) return Tile.LADDER;
                if (lx == 6 && lz == 7) return Tile.LADDER_POST;
            }
            case DRIFT -> {
                return Tile.SNOW;
            }
            case PLAIN -> {
                int chance = sublevel == Sublevel.REMINISCENCE ? 8 : 4;
                if (lx == 1 && lz == 1 && percent(cx, cz, 7) < chance) return Tile.BARREL;
            }
            default -> { }
        }
        return Tile.FLOOR;
    }

    private Tile border(int x, int z, int cx, int cz, int lx, int lz) {
        boolean corner = lx == 0 && lz == 0;
        boolean west = lx == 0;
        int offset = west ? lz : lx;
        if (!corner && hasDoor(cx, cz, west)) {
            return offset != 4 ? Tile.WALL : west ? Tile.DOOR_EAST_WEST : Tile.DOOR_NORTH_SOUTH;
        }
        if (!maze.isBorderWall(x, z)) return Tile.FLOOR;
        if (corner) return Tile.WALL;
        int style = percent(cx * 2 + (west ? 1 : 0), cz, 8);
        return switch (sublevel) {
            case ZENITH -> room(cx, cz) == Room.WRECK && hash(x, z, 9) % 3 == 0 ? Tile.BROKEN_WALL
                    : style < 45 && offset >= 2 && offset <= 6 ? Tile.WINDOW : Tile.WALL;
            case INFIRMARY -> isHospital(cx, cz) && hash(x, z, 9) % 8 == 0 ? Tile.BROKEN_WALL : Tile.WALL;
            case REMODELED -> room(cx, cz) == Room.CONSTRUCTION && hash(x, z, 9) % 3 == 0 ? Tile.BROKEN_WALL : Tile.WALL;
            default -> Tile.WALL;
        };
    }

    /** Level 0.1: whether the cell's west (or north) doorway has an automatic door in it. */
    private boolean hasDoor(int cx, int cz, boolean west) {
        if (sublevel != Sublevel.ZENITH) return false;
        boolean hall = isHall(cx, cz) && (west ? isHall(cx - 1, cz) : isHall(cx, cz - 1));
        boolean open = west ? maze.westOpen(cx, cz) : maze.northOpen(cx, cz);
        return open && !hall && percent(cx * 2 + (west ? 1 : 0), cz, 10) < 40;
    }

    public boolean isLight(int x, int z) {
        int cx = cell(x), cz = cell(z);
        int lx = Math.floorMod(x, CELL), lz = Math.floorMod(z, CELL);
        Room room = room(cx, cz);
        boolean panel = lz == 4 && (lx == 3 || lx == 4);
        return switch (room) {
            case EXIT, STAIRS, HOME, HALL -> panel;
            // Crops need light in every corner.
            case GREENHOUSE -> panel || (lx == 2 || lx == 6) && (lz == 2 || lz == 6);
            case WRECK -> false;
            default -> panel && percent(cx, cz, 11) < (sublevel == Sublevel.INFIRMARY ? 60 : 80);
        };
    }

    public boolean isVent(int x, int z) {
        return Math.floorMod(x, CELL) == 2 && Math.floorMod(z, CELL) == 2
                && percent(cell(x), cell(z), 12) < (sublevel == Sublevel.ICY ? 50 : 8);
    }
}
