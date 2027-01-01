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
        FLOOR(true), PUDDLE(true), PLANT(true), BUMP(true), THRESHOLD(true), RAMP(true), PERSON(true), TRADER(true),
        WALL(false), PILLAR(false), FRAME(false), RAMP_SIDE(false), RAIL_X(false), RAIL_Z(false), HOLE(false), SHAFT(false),
        CAR(false), CRATE(false), CART(false), BOLLARD(false), RUIN(false), REBAR(false),
        // Outposts only
        COT(false), TABLE(false), CHAIR(false), LOCKER(false), COUNTER(false), COMPUTER(false), DRUM(false), COOLER(false), SHELF(false), SHUTTER(true);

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
        int[] centre = gardens.region(Feature.CONCRETE_GARDEN, mx, mz, 640, 1, 50);
        if (centre == null) return false;
        int dx = Math.abs(mx - centre[0]), dz = Math.abs(mz - centre[1]);
        return dx + dz == 0 || dx <= 1 && dz <= 1 && percent(mx, mz, 3) < 60;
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
        if (outpost != null) return outpost(outpost, x, z, lx, lz, clear);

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

    private boolean isWet(int x, int z, int floor) {
        // Water collects at the bottom.
        int amount = floor < 0 ? 20 : 10;
        return percent(x >> 2, (z >> 2) * 8 + floor, 11) < amount && percent(x, z, 12) < 70;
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
        // People keep their lights in order, inside the rooms too.
        if (floor == 0 && outpost(mx, mz) != null) return lx % 8 == 3 && (lz % 16 == 7 || lz == 2 || lz == 15 || lz == 31 || lz == 44);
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
        if (lx % 16 == 0 && lz % 16 == 4) return Spot.PILLAR;
        int roll = percent(x, z, 16);
        if (isAisle(lz) || isLane(lx)) return roll < 30 ? Spot.PLANT : Spot.FLOOR;
        if ((lx == 0 || lz == 0) && percent(x >> 2, z >> 2, 17) < 30) return Spot.RUIN;
        return roll < 55 ? Spot.PLANT : roll < 57 ? Spot.RUIN : Spot.FLOOR;
    }

    // ------------------------------------------------------------------ outposts

    /**
     * The blocks between the aisles become rooms. Each has a shell, and a three wide opening in the
     * middle of the side that faces an aisle.
     */
    private Spot outpost(Outpost outpost, int x, int z, int lx, int lz, boolean clear) {
        boolean border = lx == 0 || lz == 0 || lx == MODULE - 1 || lz == MODULE - 1;
        if (clear) return lx == 24 && lz % 16 == 13 ? Spot.PERSON : Spot.FLOOR;
        if (border) return Spot.WALL;
        boolean west = lx < LANE_FROM;
        int x0 = west ? 1 : LANE_TO + 1, x1 = west ? LANE_FROM - 1 : MODULE - 2;
        int z0 = lz < 5 ? 1 : lz < 21 ? 11 : lz < 37 ? 27 : 43, z1 = lz < 5 ? 4 : lz < 21 ? 20 : lz < 37 ? 36 : MODULE - 2;
        int middle = (x0 + x1) / 2;
        // Rooms in the middle of the building open to the south, the last one to the north.
        int doorZ = z1 == MODULE - 2 ? z0 : z1;
        if (lx == x0 || lx == x1 || lz == z0 || lz == z1) {
            if (lz == doorZ && Math.abs(lx - middle) <= 1) return outpost == Outpost.TRADERS_VAULT ? Spot.SHUTTER : Spot.FLOOR;
            return Spot.WALL;
        }
        int room = (west ? 0 : 1) + (z0 == 1 ? 0 : z0 == 11 ? 2 : z0 == 27 ? 4 : 6);
        int dx = lx - x0, dz = lz - z0, roll = percent(x, z, 18);
        if (Math.abs(lx - middle) <= 1) return dz == 4 && z1 - z0 > 6 && lx == middle ? outpost == Outpost.BASE_ALPHA && room != 3 && room != 4 ? Spot.PERSON : Spot.TRADER : Spot.FLOOR;
        return outpost == Outpost.BASE_ALPHA ? alpha(room, dx, dz, lx, x1, roll) : vault(room, dx, dz, lx, x1, roll);
    }

    private static Spot alpha(int room, int dx, int dz, int lx, int x1, int roll) {
        boolean side = dx == 1 || lx == x1 - 1;
        return switch (room) {
            case 2 -> dz % 2 == 1 && (dx == 2 || dx == 4 || lx == x1 - 2 || lx == x1 - 4) ? Spot.COT : Spot.FLOOR;
            case 3 -> dz == 2 ? Spot.COUNTER : side && roll < 60 ? Spot.SHELF : Spot.FLOOR;
            case 4 -> dz == 2 ? Spot.COUNTER : side ? roll < 50 ? Spot.COOLER : Spot.LOCKER : Spot.FLOOR;
            case 5 -> dz % 3 == 1 && (dx == 3 || lx == x1 - 3) ? Spot.TABLE : dz % 3 == 2 && (dx == 3 || lx == x1 - 3) ? Spot.CHAIR : Spot.FLOOR;
            case 0, 1 -> dz == 1 && dx % 3 == 2 ? Spot.COMPUTER : Spot.FLOOR;
            default -> dz == 2 && roll < 50 ? Spot.CRATE : side && roll < 60 ? Spot.LOCKER : Spot.FLOOR;
        };
    }

    private static Spot vault(int room, int dx, int dz, int lx, int x1, int roll) {
        boolean side = dx == 1 || dx == 2 || lx == x1 - 1 || lx == x1 - 2;
        if (dz == 2 && !side) return Spot.COUNTER;
        if (!side) return Spot.FLOOR;
        return switch (room % 4) {
            case 0 -> roll < 70 ? Spot.CRATE : Spot.FLOOR;
            case 1 -> roll < 55 ? Spot.DRUM : Spot.FLOOR;
            case 2 -> roll < 70 ? Spot.LOCKER : Spot.FLOOR;
            default -> Spot.SHELF;
        };
    }
}
