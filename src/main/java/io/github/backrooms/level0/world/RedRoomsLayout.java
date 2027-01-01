package io.github.backrooms.level0.world;

/**
 * The trick behind the Red Rooms. A red zone is a square of {@link #CELLS} cells whose walls repeat
 * every {@link #PERIOD} cells. Moving a player by exactly one period is therefore invisible, and
 * anyone who has reached the middle can be kept there by moving them back whenever they stray.
 *
 * All positions here are in blocks, relative to the zone's north-west corner.
 */
public final class RedRoomsLayout {
    public static final int PERIOD = 6;
    public static final int CELLS = PERIOD * 3;
    public static final int PERIOD_BLOCKS = PERIOD * Level0Layout.CELL;
    /** How far past the middle a player gets before being moved. Keeps the seam out of sight. */
    private static final int SLACK = 16;

    private RedRoomsLayout() {}

    /** Whether a position is in the middle third, where the trap closes. */
    public static boolean isCore(int local) {
        return local >= PERIOD_BLOCKS && local < PERIOD_BLOCKS * 2;
    }

    /** How far to move a trapped player along one axis, or 0. */
    public static int wrap(int local) {
        if (local < PERIOD_BLOCKS - SLACK) return PERIOD_BLOCKS;
        if (local >= PERIOD_BLOCKS * 2 + SLACK) return -PERIOD_BLOCKS;
        return 0;
    }
}
