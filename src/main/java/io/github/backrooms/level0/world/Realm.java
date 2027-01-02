package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.world.Furniture.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import io.github.backrooms.level0.block.CarBlock;
import io.github.backrooms.level0.block.PropBlock;
import io.github.backrooms.level0.block.RoadMarkingBlock;
import io.github.backrooms.level0.block.ThresholdBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/**
 * A level of Act 2, from Level 5 on. Each one is its own kind of architecture, so all they share is here: the same rules
 * for doorways as everywhere else, see {@link Sites}, and a frame to put around them.
 */
public abstract class Realm implements Sites.Hash {
    /** Doorways are decided per square of this many blocks. */
    static final int SITE = 16;
    /** A doorway is at most this many squares away from the one it was decided for. */
    private static final int STRAY = 3;
    static final Direction[] SIDES = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
    private static final int ARROWS = 64, KEEP = 4096;

    /** Darkness two blocks high at (x, y, z). People walk out of it towards the side. */
    record Door(int x, int y, int z, Direction side, Sites.@Nullable Exit exit) {}

    /** Somewhere to stand: y is the block the feet are in. */
    public record Spot(int x, int y, int z) {}

    /** Somebody who is there from the beginning. */
    public record Resident(EntityType<? extends Mob> type, int x, int y, int z, float yRot, io.github.backrooms.level0.entity.Survivor.@Nullable Role role) {
        Resident(EntityType<? extends Mob> type, int x, int y, int z, float yRot) {
            this(type, x, y, z, yRot, null);
        }
    }

    public final Sublevel sublevel;
    private final long seed;
    private final Sites sites;
    /** Whether this is only a part of another level. */
    final boolean enclosed;
    /** Other levels that lie inside this one. */
    private List<Zone> zones = List.of();
    /** Where this one lies, if it is inside another. */
    private @Nullable Zone around;
    private final ConcurrentHashMap<Long, List<Door>> doors = new ConcurrentHashMap<>();

    Realm(Sublevel sublevel, long seed, Set<Feature> features, Placement placement) {
        this.sublevel = sublevel;
        this.seed = seed;
        this.enclosed = placement instanceof Zone.Inside;
        Roads.Road road = enclosed ? Roads.inside(sublevel) : Roads.of(sublevel);
        this.sites = new Sites(this, placement, features, SITE, (cx, cz) -> !isSite(cx, cz) || zoneNear(cx * SITE + SITE / 2, cz * SITE + SITE / 2, clearance()) != null
                || !isInside(cx, cz), road.main(), List.copyOf(road.back()), List.copyOf(road.rare()));
    }

    // ------------------------------------------------------------------ what every level has to say

    /** Fills one column, without doorways. */
    abstract void paint(BlockState[] column, int x, int z);

    /** The best place for a doorway in or near this square. There has to be room in front of it. */
    abstract Door door(int cx, int cz, Sites.@Nullable Exit exit);

    /** Somewhere to stand in or near this square that can be reached from everywhere else, or null. */
    abstract @Nullable Spot stand(int cx, int cz);

    abstract BlockState frame();

    /** Whether a doorway can be here at all. Must hold for some square in any area of 12 by 12. */
    boolean isSite(int cx, int cz) {
        return true;
    }

    /** Which of the level's biomes this is, see {@link Realms#biomes}. */
    int biome(int x, int y, int z) {
        return 0;
    }

    public Feature place(int x, int y, int z) {
        return sublevel.feature;
    }

    /** Everybody who lives in a chunk. */
    List<Resident> residents(int chunkX, int chunkZ) {
        return List.of();
    }

    /** What lies under the floor: a long way down. */
    boolean isVoidDeadly() {
        return false;
    }

    /** Whether somebody who stands here is out in the street, in levels that have any. */
    public boolean isStreet(int x, int z) {
        return true;
    }

    /** How far from a doorway the building around it can reach, in blocks. */
    int reach() {
        return 6;
    }

    /** How far from the edge of a zone the next doorway has to be. */
    int clearance() {
        return 24;
    }

    /** Finishes a column that belongs to a zone: whatever is below and above it. */
    void over(BlockState[] column, int x, int z, Zone zone) {}

    /** The block that worn arrows around here point to, or null. */
    int @Nullable [] goal(int cx, int cz) {
        int[] main = mainNear(cx, cz);
        if (main == null || Math.hypot(main[0] - cx, main[1] - cz) * SITE > ARROWS || main[0] == cx && main[1] == cz) return null;
        Door door = doorAt(main[0], main[1]);
        return new int[] {door.x, door.z};
    }

    // ------------------------------------------------------------------ levels inside levels

    /** Only for {@link Realms}, right after the constructor. */
    final void contain(List<Zone> zones) {
        this.zones = List.copyOf(zones);
        for (Zone zone : zones) zone.realm.around = zone;
    }

    final List<Zone> zones() {
        return zones;
    }

    final @Nullable Zone zoneAt(int x, int z) {
        return zoneNear(x, z, 0);
    }

    /** The zone that is at most this many blocks away. */
    final @Nullable Zone zoneNear(int x, int z, int margin) {
        for (Zone zone : zones) if (zone.depth(x, z) >= -margin) return zone;
        return null;
    }

    /** Blocks from here to the edge of this level, if it lies inside another one. */
    final int depthInside(int x, int z) {
        return around == null ? 9999 : around.depth(x, z);
    }

    private boolean isInside(int cx, int cz) {
        return around == null || around.depth(cx * SITE + SITE / 2, cz * SITE + SITE / 2) >= 20;
    }

    /** The innermost level somebody at this position is in. */
    public final Realm innermost(int x, int z) {
        Zone zone = zoneAt(x, z);
        return zone == null ? this : zone.realm.innermost(x, z);
    }

    public final Feature placeAt(int x, int y, int z) {
        Zone zone = zoneAt(x, z);
        return zone == null ? place(x, y, z) : zone.realm.placeAt(x, y - zone.lift, z);
    }

    /** An index into {@link Realms#biomes}. */
    final int biomeAt(int x, int y, int z) {
        Zone zone = zoneAt(x, z);
        if (zone == null) return biome(x, y, z);
        return Realms.firstBiome(sublevel, zone.realm.sublevel) + zone.realm.biomeAt(x, y - zone.lift, z);
    }

    /** Everybody who lives in a chunk, including those in the zones. */
    final List<Resident> everybody(int chunkX, int chunkZ) {
        List<Resident> found = new ArrayList<>();
        for (Resident one : residents(chunkX, chunkZ)) if (zoneAt(one.x, one.z) == null) found.add(one);
        for (Zone zone : zones) {
            if (zone.depth((chunkX << 4) + 8, (chunkZ << 4) + 8) < -16) continue;
            for (Resident one : zone.realm.everybody(chunkX, chunkZ)) {
                if (zone.depth(one.x, one.z) >= 2) found.add(new Resident(one.type, one.x, one.y + zone.lift, one.z, one.yRot, one.role));
            }
        }
        return found;
    }

    /** Somewhere to stand in the zone that is this level, in the coordinates of this one. Random, or close to (x, z) without a source of chance. */
    final @Nullable BlockPos enter(Sublevel what, int x, int z, net.minecraft.util.@Nullable RandomSource random, java.util.function.Predicate<BlockPos> fits) {
        for (Zone zone : zones) {
            if (zone.realm.sublevel != what) {
                BlockPos deeper = zone.realm.enter(what, x, z, random, pos -> fits.test(pos.above(zone.lift)));
                if (deeper != null) return deeper.above(zone.lift);
                continue;
            }
            int cx = Math.floorDiv(random == null ? zone.gateX : zone.x, SITE), cz = Math.floorDiv(random == null ? zone.gateZ : zone.z, SITE), reach = zone.radius / SITE + 1;
            for (int i = 0; i < 400; i++) {
                // Outwards in a spiral of sorts, or anywhere.
                double angle = i * 2.4, distance = Math.sqrt(i) * 0.9;
                int a = random != null ? random.nextInt(reach * 2 + 1) - reach : (int) Math.round(Math.cos(angle) * distance);
                int b = random != null ? random.nextInt(reach * 2 + 1) - reach : (int) Math.round(Math.sin(angle) * distance);
                int px = (cx + a) * SITE + SITE / 2, pz = (cz + b) * SITE + SITE / 2;
                if (zone.depth(px, pz) < 20 || zone.realm.zoneNear(px, pz, 20) != null || zone.realm.sites.at(cx + a, cz + b) != null) continue;
                Spot spot = zone.realm.stand(cx + a, cz + b);
                if (spot == null || zone.depth(spot.x, spot.z) < 8) continue;
                BlockPos pos = at(spot).above(zone.lift);
                if (fits.test(pos)) return pos;
            }
        }
        return null;
    }

    final @Nullable Zone find(Sublevel what) {
        for (Zone zone : zones) {
            if (zone.realm.sublevel == what) return zone;
            Zone deeper = zone.realm.find(what);
            if (deeper != null) return deeper;
        }
        return null;
    }

    // ------------------------------------------------------------------ the same for all

    @Override
    public final int of(int x, int z, int salt) {
        long h = seed * 0x9E3779B97F4A7C15L + sublevel.salt * 0xC2B2AE3D27D4EB4FL + salt * 0x165667B19E3779F9L;
        h ^= x * 0x85EBCA77C2B2AE63L;
        h = (h ^ h >>> 29) * 0xBF58476D1CE4E5B9L;
        h ^= z * 0x27D4EB2F165667C5L;
        h = (h ^ h >>> 32) * 0x94D049BB133111EBL;
        return (int) (h ^ h >>> 31) & 0x7FFFFFFF;
    }

    final boolean percent(int x, int z, int salt, int chance) {
        return of(x, z, salt) % 100 < chance;
    }

    public final Sites sites() {
        return sites;
    }

    private final ConcurrentHashMap<Long, int[]> mains = new ConcurrentHashMap<>();
    private static final int[] NONE = {};

    /** The square of the closest way on, or null. */
    final int @Nullable [] mainNear(int cx, int cz) {
        int[] found = mains.computeIfAbsent((long) cx << 32 ^ cz & 0xFFFFFFFFL, key -> {
            int[] main = sites.nearestMain(cx, cz);
            return main == null ? NONE : main;
        });
        if (mains.size() > KEEP) mains.clear();
        return found == NONE ? null : found;
    }

    final Door doorAt(int cx, int cz) {
        return door(cx, cz, sites.at(cx, cz));
    }

    /** Every doorway whose frame could reach into a square. */
    final List<Door> doorsAround(int cx, int cz) {
        long key = (long) cx << 32 ^ cz & 0xFFFFFFFFL;
        List<Door> known = doors.get(key);
        if (known != null) return known;
        List<Door> found = new ArrayList<>();
        for (int dx = -STRAY; dx <= STRAY; dx++) {
            for (int dz = -STRAY; dz <= STRAY; dz++) {
                Sites.Exit exit = sites.at(cx + dx, cz + dz);
                if (exit == null) continue;
                Door door = door(cx + dx, cz + dz, exit);
                int x = cx * SITE, z = cz * SITE;
                if (door.x >= x - reach() && door.x < x + SITE + reach() && door.z >= z - reach() && door.z < z + SITE + reach()) found.add(door);
            }
        }
        if (doors.size() > KEEP) doors.clear();
        doors.put(key, found);
        return found;
    }

    /** One finished column. */
    final void build(BlockState[] column, int x, int z) {
        Zone zone = zoneAt(x, z);
        if (zone != null) {
            zone.build(column, x, z);
            over(column, x, z, zone);
            return;
        }
        paint(column, x, z);
        int cx = Math.floorDiv(x, SITE), cz = Math.floorDiv(z, SITE);
        for (Door door : doorsAround(cx, cz)) frame(column, door, x - door.x, z - door.z);
        arrow(column, x, z, cx, cz);
    }

    private void frame(BlockState[] column, Door door, int dx, int dz) {
        int out = dx * door.side.getStepX() + dz * door.side.getStepZ();
        int across = Math.abs(dx * door.side.getStepZ() + dz * door.side.getStepX());
        if (across > 1 || out < -1 || out > 3) return;
        int y = door.y;
        // A crack without colour, with nothing above it that says so.
        boolean grey = door.exit != null && door.exit.target() == Sublevel.GREY_JUNGLE;
        BlockState frame = grey ? ModBlocks.STATIC.defaultBlockState() : frame();
        if (out > 0) {
            // Nothing in front of it.
            fill(column, y, y + 3, AIR);
            if (column[y - 1].isAir() || column[y - 1].is(ModBlocks.GLOW)) column[y - 1] = frame();
            if (out == 1 && across == 0 && sublevel != Sublevel.LEVEL_6 && !grey) column[y + 2] = ModBlocks.EXIT_SIGN.defaultBlockState().setValue(PropBlock.FACING, door.side);
            return;
        }
        fill(column, y, y + 3, frame);
        column[y - 1] = frame;
        if (out == 0 && across == 0 && door.exit != null) {
            fill(column, y, y + 2, ModBlocks.THRESHOLD.defaultBlockState().setValue(ThresholdBlock.TARGET, ThresholdBlock.Target.to(door.exit.target())));
        }
    }

    /** Worn arrows on the floor lead to the next level, like in Levels 0 to 4. */
    private void arrow(BlockState[] column, int x, int z, int cx, int cz) {
        int[] goal = goal(cx, cz);
        if (goal == null) return;
        for (Spot spot : stands(cx, cz)) {
            if (spot.x != x || spot.z != z || !column[spot.y].isAir() || !column[spot.y - 1].canOcclude()) continue;
            column[spot.y] = ModBlocks.ROAD_MARKING.defaultBlockState().setValue(RoadMarkingBlock.KIND, RoadMarkingBlock.Kind.WORN_ARROW)
                    .setValue(RoadMarkingBlock.FACING, towards(goal[0] - x, goal[1] - z));
        }
    }

    /** One for every floor of a building. */
    List<Spot> stands(int cx, int cz) {
        Spot spot = stand(cx, cz);
        return spot == null ? List.of() : List.of(spot);
    }

    /** Whether something at (x, z) would stand in the way of a doorway. */
    final boolean isDoorstep(int x, int z, int y, int reach) {
        for (Door door : doorsAround(Math.floorDiv(x, SITE), Math.floorDiv(z, SITE))) {
            if (Math.abs(door.x + door.side.getStepX() * 2 - x) <= reach && Math.abs(door.z + door.side.getStepZ() * 2 - z) <= reach && Math.abs(door.y - y) < 5) return true;
        }
        return false;
    }

    static Direction towards(int dx, int dz) {
        return Math.abs(dx) > Math.abs(dz) ? dx > 0 ? Direction.EAST : Direction.WEST : dz > 0 ? Direction.SOUTH : Direction.NORTH;
    }

    /** In front of a doorway, facing away from it. */
    static Spot before(Door door) {
        return new Spot(door.x + door.side.getStepX() * 2, door.y, door.z + door.side.getStepZ() * 2);
    }

    /** Where someone who comes in near (x, z) turns up: next to a way back. */
    public Spot arrival(int x, int z) {
        int[] cell = sites.nearestReturn(Math.floorDiv(x, SITE), Math.floorDiv(z, SITE));
        return before(doorAt(cell[0], cell[1]));
    }

    public @Nullable BlockPos nextExit(int x, int z) {
        int[] cell = sites.nearestMain(Math.floorDiv(x, SITE), Math.floorDiv(z, SITE));
        return cell == null ? null : at(before(doorAt(cell[0], cell[1])));
    }

    /**
     * Where to go from here: the sure way on, or the closest of the hidden ones if there is none, but not one that leads
     * into a trap. Only null if all ways lead back.
     */
    final @Nullable BlockPos onward(int x, int z) {
        Zone zone = zoneAt(x, z);
        if (zone != null) {
            BlockPos deeper = zone.realm.onward(x, z);
            // Only if it is in there as well.
            if (deeper != null && zone.depth(deeper.getX(), deeper.getZ()) > 0) return deeper.above(zone.lift);
            if (zone.realm.sublevel == Sublevel.LEVEL_11) return null;
        }
        BlockPos main = nextExit(x, z);
        if (main != null) return main;
        int[] best = null;
        int cx = Math.floorDiv(x, SITE), cz = Math.floorDiv(z, SITE);
        for (Sublevel target : (enclosed ? Roads.inside(sublevel) : Roads.of(sublevel)).rare()) {
            if (target == Sublevel.LEVEL_FUN || target == Sublevel.GREY_JUNGLE) continue;
            int[] cell = sites.nearest(target, cx, cz);
            if (cell != null && (best == null || Math.hypot(cell[0] - cx, cell[1] - cz) < Math.hypot(best[0] - cx, best[1] - cz))) best = cell;
        }
        return best == null ? null : at(before(doorAt(best[0], best[1])));
    }

    static BlockPos at(Spot spot) {
        return new BlockPos(spot.x, spot.y, spot.z);
    }

    // ------------------------------------------------------------------ small helpers for builders

    static void put(BlockState[] column, int y, BlockState state) {
        if (y >= 0 && y < column.length) column[y] = state;
    }

    static BlockState facing(Block block, Direction facing) {
        return block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing);
    }

    /** One block of a parked car whose left headlight is at (0, 0), or null outside of it. */
    static @Nullable BlockState car(int dx, int dz, Direction front, int model, boolean searched) {
        Direction right = front.getClockWise();
        int across = dx * right.getStepX() + dz * right.getStepZ(), along = -(dx * front.getStepX() + dz * front.getStepZ());
        if (across < 0 || across > 1 || along < 0 || along > 3) return null;
        return CarBlock.part(ModBlocks.CARS.get(Math.floorMod(model, ModBlocks.CARS.size())), front, across, along, searched);
    }

    static BlockState axis(Block block, boolean x) {
        return block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_AXIS, x ? Direction.Axis.X : Direction.Axis.Z);
    }
}
