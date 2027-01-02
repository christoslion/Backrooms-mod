package io.github.backrooms.level0.player;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.backrooms.level0.world.Feature;
import org.jspecify.annotations.Nullable;

/**
 * The two acts of the story, and which of them each place belongs to. Nobody keeps a list: Levels 0 to 4 are Act 1, every later
 * level with a number of its own is Act 2, and everything else belongs to whichever of those it is fewer doorways away from.
 * If that is a tie, it goes with the place that leads to it first. The doorways are those in {@link Connections}, so a new level only has to
 * be connected. {@link #TAGGED} is for places that do not care about any of this. No Minecraft imports.
 */
public enum Act {
    /** The Threshold &amp; Foundation. */
    ONE(1),
    /** The Deep Sandbox &amp; Iconic Shifts. */
    TWO(2);

    /** Places between the acts, put into one of them by hand. */
    private static final Map<Feature, Act> TAGGED = Map.of(
            // Can be reached from anywhere, and connects nothing.
            Feature.KITTYS_HOUSE, TWO,
            // Only by dying.
            Feature.LEVEL_RUN, TWO);

    private static final Pattern WHOLE_LEVEL = Pattern.compile("level_(\\d+)");

    private static final class Resolved {
        static final Map<Feature, Act> ACTS = resolve();
    }

    public final int number;

    Act(int number) {
        this.number = number;
    }

    public static Act of(Feature place) {
        return Resolved.ACTS.get(place);
    }

    /** The place that leads here first, or null for Level 0 and for places without a doorway. */
    public static @Nullable Feature parent(Feature place) {
        if (place == Feature.LEVEL_0) return null;
        for (Connections.Way way : Connections.ALL) if (way.to() == place && way.from() != place && way.from() != Feature.HUB) return way.from();
        return null;
    }

    /** Null if the place is not one of the numbered levels that everything else is measured from. */
    static @Nullable Act anchor(Feature place) {
        Matcher number = WHOLE_LEVEL.matcher(place.id);
        if (TAGGED.containsKey(place) || !number.matches()) return null;
        return Integer.parseInt(number.group(1)) <= 4 ? ONE : TWO;
    }

    private static Map<Feature, Act> resolve() {
        Map<Feature, Act> acts = new EnumMap<>(Feature.class);
        acts.putAll(TAGGED);
        for (Feature place : Feature.values()) if (anchor(place) != null) acts.put(place, anchor(place));
        Map<Feature, Integer> one = distances(ONE), two = distances(TWO);
        for (Feature place : Feature.values()) {
            if (acts.containsKey(place)) continue;
            int a = one.getOrDefault(place, 99), b = two.getOrDefault(place, 99);
            if (a != b) acts.put(place, a < b ? ONE : TWO);
        }
        // What is left is exactly in the middle.
        for (Feature place : Feature.values()) {
            Feature parent = place;
            for (int i = 0; i < 20 && parent != null && !acts.containsKey(parent); i++) parent = parent(parent);
            acts.putIfAbsent(place, parent == null ? ONE : acts.getOrDefault(parent, ONE));
        }
        return acts;
    }

    /** Doorways between each place and the closest numbered level of an act, whichever way they lead. */
    private static Map<Feature, Integer> distances(Act act) {
        Map<Feature, Integer> found = new HashMap<>();
        Deque<Feature> next = new ArrayDeque<>();
        for (Feature place : Feature.values()) {
            if (anchor(place) != act) continue;
            found.put(place, 0);
            next.add(place);
        }
        while (!next.isEmpty()) {
            Feature here = next.remove();
            for (Connections.Way way : Connections.ALL) {
                // The Hub leads everywhere, so it says nothing about where a place belongs.
                if (way.from() == Feature.HUB) continue;
                Feature there = way.from() == here ? way.to() : way.to() == here ? way.from() : null;
                // Nobody gets from one place to another through a level that has an act of its own.
                if (there == null || found.containsKey(there) || anchor(there) != null || TAGGED.containsKey(there)) continue;
                found.put(there, found.get(here) + 1);
                next.add(there);
            }
        }
        return found;
    }

    /** All of its places, in the order of the journal. */
    public List<Feature> places() {
        return Resolved.ACTS.entrySet().stream().filter(entry -> entry.getValue() == this).map(Map.Entry::getKey).toList();
    }
}
