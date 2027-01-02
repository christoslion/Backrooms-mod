package io.github.backrooms.level0.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

/** How the levels of Act 2 are connected: this is the one place to edit to move a doorway. No Minecraft imports. */
public final class Roads {
    /**
     * @param main what the one sure way on leads to, or null
     * @param back where people came from
     * @param rare ways that are hard to find
     */
    record Road(@Nullable Sublevel main, List<Sublevel> back, List<Sublevel> rare) {}

    private static final Map<Sublevel, Road> ALL = new EnumMap<>(Sublevel.class);

    static {
        // Hidden in the ruins of Level 5.5 and in the city. Nothing leads back from there but the way down, which ends in the city for now.
        ALL.put(Sublevel.MONASTERIES, new Road(null, List.of(Sublevel.LEVEL_5), List.of(Sublevel.GREY_JUNGLE)));
        ALL.put(Sublevel.GREY_JUNGLE, new Road(null, List.of(Sublevel.LEVEL_11), List.of()));
        road(Sublevel.LEVEL_5, Sublevel.LEVEL_6, List.of(Sublevel.LEVEL_4), Sublevel.CASINO, Sublevel.SCENIC_VIEWS, Sublevel.LIBRARY, Sublevel.MONASTERIES,
                Sublevel.LEVEL_FUN, Sublevel.CRIMSON_FOREST);
        road(Sublevel.SNACKROOMS, null, List.of(Sublevel.LEVEL_6), Sublevel.LEVEL_11, Sublevel.LEVEL_FUN);
        road(Sublevel.NEON_MAZE, null, List.of(Sublevel.LEVEL_6), Sublevel.LEVEL_11);
        road(Sublevel.LEVEL_6, Sublevel.LEVEL_7, List.of(Sublevel.LEVEL_5), Sublevel.SNACKROOMS, Sublevel.NEON_MAZE, Sublevel.VANTABLACK);
        road(Sublevel.VANTABLACK, null, List.of(Sublevel.LEVEL_6), Sublevel.PIERCE_THE_VEIL);
        road(Sublevel.LEVEL_7, Sublevel.LEVEL_8, List.of(Sublevel.LEVEL_6), Sublevel.EVACUATION, Sublevel.FORSAKEN_DEBRIS, Sublevel.HADAL_ZONE, Sublevel.SUBLIMITY);
        road(Sublevel.IMPALED_OCEAN, null, List.of(Sublevel.LEVEL_7), Sublevel.FORSAKEN_DEBRIS);
        road(Sublevel.HADAL_ZONE, null, List.of(Sublevel.LEVEL_7), Sublevel.TARTAREAL_ZONE);
        road(Sublevel.LEVEL_8, Sublevel.LEVEL_9, List.of(Sublevel.LEVEL_7));
        road(Sublevel.LEVEL_9, Sublevel.LEVEL_10, List.of(Sublevel.LEVEL_8), Sublevel.LEVEL_11);
        // The city is at the end of the road.
        road(Sublevel.LEVEL_10, null, List.of(Sublevel.LEVEL_9), Sublevel.CRIMSON_FOREST);
        // Nothing has to come after the city. Its ways lead to places that are worth going back to.
        road(Sublevel.LEVEL_11, null, List.of(Sublevel.LEVEL_10), Sublevel.SNACKROOMS, Sublevel.SUBLIMITY, Sublevel.GREY_JUNGLE);
        road(Sublevel.REFUGE, null, List.of(Sublevel.LEVEL_11));
        ALL.put(Sublevel.SUBLIMITY, new Road(null, List.of(Sublevel.LEVEL_11), List.of(Sublevel.LEVEL_7)));
        // Easy to get into. There is one way out, and nobody says where it is.
        ALL.put(Sublevel.LEVEL_FUN, new Road(null, List.of(), List.of(Sublevel.SUBLIMITY)));
        ALL.put(Sublevel.CRIMSON_FOREST, new Road(null, List.of(Sublevel.LEVEL_10, Sublevel.LEVEL_5), List.of()));
        // For the door at the other end of it. No way leads there, and where that one goes depends on who comes through. See Run.
        ALL.put(Sublevel.LEVEL_RUN, new Road(null, List.of(), List.of(Sublevel.SNACKROOMS)));
        // No doorway leads there, and none out. See Detour.
        ALL.put(Sublevel.KITTYS_HOUSE, new Road(null, List.of(), List.of()));
        for (Sublevel level : Sublevel.values()) if (level.host() != null) ALL.putIfAbsent(level, new Road(null, List.of(level.host()), List.of()));
    }

    /** Sub-levels lead back to where they belong, and have no ways of their own unless it says so. */
    private static void road(Sublevel level, @Nullable Sublevel main, List<Sublevel> back, Sublevel... rare) {
        ALL.put(level, new Road(main, back, List.of(rare)));
        for (Sublevel sub : rare) ALL.putIfAbsent(sub, new Road(null, List.of(level), List.of()));
    }

    /** The doorways of a level that lies inside another one. Nobody needs one to get out. */
    static Road inside(Sublevel level) {
        return new Road(null, List.of(), level == Sublevel.LEVEL_11 ? List.of(Sublevel.SNACKROOMS, Sublevel.SUBLIMITY, Sublevel.GREY_JUNGLE) : List.of());
    }

    /** What lies inside a level, without what lies inside of that. */
    public static List<Sublevel> zones(Sublevel level) {
        return switch (level) {
            case LEVEL_7 -> List.of(Sublevel.IMPALED_OCEAN);
            case LEVEL_8 -> List.of(Sublevel.DEAD_CAVERNS, Sublevel.SANCTUM);
            case LEVEL_9 -> List.of(Sublevel.BLACK_MARKET);
            case LEVEL_10 -> List.of(Sublevel.LEVEL_11, Sublevel.HAY_BALE_HEAVEN);
            case LEVEL_11 -> List.of(Sublevel.REFUGE);
            default -> List.of();
        };
    }

    static Road of(Sublevel level) {
        Road road = ALL.get(level);
        if (road == null) throw new IllegalArgumentException("Nothing leads out of " + level);
        return road;
    }

    /** Every way out of a level, for rumours. That includes simply walking into what lies inside it. */
    public static List<Sublevel> exits(Sublevel level) {
        if (level == Sublevel.LEVEL_RUN) return List.of();
        Road road = of(level);
        List<Sublevel> exits = new ArrayList<>(road.back);
        if (road.main != null) exits.add(road.main);
        exits.addAll(road.rare);
        exits.addAll(zones(level));
        return Collections.unmodifiableList(exits);
    }

    private Roads() {}
}
