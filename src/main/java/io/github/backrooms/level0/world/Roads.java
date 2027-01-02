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
        road(Sublevel.LEVEL_5, null, List.of(Sublevel.LEVEL_4), Sublevel.CASINO, Sublevel.SCENIC_VIEWS, Sublevel.LIBRARY, Sublevel.MONASTERIES);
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
