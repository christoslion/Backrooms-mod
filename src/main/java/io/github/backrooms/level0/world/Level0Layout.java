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
 */
public final class Level0Layout {
    public static final int CELL = 8;

    public enum Room { PLAIN, HALLWAY, NARROW, TILTED, PILLARS, STUB, HALL, PITFALL, RED, MANILA }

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
        return chance(cx >> 2, cz >> 2, 1, 8);
    }

    public Room room(int cx, int cz) {
        if (inHall(cx, cz)) return Room.HALL;
        int r = hash(cx, cz, 2) % 1000;
        if (r < 2) return Room.RED;
        if (r < 3) return Room.MANILA;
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

    /** Whether the column at block (x, z) is solid wall between floor and ceiling. */
    public boolean isWall(int x, int z) {
        int cx = Math.floorDiv(x, CELL), cz = Math.floorDiv(z, CELL);
        int lx = Math.floorMod(x, CELL), lz = Math.floorMod(z, CELL);
        Room room = room(cx, cz);

        if (lx == 0 && lz == 0) {
            // Corner posts, removed inside halls except on a sparse pillar grid.
            boolean interior = inHall(cx, cz) && inHall(cx - 1, cz) && inHall(cx, cz - 1) && inHall(cx - 1, cz - 1);
            return !interior || ((cx & 1) == 0 && (cz & 1) == 0);
        }
        if (lx == 0) return isDoorwayWall(westOpen(cx, cz), inHall(cx, cz) && inHall(cx - 1, cz), lz, cx, cz, 8);
        if (lz == 0) return isDoorwayWall(northOpen(cx, cz), inHall(cx, cz) && inHall(cx, cz - 1), lx, cx, cz, 9);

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
            default -> false;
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

    /** Ceiling light: a two-block panel, inconsistently placed, never in pitfall or red rooms. */
    public boolean isLight(int x, int z) {
        int cx = Math.floorDiv(x, CELL), cz = Math.floorDiv(z, CELL);
        int lx = Math.floorMod(x, CELL), lz = Math.floorMod(z, CELL);
        Room room = room(cx, cz);
        if (room == Room.PITFALL || room == Room.RED) return false;
        if (room != Room.MANILA && !chance(cx, cz, 13, 80)) return false;
        int row = chance(cx, cz, 14, 25) ? 3 : 4;
        return lz == row && (lx == 3 || lx == 4);
    }

    public boolean isVent(int x, int z) {
        return Math.floorMod(x, CELL) == 5 && Math.floorMod(z, CELL) == 6
                && chance(Math.floorDiv(x, CELL), Math.floorDiv(z, CELL), 15, 8);
    }
}
