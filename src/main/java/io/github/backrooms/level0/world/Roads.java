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
        road(Sublevel.LEVEL_5, Sublevel.LEVEL_6, List.of(Sublevel.LEVEL_4), Sublevel.CASINO, Sublevel.SCENIC_VIEWS, Sublevel.LIBRARY, Sublevel.MONASTERIES);
        road(Sublevel.SNACKROOMS, null, List.of(Sublevel.LEVEL_6), Sublevel.LEVEL_11);
        road(Sublevel.NEON_MAZE, null, List.of(Sublevel.LEVEL_6), Sublevel.LEVEL_11);
        road(Sublevel.LEVEL_6, Sublevel.LEVEL_7, List.of(Sublevel.LEVEL_5), Sublevel.SNACKROOMS, Sublevel.NEON_MAZE, Sublevel.VANTABLACK);
        road(Sublevel.VANTABLACK, null, List.of(Sublevel.LEVEL_6), Sublevel.PIERCE_THE_VEIL);
        road(Sublevel.LEVEL_7, Sublevel.LEVEL_8, List.of(Sublevel.LEVEL_6), Sublevel.EVACUATION, Sublevel.FORSAKEN_DEBRIS, Sublevel.IMPALED_OCEAN, Sublevel.HADAL_ZONE);
        road(Sublevel.IMPALED_OCEAN, null, List.of(Sublevel.LEVEL_7), Sublevel.FORSAKEN_DEBRIS);
        road(Sublevel.HADAL_ZONE, null, List.of(Sublevel.LEVEL_7), Sublevel.TARTAREAL_ZONE);
        road(Sublevel.LEVEL_8, Sublevel.LEVEL_9, List.of(Sublevel.LEVEL_7), Sublevel.DEAD_CAVERNS, Sublevel.SANCTUM);
        road(Sublevel.LEVEL_9, Sublevel.LEVEL_10, List.of(Sublevel.LEVEL_8), Sublevel.BLACK_MARKET, Sublevel.LEVEL_11);
        road(Sublevel.LEVEL_10, Sublevel.LEVEL_11, List.of(Sublevel.LEVEL_9), Sublevel.HAY_BALE_HEAVEN);
        // Nothing has to come after the city. Its ways lead to places that are worth going back to.
        road(Sublevel.LEVEL_11, null, List.of(Sublevel.LEVEL_10), Sublevel.REFUGE, Sublevel.SNACKROOMS);
    }

    /** Sub-levels lead back to where they belong, and have no ways of their own unless it says so. */
    private static void road(Sublevel level, @Nullable Sublevel main, List<Sublevel> back, Sublevel... rare) {
        ALL.put(level, new Road(main, back, List.of(rare)));
        for (Sublevel sub : rare) ALL.putIfAbsent(sub, new Road(null, List.of(level), List.of()));
    }

    static Road of(Sublevel level) {
        Road road = ALL.get(level);
        if (road == null) throw new IllegalArgumentException("Nothing leads out of " + level);
        return road;
    }

    /** Every way out of a level, for rumours. */
    public static List<Sublevel> exits(Sublevel level) {
        Road road = of(level);
        List<Sublevel> exits = new ArrayList<>(road.back);
        if (road.main != null) exits.add(road.main);
        exits.addAll(road.rare);
        return Collections.unmodifiableList(exits);
    }

    private Roads() {}
}
