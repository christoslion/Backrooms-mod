package io.github.backrooms.level0.world;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;

/**
 * Level 1: a parking garage with {@link #FLOORS} floors and no outer wall. No Minecraft imports.
 *
 * It is made of modules of {@link #MODULE} by {@link #MODULE} blocks. In each, three aisles run east
 * to west (z 5..10 of every 16) and one lane runs north to south (x 20..27). Nothing solid is ever
 * built on those, so every floor is connected. Stalls lie between the aisles. Each module has a ramp
 * up from every second floor, and its neighbours from the others, so the floors are connected too.
 */
public final class GarageLayout {
    public static final int MODULE = 48;
    /** Blocks from one floor to the next. */
    public static final int STOREY = 6;
    public static final int LOWEST = -2, HIGHEST = 2;
    public static final int FLOORS = HIGHEST - LOWEST + 1;

    private static final int LANE_FROM = 20, LANE_TO = 27;
    /** The ramp climbs northwards from z = RAMP_LOW to z = RAMP_HIGH, a quarter of a block at a time. */
    static final int RAMP_WEST = 31, RAMP_EAST = 38, RAMP_LOW = 35, RAMP_HIGH = 12;
    /** The doorway of a stair core, which opens to the west. */
    static final int CORE_X = 42, CORE_Z = 44;

    public enum Spot {
        FLOOR(true), PUDDLE(true), PLANT(true), BUMP(true), THRESHOLD(true), RAMP(true),
        WALL(false), PILLAR(false), FRAME(false), RAMP_SIDE(false), RAIL_X(false), RAIL_Z(false), HOLE(false), SHAFT(false),
        CAR(false), CRATE(false), CART(false), BOLLARD(false), RUIN(false), REBAR(false),
        TILE_FLOOR(true), TILE_WALL(false), TILE_LOCKER(false), TILE_SINK(false), TILE_DRAIN(true);

        public final boolean walkable;

        Spot(boolean walkable) {
            this.walkable = walkable;
        }
    }

    /** What is painted on the floor. Arrows point along +x (EAST), -x, +z or -z. */
    public enum Paint { NONE, STALL_LINE, ARROW_EAST, ARROW_WEST, ARROW_NORTH, ARROW_SOUTH, TWO_WAY_X, TWO_WAY_Z }

    /** One block of a parked car: 0..1 across, 0..3 from the front to the back. */
    public record CarPart(int model, int across, int along, boolean frontSouth) {}

    private final Sites.Hash hash;
    private final Set<Feature> features;
    /** The gardens come first, because the doorways have to avoid them. */
    private final Sites gardens, sites;
    private final int[] alpha, vault;

    GarageLayout(Level0Layout maze, Set<Feature> features, Placement placement) {
        this.hash = (x, z, salt) -> maze.hash(x, z, 400 + salt);
        this.features = features;
        this.alpha = placement.outpost(Outpost.BASE_ALPHA, Sites.suggest(hash, Outpost.BASE_ALPHA, MODULE));
        this.vault = placement.outpost(Outpost.TRADERS_VAULT, Sites.suggest(hash, Outpost.TRADERS_VAULT, MODULE));
        this.gardens = new Sites(hash, placement, features, MODULE, (mx, mz) -> false, null, List.of(), List.of());
        this.sites = new Sites(hash, placement, features, MODULE, (mx, mz) -> outpost(mx, mz) != null || isGarden(mx, mz),
                Sublevel.LEVEL_2, Arrays.asList((Sublevel) null), List.of(Sublevel.CORRIDOR, Sublevel.MALIGNANCE, Sublevel.INVERTED));
    }

    private static final int GARDEN_TILE = 640;

    public Sites sites() {
        return sites;
    }

    int percent(int x, int z, int salt) {
        return hash.of(x, z, salt) % 100;
    }

    boolean hasOutpost(Outpost outpost) {
        return outpost.level == Sublevel.LEVEL_1 && features.contains(outpost.feature);
    }

    int[] outpostModule(Outpost outpost) {
        return outpost == Outpost.BASE_ALPHA ? alpha : vault;
    }

    public @Nullable Outpost outpost(int mx, int mz) {
        if (mx == alpha[0] && mz == alpha[1] && features.contains(Feature.BASE_ALPHA)) return Outpost.BASE_ALPHA;
        if (mx == vault[0] && mz == vault[1] && features.contains(Feature.TRADERS_VAULT)) return Outpost.TRADERS_VAULT;
        return null;
    }

    /** Level 1.2: a few modules where the floors above have gone and the ground floor is a meadow. */
    public boolean isGarden(int mx, int mz) {
        if (mx == alpha[0] && mz == alpha[1] || mx == vault[0] && mz == vault[1]) return false;
        int[] centre = gardens.region(Feature.CONCRETE_GARDEN, mx, mz, GARDEN_TILE, 1, 50);
        if (centre == null) return false;
        int dx = Math.abs(mx - centre[0]), dz = Math.abs(mz - centre[1]);
        return dx + dz == 0 || dx <= 1 && dz <= 1 && percent(mx, mz, 3) < 60;
    }

    /** The module in the middle of the closest garden, or null. */
    int @Nullable [] nearestGarden(int mx, int mz) {
        return gardens.nearestRegion(Feature.CONCRETE_GARDEN, mx, mz, GARDEN_TILE, 1, 50);
    }

    /** How a floor is called on its signs: a letter for the area and a number that counts down from the top. */
    public char sector(int x, int z) {
        return (char) ('A' + percent(Math.floorDiv(x, MODULE * 2), Math.floorDiv(z, MODULE * 2), 4) % 4);
    }

    public int level(int floor) {
        return HIGHEST - floor + 1;
    }

    /** Whether this module has a ramp from this floor to the one above. */
    boolean hasRamp(int mx, int mz, int floor) {
        if (floor < LOWEST || floor >= HIGHEST || Math.floorMod(mx + mz + floor, 2) != 0) return false;
        boolean reserved = outpost(mx, mz) != null || isGarden(mx, mz);
        return !reserved || floor + 1 < 0;
    }

    /** The floor a module's doorway is on. Sub-levels hide further down. */
    public int exitFloor(int mx, int mz) {
        Sites.Exit exit = sites.at(mx, mz);
        return exit == null || exit.kind() != Sites.Kind.RARE ? 0 : -1 - hash.of(mx, mz, 5) % 2;
    }

    private static boolean isAisle(int lz) {
        return lz % 16 >= 5 && lz % 16 <= 10;
    }

    private static boolean isLane(int lx) {
        return lx >= LANE_FROM && lx <= LANE_TO;
    }

    public Spot spot(int x, int floor, int z) {
        int mx = Math.floorDiv(x, MODULE), mz = Math.floorDiv(z, MODULE), lx = Math.floorMod(x, MODULE), lz = Math.floorMod(z, MODULE);
        if (floor >= 0 && isGarden(mx, mz)) return garden(x, z, mx, mz, lx, lz, floor);
        boolean clear = isAisle(lz) || isLane(lx);

        // Ramps cut through everything else: the one going up, and the hole above the one from below.
        boolean inRamp = lx >= RAMP_WEST && lx <= RAMP_EAST && lz >= RAMP_HIGH && lz <= RAMP_LOW;
        if (hasRamp(mx, mz, floor) && inRamp) return lx == RAMP_WEST || lx == RAMP_EAST ? Spot.RAMP_SIDE : Spot.RAMP;
        if (hasRamp(mx, mz, floor - 1)) {
            if (inRamp) return lx == RAMP_WEST || lx == RAMP_EAST ? Spot.RAIL_Z : Spot.HOLE;
            if (lz == RAMP_LOW + 1 && lx >= RAMP_WEST && lx <= RAMP_EAST) return Spot.RAIL_X;
        }
        Outpost outpost = floor == 0 ? outpost(mx, mz) : null;
        if (outpost != null) return OutpostPlan.isWalkable(outpost, lx, lz) ? Spot.FLOOR : Spot.WALL;

        Spot wing = wing(mx, mz, lx, lz, x, z, floor);
        if (wing != null) return wing;
        int roll = percent(x, z + floor * 7919, 6);
        if (clear) {
            if (isAisle(lz) && lx == 18 && percent(mx * 3 + lz / 16, mz * 8 + floor, 7) < 25) return Spot.BUMP;
            return isWet(x, z, floor) ? Spot.PUDDLE : Spot.FLOOR;
        }
        if (sites.at(mx, mz) != null && exitFloor(mx, mz) == floor && lx >= CORE_X - 2 && lz >= CORE_Z - 1) {
            if (lx == CORE_X && lz == CORE_Z) return Spot.THRESHOLD;
            return lx >= CORE_X && lx <= CORE_X + 4 && lz <= CORE_Z + 1 ? Spot.FRAME : Spot.FLOOR;
        }
        int row = lz % 16;
        boolean nearRamp = lx >= RAMP_WEST - 2 && lx <= RAMP_EAST + 1;
        if (lx == 0) return percent(mx * 8 + lz / 16, mz * 8 + floor, 8) < 45 ? Spot.WALL : row == 4 || row == 11 ? Spot.PILLAR : Spot.FLOOR;
        if (row == 0) {
            boolean solid = percent(x >> 3, z * 8 + floor, 9) < (lz == 0 ? 50 : 20);
            return solid && !nearRamp ? lz == 0 ? Spot.WALL : Spot.RAIL_X : Spot.FLOOR;
        }
        if (nearRamp) return Spot.FLOOR;
        if ((row == 4 || row == 11) && lx % 8 == 0) return Spot.PILLAR;
        if ((row == 4 || row == 11) && (lx == LANE_FROM - 1 || lx == LANE_TO + 1)) return Spot.BOLLARD;
        if (car(x, floor, z) != null) return Spot.CAR;
        if (row == 15 && roll < 2) return Spot.REBAR;
        int stall = percent(x >> 2, (z >> 3) * 8 + floor, 10);
        if (stall >= 90 && lx % 4 >= 1 && lx % 4 <= 2 && row != 4 && row != 11) return stall < 94 ? roll < 55 ? Spot.CRATE : Spot.FLOOR : stall < 97 && roll < 22 ? Spot.CART : Spot.FLOOR;
        return isWet(x, z, floor) ? Spot.PUDDLE : Spot.FLOOR;
    }

    /**
     * Rare: a maintenance wing between two aisles, tiled in white, with a corridor that doubles back twice.
     * Somebody kept this part clean. Entered from one aisle and left to the other.
     */
    private @Nullable Spot wing(int mx, int mz, int lx, int lz, int x, int z, int floor) {
        int z0 = percent(mx, mz * 8 + floor, 20) % 2 == 0 ? 11 : 27;
        if (lx < 1 || lx > 18 || lz < z0 || lz > z0 + 9 || percent(mx, mz * 8 + floor, 19) >= 11) return null;
        boolean flipped = percent(mx, mz * 8 + floor, 21) < 50;
        int a = flipped ? 18 - lx : lx - 1, b = lz - z0;
        boolean south = b == 9 && (a == 2 || a == 3), north = b == 0 && (a == 14 || a == 15);
        if (south || north) return Spot.TILE_FLOOR;
        if (a == 0 || b == 0 || a == 17 || b == 9) return Spot.TILE_WALL;
        if (b == 3 && a < 13 || b == 6 && a > 4) return Spot.TILE_WALL;
        // Alcoves off the corridor: showers above, a locker row below.
        if (b <= 2 && a < 12 && a % 4 == 0 && b == 1) return Spot.TILE_WALL;
        int roll = percent(x, z * 8 + floor, 22);
        if (b == 1 && a < 12 && roll < 60) return a % 4 == 2 ? Spot.TILE_DRAIN : Spot.TILE_FLOOR;
        if (b == 4 && a > 1 && a < 12 && roll < 45) return Spot.TILE_SINK;
        if (b == 7 && a > 6 && a < 16 && roll < 50) return Spot.TILE_LOCKER;
        return Spot.TILE_FLOOR;
    }

    public boolean isWing(int x, int floor, int z) {
        return wing(Math.floorDiv(x, MODULE), Math.floorDiv(z, MODULE), Math.floorMod(x, MODULE), Math.floorMod(z, MODULE), x, z, floor) != null
                && spot(x, floor, z).name().startsWith("TILE");
    }

    /** Whether anything can hang from above: where a ramp comes up or the floors are gone, there is no ceiling. */
    boolean hasCeiling(int x, int floor, int z) {
        if (floor == HIGHEST) return true;
        Spot above = spot(x, floor + 1, z);
        return above != Spot.HOLE && above != Spot.SHAFT;
    }

    private boolean isWet(int x, int z, int floor) {
        // Water collects at the bottom.
        int amount = floor < 0 ? 20 : 10;
        return percent(x >> 2, (z >> 2) * 8 + floor, 11) < amount && percent(x, z, 12) < 70;
    }

    /** Dry ground that the water has reached all the same. */
    public boolean isDamp(int x, int z, int floor) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (isWet(x + dx, z + dz, floor) && (dx == 0 || dz == 0 || percent(x, z, 13) < 55)) return true;
            }
        }
        return false;
    }

    /** The part of a parked car in this column. Only meaningful where nothing else is in the way. */
    public @Nullable CarPart car(int x, int floor, int z) {
        int lx = Math.floorMod(x, MODULE), lz = Math.floorMod(z, MODULE), row = lz % 16;
        boolean stalls = lx < LANE_FROM - 1 || lx >= 44;
        boolean north = row >= 1 && row <= 4, south = row >= 11 && row <= 14;
        int across = lx % 4 - 1;
        if (!stalls || across < 0 || across > 1 || !north && !south) return null;
        int mx = Math.floorDiv(x, MODULE), mz = Math.floorDiv(z, MODULE);
        if (lx >= 40 && lz >= CORE_Z - 1 && sites.at(mx, mz) != null) return null;
        int stall = percent(x >> 2, (z >> 3) * 8 + floor, 10);
        if (stall >= 30) return null;
        // Everybody parked with the front towards the aisle, except for a few.
        boolean frontSouth = north != (stall % 7 == 0);
        int step = north ? 4 - row : row - 11;
        int along = stall % 7 == 0 ? 3 - step : step;
        return new CarPart(stall % 3, across, along, frontSouth);
    }

    public Paint paint(int x, int floor, int z) {
        int lx = Math.floorMod(x, MODULE), lz = Math.floorMod(z, MODULE), row = lz % 16;
        boolean stalls = lx < LANE_FROM || lx >= 40;
        if (stalls && lx % 4 == 0 && (row >= 1 && row <= 4 || row >= 11 && row <= 14)) return Paint.STALL_LINE;
        if (isLane(lx)) return lx == 23 && row == 15 ? Paint.TWO_WAY_Z : Paint.NONE;
        if (row == 7 && (lx == 10 || lx == 42)) {
            // Each aisle is one-way, unless its sign has been painted over.
            int rule = percent(lz / 16, Math.floorDiv(z, MODULE) * 8 + floor, 13);
            return rule < 40 ? Paint.ARROW_EAST : rule < 80 ? Paint.ARROW_WEST : Paint.TWO_WAY_X;
        }
        return Paint.NONE;
    }

    /** Near a main exit, worn arrows lead along the lane and the aisle to it. */
    public @Nullable Paint trail(int x, int floor, int z) {
        int lx = Math.floorMod(x, MODULE), lz = Math.floorMod(z, MODULE);
        boolean onLane = lx == 25 && lz % 16 == 2, onAisle = lz % 16 == 9 && (lx == 6 || lx == 14 || lx == 30);
        if (floor != 0 || !onLane && !onAisle) return null;
        int[] exit = sites.nearestMain(Math.floorDiv(x, MODULE), Math.floorDiv(z, MODULE));
        if (exit == null) return null;
        int dx = exit[0] * MODULE + CORE_X - x, dz = exit[1] * MODULE + 40 - z;
        if (Math.abs(dx) + Math.abs(dz) > 64 || percent(x, z, 14) >= 75) return null;
        if (onLane) return dz > 0 ? Paint.ARROW_SOUTH : Paint.ARROW_NORTH;
        return dx > 0 ? Paint.ARROW_EAST : Paint.ARROW_WEST;
    }

    /** The same for the outposts, from further away and in blue: an index into {@link LevelLayout#SIDES}, or -1. */
    public int outpostTrail(int x, int floor, int z) {
        int lx = Math.floorMod(x, MODULE), lz = Math.floorMod(z, MODULE);
        boolean onLane = lx == 22 && lz % 16 == 13, onAisle = lz % 16 == 6 && (lx == 4 || lx == 12 || lx == 40);
        if (floor != 0 || !onLane && !onAisle) return -1;
        for (Outpost outpost : List.of(Outpost.BASE_ALPHA, Outpost.TRADERS_VAULT)) {
            if (!hasOutpost(outpost)) continue;
            int[] module = outpostModule(outpost);
            int dx = module[0] * MODULE + MODULE / 2 - x, dz = module[1] * MODULE + MODULE / 2 - z;
            if (Math.hypot(dx, dz) > Placement.OUTPOST_ARROWS) continue;
            // Follow the aisle until the lane is in line with it, and the other way round.
            if (onLane) return Math.abs(dz) < MODULE / 2 ? -1 : dz > 0 ? 2 : 0;
            return Math.abs(dx) < MODULE / 2 ? -1 : dx > 0 ? 1 : 3;
        }
        return -1;
    }

    public boolean isLight(int x, int floor, int z) {
        int lx = Math.floorMod(x, MODULE), lz = Math.floorMod(z, MODULE);
        int mx = Math.floorDiv(x, MODULE), mz = Math.floorDiv(z, MODULE);
        if (!hasCeiling(x, floor, z)) return false;
        if (isWing(x, floor, z)) return lx % 4 == 2 && (lz % 16 == 12 || lz % 16 == 15);
        boolean row = lx == 8 || lx == 24 || lx == 41, between = lx == 16 || lx == 33;
        if (lz % 16 != 7 || !row && !between) return false;
        if (exitFloor(mx, mz) == floor && sites.at(mx, mz) != null && lx == 41) return true;
        // The further down, the fewer still work.
        int chance = switch (floor) {
            case -2 -> 25;
            case -1 -> 45;
            case 0 -> 75;
            default -> 60;
        };
        return percent(x, z * 8 + floor, 15) < (between ? chance - 20 : chance);
    }

    private Spot garden(int x, int z, int mx, int mz, int lx, int lz, int floor) {
        if (floor > 0) {
            // A ledge with a railing where the upper floors break off.
            boolean edgeX = lx == 0 && !isGarden(mx - 1, mz) || lx == MODULE - 1 && !isGarden(mx + 1, mz);
            boolean edgeZ = lz == 0 && !isGarden(mx, mz - 1) || lz == MODULE - 1 && !isGarden(mx, mz + 1);
            return edgeX ? Spot.RAIL_Z : edgeZ ? Spot.RAIL_X : Spot.SHAFT;
        }
        if (lx % 16 == 0 && lz % 16 == 4) return percent(x, z, 23) < 80 ? Spot.PILLAR : Spot.RUIN;
        int roll = percent(x, z, 16);
        // What is left of a few walls, in broken lines.
        if (!isAisle(lz) && !isLane(lx) && (x + z * 2 & 31) < 2 && percent(x >> 3, z >> 3, 24) < 45) return Spot.RUIN;
        if (isAisle(lz) || isLane(lx)) return roll < 30 ? Spot.PLANT : Spot.FLOOR;
        if ((lx == 0 || lz == 0) && percent(x >> 2, z >> 2, 17) < 30) return Spot.RUIN;
        return roll < 55 ? Spot.PLANT : roll < 57 ? Spot.RUIN : Spot.FLOOR;
    }

    /** How high the ground of a garden is at this point, 0 to 4 blocks. Level with the garage at its edges. */
    int mound(int x, int z) {
        int mx = Math.floorDiv(x, MODULE), mz = Math.floorDiv(z, MODULE), lx = Math.floorMod(x, MODULE), lz = Math.floorMod(z, MODULE);
        int edge = MODULE;
        if (!isGarden(mx - 1, mz)) edge = Math.min(edge, lx);
        if (!isGarden(mx + 1, mz)) edge = Math.min(edge, MODULE - 1 - lx);
        if (!isGarden(mx, mz - 1)) edge = Math.min(edge, lz);
        if (!isGarden(mx, mz + 1)) edge = Math.min(edge, MODULE - 1 - lz);
        double height = (Noise.smooth(hash, x, z, 11, 25) * 1.5 + Noise.smooth(hash, x, z, 23, 26) - 0.75) * 3.0;
        return (int) Math.clamp(Math.min(height, (edge - 2) / 2.0), 0, 4);
    }
}
