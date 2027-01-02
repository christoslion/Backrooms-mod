package io.github.backrooms.level0.world;

import org.jspecify.annotations.Nullable;

/**
 * The Hub: one low, narrow service corridor along x, centred on (0, 0), with an iron door every
 * {@link #SPACING} blocks on both sides. Piers jut out between the doors, alternating sides, so
 * nobody can ever see further than the next pair. Doors without a destination do not open.
 */
public final class HubLayout {
    public static final int SPACING = 8;
    /** Doors are numbered -DOORS..DOORS on each side. */
    private static final int DOORS = 4;
    /** The corridor is open for x in -HALF_LENGTH..HALF_LENGTH and z in -HALF_WIDTH..HALF_WIDTH. */
    public static final int HALF_LENGTH = DOORS * SPACING + 5;
    public static final int HALF_WIDTH = 2;
    /** Blocks from the floor to the ceiling. */
    public static final int CEILING = 4;

    /** Where each door leads, and the symbol above it. This is the one place to edit to move a door. */
    public enum Door {
        LEVEL_0(0, true, null, Feature.LEVEL_0),
        LEVEL_0_1(-1, true, Sublevel.ZENITH),
        LEVEL_0_5(1, true, Sublevel.INFIRMARY),
        LEVEL_0_7(0, false, Sublevel.REMINISCENCE),
        LEVEL_1(-2, false, Sublevel.LEVEL_1),
        LEVEL_2(2, false, Sublevel.LEVEL_2),
        LEVEL_3(3, true, Sublevel.LEVEL_3),
        LEVEL_4(-3, true, Sublevel.LEVEL_4),
        LEVEL_5(-1, false, Sublevel.LEVEL_5),
        LEVEL_6(1, false, Sublevel.LEVEL_6),
        LEVEL_7(3, false, Sublevel.LEVEL_7),
        LEVEL_8(-3, false, Sublevel.LEVEL_8),
        LEVEL_9(4, false, Sublevel.LEVEL_9),
        LEVEL_10(-4, false, Sublevel.LEVEL_10),
        LEVEL_11(2, true, Sublevel.LEVEL_11),
        SEALED(99, true, null, Feature.HUB);

        final int index;
        final boolean north;
        /** Null for Level 0. */
        public final @Nullable Sublevel destination;
        final Feature feature;

        Door(int index, boolean north, Sublevel destination) {
            this(index, north, destination, destination.feature);
        }

        Door(int index, boolean north, @Nullable Sublevel destination, Feature feature) {
            this.index = index;
            this.north = north;
            this.destination = destination;
            this.feature = feature;
        }

        public int x() {
            return index * SPACING;
        }

        /** The column of darkness behind the door. */
        public int z() {
            return north ? -HALF_WIDTH - 2 : HALF_WIDTH + 2;
        }
    }

    private HubLayout() {}

    /** Whether any block belongs to the Hub in this column. Everything else is empty void. */
    public static boolean isInside(int x, int z) {
        return Math.abs(x) <= HALF_LENGTH + 3 && Math.abs(z) <= HALF_WIDTH + 4;
    }

    public static boolean isOpen(int x, int z) {
        return Math.abs(x) <= HALF_LENGTH && Math.abs(z) <= HALF_WIDTH && !isPier(x, z);
    }

    /** Halfway between two doors. Leaves a gap of two blocks, on the left and the right in turn. */
    private static boolean isPier(int x, int z) {
        if (Math.floorMod(x, SPACING) != SPACING / 2) return false;
        return Math.floorMod(x, SPACING * 2) < SPACING ? z <= 0 : z >= 0;
    }

    /** Steps along x from the nearest door (negative is west), or a large number past the last one. */
    public static int doorOffset(int x) {
        int index = Math.round((float) x / SPACING);
        return Math.abs(index) > DOORS ? 99 : x - index * SPACING;
    }

    /** The door nearest to x, on the north (z &lt; 0) or south side. */
    public static Door door(int x, boolean north) {
        int index = Math.round((float) x / SPACING);
        for (Door door : Door.values()) {
            if (door.index == index && door.north == north) return door;
        }
        return Door.SEALED;
    }
}
