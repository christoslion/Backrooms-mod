package io.github.backrooms.level0.world;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.jspecify.annotations.Nullable;

/**
 * Which cells of a level hold a doorway, an outpost or a special region. The level is divided into
 * tiles, and every kind of thing has at most one spot in each of its tiles. No Minecraft imports.
 *
 * <ul>
 * <li>MAIN: to the next level. One in every tile, always. A tile is half the exit window wide, so
 *     every square as wide as the window contains a whole tile, and with it an exit.
 * <li>RETURN: back the way people came. One in every (small) tile.
 * <li>RARE: to a sub-level, or a region. Only used if {@link Placement#exists} says so.
 * </ul>
 */
public final class Sites {
    public enum Kind { MAIN, RETURN, RARE }

    /** A null target is Level 0. Regions have a feature but lead nowhere. */
    public record Exit(Kind kind, @Nullable Sublevel target) {}

    interface Hash {
        int of(int x, int z, int salt);
    }

    interface Blocked {
        boolean test(int cx, int cz);
    }

    private static final int RETURN_TILE = 192, RARE_TILE = 320;
    private static final int TRIES = 40;
    /** How many tiles away a doorway may be and still be found. About 9000 blocks for rare ones. */
    private static final int SEARCH_RINGS = 28;
    private static final int[] NOWHERE = {};

    private final Hash hash;
    private final Placement placement;
    private final Set<Feature> features;
    private final Blocked blocked;
    private final int size;
    private final @Nullable Sublevel main;
    private final boolean hasMain;
    private final List<@Nullable Sublevel> back, rare;
    /** Doorways whose place somebody else has decided, by cell. */
    private final Map<Long, Exit> pins = new HashMap<>();
    /** Kinds of doorways that exist only as pins. */
    private final Set<Kind> pinned = EnumSet.noneOf(Kind.class);
    /** Site lookups repeat for every column of a chunk. */
    private final ConcurrentHashMap<Long, int[]> cache = new ConcurrentHashMap<>();

    Sites(Hash hash, Placement placement, Set<Feature> features, int size, Blocked blocked,
            @Nullable Sublevel main, List<@Nullable Sublevel> back, List<@Nullable Sublevel> rare) {
        this.hash = hash;
        this.placement = placement;
        this.features = features;
        this.blocked = blocked;
        this.size = size;
        this.main = main;
        this.hasMain = main != null && isOn(main);
        this.back = back.stream().filter(this::isOn).toList();
        this.rare = rare.stream().filter(this::isOn).toList();
    }

    private boolean isOn(@Nullable Sublevel target) {
        return target == null || features.contains(target.feature);
    }

    private int tileCells(int blocks) {
        return Math.max(2, blocks / size);
    }

    /** Puts a doorway into this cell. Only for constructors. */
    void pin(int cx, int cz, Kind kind, @Nullable Sublevel target) {
        pins.put(key(cx, cz), new Exit(kind, target));
    }

    /** From now on, doorways of these kinds are only where they have been pinned. Only for constructors. */
    void onlyPins(Kind... kinds) {
        pinned.addAll(List.of(kinds));
    }

    private static long key(int cx, int cz) {
        return (long) cx << 32 ^ cz & 0xFFFFFFFFL;
    }

    private int @Nullable [] nearestPin(int cx, int cz, java.util.function.Predicate<Exit> wanted) {
        int[] best = null;
        for (Map.Entry<Long, Exit> pin : pins.entrySet()) {
            if (wanted.test(pin.getValue())) best = closer(best, new int[] {(int) (pin.getKey() >> 32), (int) (long) pin.getKey()}, cx, cz);
        }
        return best;
    }

    private int mainTile() {
        // Rounded down, so that two tiles never add up to more than the window.
        return tileCells(placement.exitWindow() / 2);
    }

    /** The cell a tile's spot is in, or an empty array if everything it tried was taken. */
    private int[] spot(int tx, int tz, int cells, int margin, int salt, @Nullable Blocked extra) {
        // Packs the tile into 24 bits each, which is plenty within the world border.
        long key = (long) (tx & 0xFFFFFF) << 40 | (long) (tz & 0xFFFFFF) << 16 | salt << 8 | margin;
        int[] known = cache.get(key);
        if (known != null) return known;
        int[] found = NOWHERE;
        int room = Math.max(1, cells - margin * 2);
        for (int i = 0; i < TRIES * (extra == null ? 1 : 6); i++) {
            int cx = tx * cells + margin + hash.of(tx, tz * 1024 + i, salt) % room;
            int cz = tz * cells + margin + hash.of(tx * 1024 + i, tz, salt + 1) % room;
            if (blocked.test(cx, cz) || extra != null && extra.test(cx, cz)) continue;
            found = new int[] {cx, cz};
            break;
        }
        // The window rule is a promise. If every try was unlucky, look at each cell in turn.
        for (int i = 0; found.length == 0 && extra == null && i < cells * cells; i++) {
            int cx = tx * cells + i % cells, cz = tz * cells + i / cells;
            if (!blocked.test(cx, cz)) found = new int[] {cx, cz};
        }
        cache.put(key, found);
        return found;
    }

    private static boolean isAt(int[] spot, int cx, int cz) {
        return spot.length == 2 && spot[0] == cx && spot[1] == cz;
    }

    private boolean exists(Feature what, int tx, int tz, int cells, int salt) {
        double x = (tx + 0.5) * cells * size, z = (tz + 0.5) * cells * size;
        return placement.exists(what, tx, tz, hash.of(tx, tz, salt + 2) % 1000, Math.hypot(x, z));
    }

    /** Puts a doorway into the first free cell from here on, for places that are too small to rely on luck. */
    void promise(int cx, int cz, Sublevel target) {
        for (int i = 0; i < 200; i++) {
            int a = cx + i % 14, b = cz + i / 14;
            if (blocked.test(a, b) || at(a, b) != null) continue;
            pin(a, b, Kind.RARE, target);
            return;
        }
    }

    /** The doorway in this cell, if there is one. */
    public @Nullable Exit at(int cx, int cz) {
        if (!pins.isEmpty()) {
            Exit pin = pins.get(key(cx, cz));
            if (pin != null) return pin;
        }
        if (hasMain && !pinned.contains(Kind.MAIN)) {
            int cells = mainTile();
            if (isAt(mainSpot(Math.floorDiv(cx, cells), Math.floorDiv(cz, cells)), cx, cz)) return new Exit(Kind.MAIN, main);
        }
        if (!back.isEmpty() && !pinned.contains(Kind.RETURN)) {
            int cells = tileCells(RETURN_TILE);
            int tx = Math.floorDiv(cx, cells), tz = Math.floorDiv(cz, cells);
            if (isAt(spot(tx, tz, cells, 0, 64, null), cx, cz)) {
                return new Exit(Kind.RETURN, back.get(hash.of(tx, tz, 67) % back.size()));
            }
        }
        if (pinned.contains(Kind.RARE)) return null;
        int cells = tileCells(RARE_TILE);
        int tx = Math.floorDiv(cx, cells), tz = Math.floorDiv(cz, cells);
        for (int i = 0; i < rare.size(); i++) {
            Sublevel target = rare.get(i);
            int salt = 70 + i * 4;
            if (isAt(spot(tx, tz, cells, 0, salt, null), cx, cz) && target != null && exists(target.feature, tx, tz, cells, salt)) {
                return new Exit(Kind.RARE, target);
            }
        }
        return null;
    }

    private int[] mainSpot(int tx, int tz) {
        return spot(tx, tz, mainTile(), 0, 60, null);
    }

    /** The closest main exit, as a cell. Null if there is no next level. */
    public int @Nullable [] nearestMain(int cx, int cz) {
        int[] pin = nearestPin(cx, cz, exit -> exit.kind == Kind.MAIN);
        return pin != null || !hasMain || pinned.contains(Kind.MAIN) ? pin : nearest(cx, cz, mainTile(), this::mainSpot);
    }

    /** The closest way back. Falls back to a main exit, and then to the cell itself. */
    public int[] nearestReturn(int cx, int cz) {
        int cells = tileCells(RETURN_TILE);
        int[] found = nearestPin(cx, cz, exit -> exit.kind == Kind.RETURN);
        if (found == null && !back.isEmpty() && !pinned.contains(Kind.RETURN)) {
            found = nearest(cx, cz, cells, (tx, tz) -> {
                int[] spot = spot(tx, tz, cells, 0, 64, null);
                Exit exit = spot.length == 0 ? null : at(spot[0], spot[1]);
                return exit != null && exit.kind == Kind.RETURN ? spot : NOWHERE;
            });
        }
        if (found == null) found = nearestMain(cx, cz);
        return found == null ? new int[] {cx, cz} : found;
    }

    /**
     * The closest doorway to one level, of whatever kind, or null if there is none for a long way. Looking
     * settles nothing about the tiles it passes over, only about the one it returns.
     */
    public int @Nullable [] nearest(@Nullable Sublevel target, int cx, int cz) {
        int[] best = nearestPin(cx, cz, exit -> exit.target == target);
        if (hasMain && main == target) best = closer(best, nearestMain(cx, cz), cx, cz);
        if (back.contains(target) && !pinned.contains(Kind.RETURN)) {
            int cells = tileCells(RETURN_TILE);
            best = closer(best, search(cx, cz, cells, (tx, tz) -> {
                int[] spot = spot(tx, tz, cells, 0, 64, null);
                Exit exit = spot.length == 0 ? null : at(spot[0], spot[1]);
                return exit != null && exit.kind == Kind.RETURN && exit.target == target ? spot : NOWHERE;
            }), cx, cz);
        }
        int index = target == null || pinned.contains(Kind.RARE) ? -1 : rare.indexOf(target);
        if (index >= 0) {
            int cells = tileCells(RARE_TILE), salt = 70 + index * 4;
            best = closer(best, search(cx, cz, cells, (tx, tz) -> {
                int[] spot = spot(tx, tz, cells, 0, salt, null);
                double x = (tx + 0.5) * cells * size, z = (tz + 0.5) * cells * size;
                boolean there = spot.length == 2 && !isTaken(spot, index) && placement.wouldExist(target.feature, tx, tz, hash.of(tx, tz, salt + 2) % 1000, Math.hypot(x, z));
                return there ? spot : NOWHERE;
            }), cx, cz);
            // Now it is a promise. Another doorway in the same cell would have come first.
            if (best != null) {
                Exit exit = at(best[0], best[1]);
                if (exit == null || exit.target != target) best = null;
            }
        }
        return best;
    }

    /** Blocks to the closest way to a sub-level, if it is at most this far away. Settles nothing. */
    int nearestRare(int x, int z, int reach) {
        int best = reach * 4, cells = reach / size + 1, cx = Math.floorDiv(x, size), cz = Math.floorDiv(z, size);
        for (int a = -cells; a <= cells; a++) {
            for (int b = -cells; b <= cells; b++) {
                Exit exit = at(cx + a, cz + b);
                if (exit != null && exit.kind == Kind.RARE) best = Math.min(best, (int) Math.hypot((cx + a + 0.5) * size - x, (cz + b + 0.5) * size - z));
            }
        }
        return best;
    }

    List<@Nullable Sublevel> rareTargets() {
        return rare;
    }

    /** Whether another doorway comes first in the same cell. */
    private boolean isTaken(int[] spot, int index) {
        int cells = mainTile();
        if (hasMain && isAt(mainSpot(Math.floorDiv(spot[0], cells), Math.floorDiv(spot[1], cells)), spot[0], spot[1])) return true;
        cells = tileCells(RETURN_TILE);
        if (!back.isEmpty() && isAt(spot(Math.floorDiv(spot[0], cells), Math.floorDiv(spot[1], cells), cells, 0, 64, null), spot[0], spot[1])) return true;
        cells = tileCells(RARE_TILE);
        for (int i = 0; i < index; i++) {
            if (isAt(spot(Math.floorDiv(spot[0], cells), Math.floorDiv(spot[1], cells), cells, 0, 70 + i * 4, null), spot[0], spot[1])) return true;
        }
        return false;
    }

    private static int @Nullable [] closer(int @Nullable [] a, int @Nullable [] b, int cx, int cz) {
        return a == null ? b : b == null || distance(a, cx, cz) <= distance(b, cx, cz) ? a : b;
    }

    /** Tile by tile, outwards. One ring more than necessary, because tiles are squares and distances are not. */
    private static int @Nullable [] search(int cx, int cz, int cells, Spots spots) {
        int tx = Math.floorDiv(cx, cells), tz = Math.floorDiv(cz, cells), last = SEARCH_RINGS;
        int[] best = null;
        for (int ring = 0; ring <= last; ring++) {
            for (int dx = -ring; dx <= ring; dx++) {
                for (int dz = -ring; dz <= ring; dz += Math.abs(dx) == ring ? 1 : ring * 2) {
                    int[] spot = spots.get(tx + dx, tz + dz);
                    if (spot.length == 2) best = closer(best, spot, cx, cz);
                }
            }
            if (best != null && last == SEARCH_RINGS) last = Math.min(SEARCH_RINGS, ring + ring / 2 + 1);
        }
        return best;
    }

    private interface Spots {
        int[] get(int tx, int tz);
    }

    private static int @Nullable [] nearest(int cx, int cz, int cells, Spots spots) {
        int[] best = null;
        int tx = Math.floorDiv(cx, cells), tz = Math.floorDiv(cz, cells);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int[] spot = spots.get(tx + dx, tz + dz);
                if (spot.length == 2 && (best == null || distance(spot, cx, cz) < distance(best, cx, cz))) best = spot;
            }
        }
        return best;
    }

    private static long distance(int[] spot, int cx, int cz) {
        long dx = spot[0] - cx, dz = spot[1] - cz;
        return dx * dx + dz * dz;
    }

    /**
     * A region that covers several cells around its spot, or null. Regions follow the same rules as
     * doorways to sub-levels.
     */
    public int @Nullable [] region(Feature what, int cx, int cz, int tileBlocks, int margin, int salt) {
        if (!features.contains(what)) return null;
        int cells = Math.max(margin * 2 + 1, tileBlocks / size);
        int tx = Math.floorDiv(cx, cells), tz = Math.floorDiv(cz, cells);
        int[] spot = spot(tx, tz, cells, margin, salt, (x, z) -> false);
        return spot.length == 2 && exists(what, tx, tz, cells, salt) ? spot : null;
    }

    /** The middle of the closest region, or null. Like {@link #nearest}, it only settles what it returns. */
    int @Nullable [] nearestRegion(Feature what, int cx, int cz, int tileBlocks, int margin, int salt) {
        if (!features.contains(what)) return null;
        int cells = Math.max(margin * 2 + 1, tileBlocks / size);
        int[] best = search(cx, cz, cells, (tx, tz) -> {
            double x = (tx + 0.5) * cells * size, z = (tz + 0.5) * cells * size;
            boolean there = placement.wouldExist(what, tx, tz, hash.of(tx, tz, salt + 2) % 1000, Math.hypot(x, z));
            return there ? spot(tx, tz, cells, margin, salt, (a, b) -> false) : NOWHERE;
        });
        return best == null ? null : region(what, best[0], best[1], tileBlocks, margin, salt);
    }

    /** Where the seed would like an outpost to be: in a ring around the origin. The two of Level 1 face each other. */
    static int[] suggest(Hash hash, Outpost outpost, int size) {
        double angle = hash.of(outpost.level.salt, 1, 90) % 3600 / 1800.0 * Math.PI + (outpost == Outpost.TRADERS_VAULT ? Math.PI : 0.0);
        int distance = Placement.OUTPOST_MIN + hash.of(outpost.ordinal(), 2, 91) % (Placement.OUTPOST_MAX - Placement.OUTPOST_MIN);
        return new int[] {Math.floorDiv((int) (Math.cos(angle) * distance), size), Math.floorDiv((int) (Math.sin(angle) * distance), size)};
    }
}
