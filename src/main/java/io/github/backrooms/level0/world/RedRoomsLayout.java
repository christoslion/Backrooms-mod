package io.github.backrooms.level0.world;

/**
 * The Red Rooms: five places in a fixed order (starting room, hallway with one turn, tally room,
 * hallway with two turns, empty room) that repeat every {@link #PERIOD} blocks along x. Parallel
 * copies lie {@link #LANE} blocks apart along z and never touch.
 *
 * Because the blocks repeat exactly, moving a player by a multiple of PERIOD is invisible to them.
 * That is what closes the loop.
 */
public final class RedRoomsLayout {
    public static final int PERIOD = 80;
    public static final int LANE = 32;
    /** Each pocket is this long; players are kept away from its ends. */
    public static final int POCKET = PERIOD * 5;
    private static final int SHIFT = PERIOD * 2;

    public static final int START_U = 7;
    public static final int START_V = 14;

    /** Open floor as {minU, minV, maxU, maxV}, all inclusive. */
    private static final int[][] OPEN = {
            {1, 9, 13, 19},                                     // starting room
            {14, 10, 22, 12}, {20, 10, 22, 21},                 // hallway, one turn
            {16, 22, 28, 30},                                   // tally room
            {29, 26, 38, 28}, {36, 12, 38, 28}, {36, 12, 50, 14}, // hallway, two turns
            {51, 8, 65, 19},                                    // empty room
            {66, 13, 80, 15}                                    // and back to the start
    };

    private RedRoomsLayout() {}

    public static boolean isOpen(int x, int z) {
        int u = Math.floorMod(x, PERIOD), v = Math.floorMod(z, LANE);
        for (int[] r : OPEN) {
            if (v >= r[1] && v <= r[3] && (u >= r[0] && u <= r[2] || u + PERIOD <= r[2])) return true;
        }
        return false;
    }

    /** Blocks to the nearest open column, capped at 3. */
    public static int depth(int x, int z) {
        for (int d = 0; d < 3; d++) {
            for (int dx = -d; dx <= d; dx++) {
                for (int dz = -d; dz <= d; dz++) {
                    // Do not look across into the neighbouring lane.
                    if (Math.floorDiv(z + dz, LANE) == Math.floorDiv(z, LANE) && isOpen(x + dx, z + dz)) return d;
                }
            }
        }
        return 3;
    }

    /** The same everywhere the loop repeats, so nothing gives the seam away. */
    public static int hash(int x, int z, int salt) {
        int h = Math.floorMod(x, PERIOD) * 73428767 ^ Math.floorMod(z, LANE) * 91227153 ^ salt * 43828943;
        h = (h ^ (h >>> 15)) * 0x2C1B3C6D;
        h = (h ^ (h >>> 12)) * 0x297A2D39;
        return (h ^ (h >>> 15)) >>> 1;
    }

    public static boolean isTally(int x, int z) {
        int u = Math.floorMod(x, PERIOD), v = Math.floorMod(z, LANE);
        return v == 31 && u >= 19 && u <= 25;
    }

    public static boolean isLight(int x, int z) {
        int u = Math.floorMod(x, PERIOD), v = Math.floorMod(z, LANE);
        return u == 7 && v == 14 || u == 21 && v == 15 || u == 22 && v == 26
                || u == 37 && v == 20 || u == 58 && v == 14 || u == 72 && v == 14;
    }

    /** How far to move a player at x so they stay inside their pocket; 0 while they already are. */
    public static int wrap(double x) {
        int local = Math.floorMod((int) Math.floor(x), POCKET);
        if (local < PERIOD) return SHIFT;
        if (local >= POCKET - PERIOD) return -SHIFT;
        return 0;
    }
}
