package io.github.backrooms.level0.world;

/**
 * The Hub: one tunnel along x, centred on (0, 0), with a doorway every {@link #SPACING} blocks on
 * both sides. Doors without a destination are sealed, ready for levels that do not exist yet.
 */
public final class HubLayout {
    /** The tunnel is open for x in -HALF_LENGTH..HALF_LENGTH and z in -HALF_WIDTH..HALF_WIDTH. */
    public static final int HALF_LENGTH = 44;
    public static final int HALF_WIDTH = 7;
    public static final int SPACING = 12;
    private static final int DOORS = 3;

    /** What a doorway leads to. */
    public enum Door { LEVEL_0, LEVEL_0_1, LEVEL_0_5, LEVEL_0_7, SEALED }

    private HubLayout() {}

    /** Whether any block belongs to the Hub in this column. Everything else is empty void. */
    public static boolean isInside(int x, int z) {
        return Math.abs(x) <= HALF_LENGTH + 3 && Math.abs(z) <= HALF_WIDTH + 3;
    }

    public static boolean isOpen(int x, int z) {
        return Math.abs(x) <= HALF_LENGTH && Math.abs(z) <= HALF_WIDTH;
    }

    /** Distance along x to the nearest doorway's centre, or a large number past the last one. */
    public static int doorOffset(int x) {
        int index = Math.round((float) x / SPACING);
        return Math.abs(index) > DOORS ? 99 : Math.abs(x - index * SPACING);
    }

    /** The doorway nearest to x, on the north (z &lt; 0) or south side. */
    public static Door door(int x, boolean north) {
        int index = Math.round((float) x / SPACING);
        if (north) {
            if (index == 0) return Door.LEVEL_0;
            if (index == -1) return Door.LEVEL_0_1;
            if (index == 1) return Door.LEVEL_0_5;
        } else if (index == 0) {
            return Door.LEVEL_0_7;
        }
        return Door.SEALED;
    }

    /** Lowest solid block above the floor: the ceiling slopes down towards the walls. */
    public static int ceiling(int z) {
        int side = Math.abs(z);
        return side <= 3 ? 10 : side <= 5 ? 9 : 8;
    }
}
