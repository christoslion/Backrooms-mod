package io.github.backrooms.level0.world;

/**
 * Pure maze logic (no Minecraft imports, so it is unit tested).
 * The world is a grid of 8x8 cells, 2x2 per chunk. Each cell owns its west wall
 * (local x = 0) and north wall (local z = 0).
 *
 * Navigability rules:
 * 1. At least 3 of the 4 walls inside a chunk are open, so its cells are connected.
 * 2. At least one of the 2 wall segments on a chunk's west and north edge is open,
 *    so neighbouring chunks are connected.
 * 3. Every doorway covers offsets 3..5, and nothing is built on the centre cross
 *    (x in 3..5 or z in 3..5), so a walk from doorway to doorway always exists.
 *    The one exception is the Manila Room, which fills a whole chunk and keeps a corridor
 *    around itself instead.
 */
public final class Level0Layout {
    public static final int CELL = 8;

    public enum Room {
        PLAIN, HALLWAY, NARROW, TILTED, PILLARS, STUB, HALL, PITFALL,
        /** Looks wrong on purpose: walking into the middle drops you into the Red Rooms. */
        RED,
        MANILA,
        ZENITH_DOOR(Sublevel.ZENITH), REMODELED_DOOR(Sublevel.REMODELED), ICY_DOOR(Sublevel.ICY),
        INFIRMARY_DOOR(Sublevel.INFIRMARY), REMINISCENCE_DOOR(Sublevel.REMINISCENCE);

        /** Where the doorway in this room leads, or null. */
        public final Sublevel leadsTo;

        Room() {
            this(null);
        }

        Room(Sublevel leadsTo) {
            this.leadsTo = leadsTo;
        }
    }

    /** What stands in a column of a Manila Room chunk. */
    public enum ManilaTile { CORRIDOR, WALL, DOOR_NORTH_SOUTH, DOOR_EAST_WEST, FLOOR, TABLE, CUPBOARD, LAMP, CHAIR_WEST, CHAIR_EAST }

    private final long seed;

    public Level0Layout(long seed) {
        this.seed = seed;
    }

    /** Deterministic non-negative hash of a position. */
    public int hash(int x, int z, int salt) {
        long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL) ^ (salt * 0x165667B19E3779F9L);
        h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
        h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
        return (int) ((h ^ (h >>> 31)) >>> 33);
    }

    private boolean chance(int x, int z, int salt, int percent) {
        return hash(x, z, salt) % 100 < percent;
    }

    /** 4x4-cell zones that become big open pillar halls. */
    private boolean inHall(int cx, int cz) {
        return !isManila(cx, cz) && chance(cx >> 2, cz >> 2, 1, 8);
    }

    /** About one chunk in 200 is taken over by the Manila Room. */
    public boolean isManila(int cx, int cz) {
        return hash(cx >> 1, cz >> 1, 31) % 200 == 0;
    }

    /** 6x6-cell zones without any working lights. The way down to Level 0.5 is only found here. */
    public boolean isBlackout(int cx, int cz) {
        return chance(Math.floorDiv(cx, 6), Math.floorDiv(cz, 6), 32, 5);
    }

    public Room room(int cx, int cz) {
        if (isManila(cx, cz)) return Room.MANILA;
        if (inHall(cx, cz)) return Room.HALL;
        int r = hash(cx, cz, 2) % 1000;
        if (r < 2) return Room.RED;
        if (r >= 940) {
            if (r < 980) return isBlackout(cx, cz) ? Room.INFIRMARY_DOOR : Room.PLAIN;
            if (r < 982) return Room.RED;
            if (r < 985) return Room.ZENITH_DOOR;
            if (r < 988) return Room.REMODELED_DOOR;
            if (r < 991) return Room.ICY_DOOR;
            if (r < 994) return Room.REMINISCENCE_DOOR;
        }
        if (r < 23) return Room.PITFALL;
        if (r < 123) return Room.HALLWAY;
        if (r < 173) return Room.NARROW;
        if (r < 203) return Room.TILTED;
        if (r < 283) return Room.PILLARS;
        if (r < 483) return Room.STUB;
        return Room.PLAIN;
    }

    public boolean westOpen(int cx, int cz) {
        boolean chunkEdge = (cx & 1) == 0;
        if (chunkEdge) {
            int forced = hash(cx >> 1, cz >> 1, 3) & 1;
            if ((cz & 1) == forced) return true;
        } else if (internalOpen(cx >> 1, cz >> 1, cz & 1)) {
            return true;
        }
        return (inHall(cx, cz) && inHall(cx - 1, cz)) || chance(cx, cz, 4, 25);
    }

    public boolean northOpen(int cx, int cz) {
        boolean chunkEdge = (cz & 1) == 0;
        if (chunkEdge) {
            int forced = hash(cx >> 1, cz >> 1, 5) & 1;
            if ((cx & 1) == forced) return true;
        } else if (internalOpen(cx >> 1, cz >> 1, 2 + (cx & 1))) {
            return true;
        }
        return (inHall(cx, cz) && inHall(cx, cz - 1)) || chance(cx, cz, 6, 25);
    }

    /** Internal walls 0..3 of a chunk: one is the "closed candidate", the other three are open. */
    private boolean internalOpen(int chunkX, int chunkZ, int wall) {
        return hash(chunkX, chunkZ, 7) % 4 != wall;
    }

    /** The nearest cell whose centre is safe to arrive in: no trap, pit or furniture. */
    public int[] safeCell(int cx, int cz) {
        return nearestCell(cx, cz, (x, z) -> {
            Room room = room(x, z);
            return room != Room.RED && room != Room.MANILA && room != Room.PITFALL;
        });
    }

    interface CellTest {
        boolean test(int cx, int cz);
    }

    /** Searches outward in square rings. Every caller looks for something common, so this stays short. */
    static int[] nearestCell(int cx, int cz, CellTest test) {
        for (int radius = 0; radius < 128; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) == radius && test.test(cx + dx, cz + dz)) {
                        return new int[] {cx + dx, cz + dz};
                    }
                }
            }
        }
        return new int[] {cx, cz};
    }

    /** Only meaningful inside a Manila Room chunk: an 8x8 room, its shell, and a corridor around it. */
    public ManilaTile manilaTile(int x, int z) {
        int mx = Math.floorMod(x, CELL * 2), mz = Math.floorMod(z, CELL * 2);
        if (mx < 3 || mx > 12 || mz < 3 || mz > 12) return ManilaTile.CORRIDOR;
        if (mz == 3 && mx == 7 || mz == 12 && mx == 8) return ManilaTile.DOOR_NORTH_SOUTH;
        if (mx == 3 && mz == 8 || mx == 12 && mz == 7) return ManilaTile.DOOR_EAST_WEST;
        if (mx == 3 || mx == 12 || mz == 3 || mz == 12) return ManilaTile.WALL;
        if (mx == 5 && mz == 7) return ManilaTile.CHAIR_WEST;
        if (mx == 10 && mz == 8) return ManilaTile.CHAIR_EAST;
        boolean innerX = mx == 7 || mx == 8, innerZ = mz == 7 || mz == 8;
        if (innerX && innerZ) return mx == mz ? ManilaTile.CUPBOARD : ManilaTile.LAMP;
        // A 4x4 square without its corners: as octagonal as blocks get.
        if (innerX && (mz == 6 || mz == 9) || innerZ && (mx == 6 || mx == 9)) return ManilaTile.TABLE;
        return ManilaTile.FLOOR;
    }

    /** The one-wide doorway in the south-east corner of a room that leads to a sublevel. */
    static boolean isThresholdSpot(int lx, int lz) {
        return lx == 6 && lz == 7;
    }

    /** The solid frame that shields that doorway from the neighbouring rooms. */
    static boolean isThresholdFrame(int lx, int lz) {
        return lx == 7 && (lz == 6 || lz == 7);
    }

    public boolean isThreshold(int x, int z) {
        return isThresholdSpot(Math.floorMod(x, CELL), Math.floorMod(z, CELL))
                && room(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL)).leadsTo != null;
    }

    /** Whether (x, z) is on the line between two cells. */
    static boolean isBorder(int x, int z) {
        return Math.floorMod(x, CELL) == 0 || Math.floorMod(z, CELL) == 0;
    }

    /** For columns where {@link #isBorder} holds: whether the wall there is solid. */
    boolean isBorderWall(int x, int z) {
        int cx = Math.floorDiv(x, CELL), cz = Math.floorDiv(z, CELL);
        int lx = Math.floorMod(x, CELL), lz = Math.floorMod(z, CELL);
        if (lx == 0 && lz == 0) {
            // Corner posts, removed inside halls except on a sparse pillar grid.
            boolean interior = inHall(cx, cz) && inHall(cx - 1, cz) && inHall(cx, cz - 1) && inHall(cx - 1, cz - 1);
            return !interior || ((cx & 1) == 0 && (cz & 1) == 0);
        }
        if (lx == 0) return isDoorwayWall(westOpen(cx, cz), inHall(cx, cz) && inHall(cx - 1, cz), lz, cx, cz, 8);
        return isDoorwayWall(northOpen(cx, cz), inHall(cx, cz) && inHall(cx, cz - 1), lx, cx, cz, 9);
    }

    /** Whether the column at block (x, z) is solid wall between floor and ceiling. */
    public boolean isWall(int x, int z) {
        int cx = Math.floorDiv(x, CELL), cz = Math.floorDiv(z, CELL);
        int lx = Math.floorMod(x, CELL), lz = Math.floorMod(z, CELL);
        Room room = room(cx, cz);

        // The Manila Room replaces the walls inside its chunk, but not the ones around it.
        if (room == Room.MANILA && Math.floorMod(x, CELL * 2) != 0 && Math.floorMod(z, CELL * 2) != 0) {
            return manilaTile(x, z) == ManilaTile.WALL;
        }
        if (isBorder(x, z)) return isBorderWall(x, z);

        // Interior features never touch the centre cross.
        if ((lx >= 3 && lx <= 5) || (lz >= 3 && lz <= 5)) {
            // Narrow rooms squeeze the 3-wide cross down to 1 block.
            return room == Room.NARROW && lx != 4 && lz != 4;
        }
        return switch (room) {
            case HALLWAY, NARROW -> true;
            case TILTED -> lz <= lx / 3 || lz >= 6 + lx / 3;
            case PILLARS -> (lx == 2 || lx == 6) && (lz == 2 || lz == 6);
            case STUB -> lx == (hash(cx, cz, 10) % 2 == 0 ? 2 : 6) && (hash(cx, cz, 11) % 2 == 0 ? lz <= 2 : lz >= 6);
            default -> room.leadsTo != null && isThresholdFrame(lx, lz);
        };
    }

    private boolean isDoorwayWall(boolean open, boolean hall, int offset, int cx, int cz, int salt) {
        if (!open) return true;
        if (hall || chance(cx, cz, salt, 30)) return false; // wall removed entirely
        int from = 1 + hash(cx, cz, salt + 20) % 3;  // 1..3
        int to = 5 + hash(cx, cz, salt + 40) % 3;    // 5..7
        return offset < from || offset > to;
    }

    /** Holes in the floor of pitfall rooms, only in the corner quadrants. */
    public boolean isPit(int x, int z) {
        int lx = Math.floorMod(x, CELL), lz = Math.floorMod(z, CELL);
        return room(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL)) == Room.PITFALL
                && (lx == 1 || lx == 2 || lx == 6 || lx == 7)
                && (lz == 1 || lz == 2 || lz == 6 || lz == 7);
    }

    /** 6x6-cell zones where the lights misbehave. */
    public boolean isFlickerZone(int x, int z) {
        return chance(Math.floorDiv(x, CELL * 6), Math.floorDiv(z, CELL * 6), 12, 7);
    }

    /** Ceiling light: a two-block panel, inconsistently placed, never in pitfall rooms or blackout zones. */
    public boolean isLight(int x, int z) {
        int cx = Math.floorDiv(x, CELL), cz = Math.floorDiv(z, CELL);
        int lx = Math.floorMod(x, CELL), lz = Math.floorMod(z, CELL);
        Room room = room(cx, cz);
        if (room == Room.MANILA) {
            int mx = Math.floorMod(x, CELL * 2), mz = Math.floorMod(z, CELL * 2);
            return (mx == 5 || mx == 10 || mx == 1 || mx == 14) && (mz == 5 || mz == 10);
        }
        if (room == Room.PITFALL) return false;
        // Rooms worth noticing are always lit, even in a blackout zone.
        if (room != Room.RED && room.leadsTo == null && (isBlackout(cx, cz) || !chance(cx, cz, 13, 80))) return false;
        int row = chance(cx, cz, 14, 25) ? 3 : 4;
        return lz == row && (lx == 3 || lx == 4);
    }

    public boolean isVent(int x, int z) {
        return Math.floorMod(x, CELL) == 5 && Math.floorMod(z, CELL) == 6
                && chance(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL), 15, 8);
    }
}
