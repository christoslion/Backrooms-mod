package io.github.backrooms.level0.world;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jspecify.annotations.Nullable;

/**
 * The Hub: a road tunnel along x, with a raised walkway on both sides and a door in each wall every {@link #SPACING} blocks. It bends,
 * so that neither end can be seen from the middle. Act 1 lies west of the middle, everything later lies east.
 *
 * <p><b>A new dimension gets its door by itself.</b> Every {@link Sublevel} that is not listed below is added at the eastern end, where a
 * few sealed doors wait for it. {@link HubDoors} then opens them in worlds that already have a Hub. No Minecraft imports.
 */
public final class HubLayout {
    public static final int SPACING = 8;
    /** Blocks along z from the old Hub, a narrow corridor, to this one. What players left in there stays where it is. */
    public static final int MIDDLE = 1024;
    /** The tunnel is open for z in -HALF_WIDTH..HALF_WIDTH, measured from its own middle line. */
    public static final int HALF_WIDTH = 9;
    /** Up to here it is road, one block lower than the walkways. Then comes a step. */
    public static final int ROAD = 6, STEP = 7;
    /** Pairs of sealed doors after the last one at each end. */
    private static final int SPARE_WEST = 2, SPARE_EAST = 4;

    private static final List<Sublevel> WEST = List.of(Sublevel.INFIRMARY, Sublevel.REMINISCENCE, Sublevel.LEVEL_1, Sublevel.CORRIDOR, Sublevel.MALIGNANCE,
            Sublevel.INVERTED, Sublevel.LEVEL_2, Sublevel.LEVEL_3, Sublevel.ELECTROPOLIS, Sublevel.LEVEL_4);
    private static final List<Sublevel> EAST = List.of(Sublevel.LEVEL_5, Sublevel.CASINO, Sublevel.SCENIC_VIEWS, Sublevel.LIBRARY, Sublevel.MONASTERIES,
            Sublevel.LEVEL_6, Sublevel.SNACKROOMS, Sublevel.NEON_MAZE, Sublevel.VANTABLACK, Sublevel.PIERCE_THE_VEIL, Sublevel.LEVEL_7, Sublevel.EVACUATION,
            Sublevel.FORSAKEN_DEBRIS, Sublevel.HADAL_ZONE, Sublevel.TARTAREAL_ZONE, Sublevel.LEVEL_8, Sublevel.LEVEL_9, Sublevel.LEVEL_10, Sublevel.LEVEL_11,
            Sublevel.SUBLIMITY, Sublevel.LEVEL_FUN, Sublevel.CRIMSON_FOREST);
    /** Connected to nothing: Kitty finds her own guests, and only the dead get to Level !. */
    private static final Set<Sublevel> APART = EnumSet.of(Sublevel.HUB, Sublevel.KITTYS_HOUSE, Sublevel.LEVEL_RUN);

    /** Nobody is supposed to know about these. Their doors only open once somebody has been there. */
    private static final Set<Sublevel> SECRET = EnumSet.of(Sublevel.GREY_JUNGLE);

    /** A door that leads somewhere. Without a destination it leads to Level 0, unless it is {@link #SEALED}. */
    public record Door(int slot, boolean north, @Nullable Sublevel destination, Feature feature) {
        /** Any door that does not open. */
        public static final Door SEALED = new Door(999, true, null, Feature.HUB);

        private static final Map<Integer, Door> PLACES = new HashMap<>();
        private static final List<Door> ALL = new ArrayList<>();
        private static final int FIRST, LAST;

        static {
            add(0, true, null);
            add(0, false, Sublevel.ZENITH);
            for (int i = 0; i < WEST.size(); i++) add(-1 - i / 2, i % 2 == 0, WEST.get(i));
            List<Sublevel> east = new ArrayList<>(EAST);
            for (Sublevel sublevel : Sublevel.values()) {
                // What lies inside another level is not a dimension of its own.
                boolean listed = sublevel == Sublevel.ZENITH || WEST.contains(sublevel) || EAST.contains(sublevel);
                if (!listed && !APART.contains(sublevel) && sublevel.host() == null) east.add(sublevel);
            }
            for (int i = 0; i < east.size(); i++) add(1 + i / 2, i % 2 == 0, east.get(i));
            FIRST = -(WEST.size() + 1) / 2 - SPARE_WEST;
            LAST = (east.size() + 1) / 2 + SPARE_EAST;
        }

        private static void add(int slot, boolean north, @Nullable Sublevel destination) {
            Door door = new Door(slot, north, destination, destination == null ? Feature.LEVEL_0 : destination.feature);
            ALL.add(door);
            PLACES.put(place(slot, north), door);
        }

        private static int place(int slot, boolean north) {
            return slot * 2 + (north ? 0 : 1);
        }

        /** Every door that leads somewhere. */
        public static List<Door> all() {
            return List.copyOf(ALL);
        }

        /** The id of the level behind it, which is also the symbol above it. */
        public String symbol() {
            return this == SEALED ? "sealed" : destination == null ? "level_0" : destination.id;
        }

        public boolean isSecret() {
            return destination != null && SECRET.contains(destination);
        }

        public int x() {
            return slot * SPACING;
        }

        /** The column of darkness behind the door, in the world. */
        public int z() {
            return HubLayout.behind(slot, north);
        }
    }

    private HubLayout() {}

    public static int firstSlot() {
        return Door.FIRST;
    }

    public static int lastSlot() {
        return Door.LAST;
    }

    /** The last open column at each end. */
    public static int west() {
        return Door.FIRST * SPACING - 5;
    }

    public static int east() {
        return Door.LAST * SPACING + 5;
    }

    public static int slot(int x) {
        return Math.floorDiv(x + SPACING / 2, SPACING);
    }

    /** The middle line of the tunnel. It is straight at every door, and moves over by one block halfway to the next. */
    private static int bend(int slot) {
        int distance = Math.max(0, Math.abs(slot) - 1);
        return slot < 0 ? -distance : distance;
    }

    static int behind(int slot, boolean north) {
        return MIDDLE + bend(slot) + (north ? -HALF_WIDTH - 2 : HALF_WIDTH + 2);
    }

    /** Steps from the middle line, negative to the north. */
    public static int across(int x, int z) {
        return z - MIDDLE - bend(slot(x));
    }

    /** Whether any block belongs to the Hub in this column. Everything else is empty void. */
    public static boolean isInside(int x, int z) {
        return x >= west() - 3 && x <= east() + 3 && Math.abs(across(x, z)) <= HALF_WIDTH + 4;
    }

    public static boolean isOpen(int x, int z) {
        return x >= west() && x <= east() && Math.abs(across(x, z)) <= HALF_WIDTH;
    }

    /** Steps along x from the nearest door (negative is west), or a large number past the last one. */
    public static int doorOffset(int x) {
        int slot = slot(x);
        return slot < Door.FIRST || slot > Door.LAST ? 99 : x - slot * SPACING;
    }

    /** The door in this place, or {@link Door#SEALED}. */
    public static Door door(int x, boolean north) {
        return Door.PLACES.getOrDefault(Door.place(slot(x), north), Door.SEALED);
    }

    /** The lowest block of the ceiling, in blocks above the floor of the walkway. It slopes down to the walls. */
    public static int ceiling(int across) {
        int side = Math.abs(across);
        return side <= 5 ? 8 : side <= 7 ? 7 : 6;
    }
}
