package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.world.Sea.WATER;
import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.Set;

import io.github.backrooms.level0.block.GlowBlock;
import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/**
 * Sublimity, better known as the Poolrooms: white tiles, lukewarm water and a lot of light, on two storeys, without an end and without
 * anybody in it. Most of it is corridors, some with a walkway and some with a channel that a boat fits through. Now and then
 * one of them opens into a hall with a skylight. Every pool has a dry rim all around it, so nobody has to swim to get anywhere,
 * and far below some of them there are ways under water, from one pocket of air to the next.
 */
final class Pools extends Indoor {
    /** Everything is level, or boats would get stuck. */
    private static final FloorPlan.Style LOWER = new FloorPlan.Style(104, 8, 5, 92, 24, 0, true, 100, 24), UPPER = new FloorPlan.Style(104, 8, 5, 88, 26, 0, true, 100, 24);
    /** The way under water: its floor, and the surface in the chamber, counted down from the floor of the lower storey. */
    private static final int BED = 15, SURFACE = 11;

    enum Kind { CHANNEL, WALK, HALL, POOL, PILLARS, ARCHES, STEPS, SLIDES, LOUNGE, DIVE }

    /** A way under water, in the coordinates of its tile: from the middle of one room along x, and then along z to another one. */
    private record Dive(FloorPlan.Room from, FloorPlan.Room to) {
        int bendX() {
            return to.midX();
        }

        int bendZ() {
            return from.midZ();
        }

        /** Blocks from the start to this point of the way, or -1 if it is more than one block off it. */
        int along(int lx, int lz) {
            int x0 = from.midX(), z0 = from.midZ(), x1 = to.midX(), z1 = to.midZ();
            if (Math.abs(lz - z0) <= 1 && lx >= Math.min(x0, x1) - 1 && lx <= Math.max(x0, x1) + 1) return Math.abs(lx - x0);
            if (Math.abs(lx - x1) <= 1 && lz >= Math.min(z0, z1) - 1 && lz <= Math.max(z0, z1) + 1) return Math.abs(x1 - x0) + Math.abs(lz - z0);
            return -1;
        }
    }

    private final Map<FloorPlan.Room, Kind> kinds = Collections.synchronizedMap(new WeakHashMap<>());
    private final Map<FloorPlan.Tile, Optional<Dive>> dives = Collections.synchronizedMap(new WeakHashMap<>());

    Pools(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.SUBLIMITY, seed, features, placement, 30, 20, LOWER, UPPER);
    }

    // ------------------------------------------------------------------ what each room is

    /** Has to be asked before anything else about a tile of the lower storey: it decides which rooms have a deep end. */
    private Optional<Dive> dive(FloorPlan.Tile tile) {
        Optional<Dive> known = dives.get(tile);
        if (known != null) return known;
        Dive best = null;
        double score = Double.MAX_VALUE;
        for (FloorPlan.Room a : tile.rooms) {
            for (FloorPlan.Room b : tile.rooms) {
                if (a == b || !canDive(a) || !canDive(b)) continue;
                int far = Math.abs(a.midX() - b.midX()) + Math.abs(a.midZ() - b.midZ());
                // Far enough to be a way, and with a bend that is under neither of them.
                if (far < 26 || far > 64 || Math.abs(a.midX() - b.midX()) < 12 || Math.abs(a.midZ() - b.midZ()) < 12) continue;
                double here = far + a.roll(21, 30) + b.roll(22, 30);
                if (here >= score) continue;
                score = here;
                best = new Dive(a, b);
            }
        }
        if (best != null) {
            kinds.put(best.from, Kind.DIVE);
            kinds.put(best.to, Kind.DIVE);
        }
        Optional<Dive> dive = Optional.ofNullable(best);
        dives.put(tile, dive);
        return dive;
    }

    private static boolean canDive(FloorPlan.Room room) {
        return !room.street && !room.tower && Math.min(room.width(), room.depth()) >= 9;
    }

    private Kind kind(FloorPlan.Room room) {
        Kind known = kinds.get(room);
        if (known != null) return known;
        Kind kind = suggest(room);
        // No layout gets past this. A plain pool with a rim is always fine.
        if (!PatternGuard.isClean((x, z) -> depth(kind, room, x, z) > 0, room.x0, room.z0, room.x1, room.z1)) {
            kinds.put(room, Kind.POOL);
            return Kind.POOL;
        }
        kinds.put(room, kind);
        return kind;
    }

    private static Kind suggest(FloorPlan.Room room) {
        int roll = room.roll(3, 100), side = Math.min(room.width(), room.depth());
        if (room.street) return roll < 55 ? Kind.CHANNEL : Kind.WALK;
        if (side >= 15) return roll < 16 ? Kind.SLIDES : Kind.HALL;
        // Long and narrow: as good as a corridor.
        if (Math.max(room.width(), room.depth()) >= side * 2) return roll < 75 ? Kind.ARCHES : Kind.PILLARS;
        if (side < 9) return roll < 60 ? Kind.LOUNGE : Kind.ARCHES;
        return roll < 20 ? Kind.POOL : roll < 44 ? Kind.PILLARS : roll < 72 ? Kind.ARCHES : roll < 79 ? Kind.STEPS : Kind.LOUNGE;
    }

    /** How deep the water is, or 0. Only straight edges, and a dry rim along every wall. */
    private static int depth(Kind kind, FloorPlan.Room room, int lx, int lz) {
        int edge = Math.min(Math.min(lx - room.x0, room.x1 - lx), Math.min(lz - room.z0, room.z1 - lz));
        boolean alongX = room.width() > room.depth();
        int across = alongX ? lz - room.midZ() : lx - room.midX(), run = alongX ? lx - room.midX() : lz - room.midZ();
        return switch (kind) {
            case CHANNEL -> edge >= 1 ? 2 : 0;
            case HALL -> {
                // More floor than water.
                int rim = Math.max(4, Math.min(room.width(), room.depth()) / 4 + room.roll(6, 2));
                // Some halls have a bridge, straight across the middle.
                if (edge < rim || room.roll(7, 2) == 0 && Math.abs(run) <= 1) yield 0;
                yield Math.min(4, 1 + (edge - rim) / 2);
            }
            case POOL -> edge < 2 ? 0 : Math.min(3, edge - 1);
            // Shallow lanes between the rows, from one end to the other.
            case PILLARS -> edge >= 2 && Math.floorMod(across, 5) < 2 ? 1 : 0;
            case ARCHES -> room.roll(8, 2) == 0 && edge >= 2 && Math.abs(across) <= 1 ? 1 : 0;
            case STEPS -> edge < 2 ? 0 : Math.min(5, (edge - 2) / 2 + 1);
            case SLIDES -> edge < 2 ? 0 : 2;
            case DIVE -> edge < 2 ? 0 : 2;
            case WALK, LOUNGE -> 0;
        };
    }

    // ------------------------------------------------------------------ building

    @Override
    int height(int storey, FloorPlan.Room room) {
        if (room.street) return 4 + room.roll(4, 3);
        return switch (kind(room)) {
            case HALL, SLIDES -> 14;
            case DIVE -> 9;
            case LOUNGE -> 4 + room.roll(4, 2);
            default -> 6 + room.roll(4, 4);
        };
    }

    /** One band of colour, at a height that changes from room to room. */
    @Override
    BlockState wall(int storey, FloorPlan.Room room, int height, int x, int z) {
        int band = 2 + room.roll(7, 3);
        return state(height <= 0 ? BLUE_POOL_TILE : height == band ? room.roll(8, 3) == 0 ? POOL_MOSAIC : BLUE_POOL_TILE : POOL_TILE);
    }

    @Override
    BlockState floor(Cell cell) {
        return state(POOL_TILE);
    }

    private static boolean isSkylight(Kind kind, Cell cell) {
        return kind == Kind.HALL && cell.edge() >= 3 && Math.floorMod(cell.dx(), 5) != 2 && Math.floorMod(cell.dz(), 5) != 2;
    }

    @Override
    BlockState ceiling(Cell cell) {
        Kind kind = kind(cell.room);
        if (isSkylight(kind, cell)) return state(Blocks.GLASS);
        int x = Math.floorMod(cell.dx(), 7), z = Math.floorMod(cell.dz(), 5);
        return state(x < 2 && z == 0 ? POOL_LIGHT : POOL_TILE);
    }

    @Override
    Block filler() {
        return POOL_TILE;
    }

    @Override
    Block stairs(int storey) {
        return Blocks.SMOOTH_QUARTZ_STAIRS;
    }

    /** One lane to walk up, one to slide down. */
    @Override
    BlockState step(int storey, int lane) {
        return lane == 0 ? super.step(storey, lane) : facing(BLUE_SLIDE, Direction.NORTH);
    }

    @Override
    BlockState railing(boolean alongX) {
        return state(Blocks.IRON_BARS);
    }

    @Override
    BlockState frame() {
        return state(BLUE_POOL_TILE);
    }

    @Override
    void light(BlockState[] column, Cell cell) {
        fill(column, cell.stand + 3, cell.stand + 5, ModBlocks.GLOW.defaultBlockState().setValue(GlowBlock.LIGHT, 13));
    }

    @Override
    int storeyOf(Sites.@Nullable Exit exit, int cx, int cz) {
        return exit != null && exit.kind() == Sites.Kind.RARE ? 0 : of(cx, cz, 800) % 2;
    }

    /** What a room is depends on its whole tile, so that has to be settled first. */
    private FloorPlan.@Nullable Room settled(int storey, int x, int z) {
        if (storey == 0) dive(plans[0].at(x, z));
        return roomAt(storey, x, z);
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        dive(plans[0].at(x, z));
        super.paint(column, x, z);
        // The deep ends reach below what the building needs, so there has to be something around them.
        int base = floorY(0);
        if (column[base - 2].is(Blocks.BEDROCK)) column[base - 2] = state(POOL_TILE);
        for (int y = 1; y < base - 1; y++) if (column[y].isAir()) column[y] = state(POOL_TILE);
        under(column, x, z);
        column[0] = BEDROCK;
    }

    /** Channels go on through the walls, if there is another one behind. */
    private boolean isWaterGate(int storey, int x, int z) {
        FloorPlan plan = plans[storey];
        if (plan.at(x, z).opening(plan.local(x), plan.local(z)) < 0) return false;
        FloorPlan.Room a = settled(storey, x - 1, z), b = settled(storey, x + 1, z);
        if (a == null || b == null) {
            a = settled(storey, x, z - 1);
            b = settled(storey, x, z + 1);
        }
        return a != null && b != null && !a.tower && !b.tower && kind(a) == Kind.CHANNEL && kind(b) == Kind.CHANNEL;
    }

    @Override
    void gate(BlockState[] column, int storey, int x, int z, int y) {
        if (!isWaterGate(storey, x, z)) return;
        column[y] = column[y - 1] = WATER;
        column[y - 2] = state(POOL_TILE);
    }

    private void water(BlockState[] column, Cell cell, int deep) {
        for (int k = 0; k < deep; k++) column[cell.floor - k] = WATER;
        column[cell.floor - deep] = state(deep > 3 && cell.roll(801, 9) == 0 ? POOL_LIGHT : deep > 2 ? BLUE_POOL_TILE : POOL_TILE);
    }

    @Override
    void dress(BlockState[] column, Cell cell) {
        FloorPlan.Room room = cell.room;
        Kind kind = kind(room);
        int edge = cell.edge(), deep = depth(kind, room, cell.lx, cell.lz);
        boolean alongX = room.width() > room.depth(), doorstep = isDoorstep(cell.x, cell.z, cell.stand, 3);
        int run = alongX ? cell.dx() : cell.dz(), across = alongX ? cell.dz() : cell.dx();
        // The rim of a channel stops where another one joins it.
        if (kind == Kind.CHANNEL && deep == 0) for (Direction side : SIDES) if (isWaterGate(cell.storey, cell.x + side.getStepX(), cell.z + side.getStepZ())) deep = 2;
        if (deep > 0 && !doorstep) water(column, cell, deep);
        if (deep == 0 && edge > 0 && kind != Kind.WALK && kind != Kind.LOUNGE && kind != Kind.PILLARS && kind != Kind.ARCHES && nextToWater(kind, cell)) column[cell.floor] = state(POOL_MOSAIC);
        switch (kind) {
            case CHANNEL, WALK -> {
                // Beams, like ribs.
                if (Math.floorMod(run, 12) == 5 && cell.ceiling - cell.stand > 4) column[cell.ceiling - 1] = state(POOL_TILE);
                if (kind == Kind.WALK && edge == 0 && !cell.clear && !doorstep && !cell.isByDoor() && Math.floorMod(run, 24) < 3 && room.roll(9, 2) == 0) column[cell.stand] = bench(cell);
            }
            case HALL -> {
                // The light is above the glass.
                if (isSkylight(kind, cell)) column[cell.ceiling + 1] = state(POOL_LIGHT);
                if (edge == 1 && !cell.clear && !doorstep && Math.floorMod(run, 8) == 0 && Math.abs(across) > 2) fill(column, cell.stand, cell.ceiling, state(POOL_TILE));
            }
            case PILLARS -> {
                if (edge > 1 && !cell.clear && !doorstep && Math.floorMod(across, 5) == 3 && Math.floorMod(run, 4) == 0) fill(column, cell.stand, cell.ceiling, state(room.roll(11, 4) == 0 ? BLUE_POOL_TILE : POOL_TILE));
            }
            case ARCHES -> {
                int side = (alongX ? Math.min(cell.north, cell.south) : Math.min(cell.west, cell.east));
                if (Math.floorMod(run, 5) == 2) fill(column, Math.min(cell.ceiling, cell.stand + 3 + side), cell.ceiling, state(POOL_TILE));
            }
            case SLIDES -> slides(column, cell);
            case LOUNGE -> {
                if (edge == 0 && !cell.clear && !doorstep && !cell.isByDoor() && !cell.isCorner() && cell.along() % 4 != 1) column[cell.stand] = bench(cell);
            }
            default -> {}
        }
    }

    private static BlockState bench(Cell cell) {
        return facing(Blocks.SMOOTH_QUARTZ_STAIRS, cell.inwards().getOpposite());
    }

    private static boolean nextToWater(Kind kind, Cell cell) {
        for (Direction side : SIDES) {
            int lx = cell.lx + side.getStepX(), lz = cell.lz + side.getStepZ();
            if (lx >= cell.room.x0 && lz >= cell.room.z0 && lx <= cell.room.x1 && lz <= cell.room.z1 && depth(kind, cell.room, lx, lz) > 0) return true;
        }
        return false;
    }

    /** A tower in one corner with a ladder, and two tubes down into the water, on posts. */
    private void slides(BlockState[] column, Cell cell) {
        FloorPlan.Room room = cell.room;
        boolean east = room.roll(13, 2) == 0, south = room.roll(14, 2) == 0;
        // From the tower's corner: u and v grow towards the other side of the room.
        int u = (east ? cell.east : cell.west) - 1, v = (south ? cell.south : cell.north) - 1, top = 8, first = u - 3, second = v - 3;
        Direction out = east ? Direction.WEST : Direction.EAST, along = south ? Direction.NORTH : Direction.SOUTH;
        if (isDoorstep(cell.x, cell.z, cell.stand, 4)) return;
        if (u >= 0 && v >= 0 && u < 3 && v < 3) {
            fill(column, cell.floor - 2, cell.stand + top, state(u == 1 && v == 1 ? BLUE_POOL_TILE : POOL_TILE));
            return;
        }
        // The ladder leans against the wall side of the tower, where it is dry.
        if (v == -1 && u == 1) {
            for (int k = 0; k < top; k++) column[cell.stand + k] = facing(Blocks.LADDER, along.getOpposite());
            return;
        }
        boolean one = v == 1 && first >= 0 && first < top, two = u == 1 && second >= 0 && second < top;
        if (!one && !two) return;
        int at = one ? first : second, y = cell.stand + top - 1 - at;
        if (at % 3 == 1) {
            fill(column, cell.floor - 2, cell.stand, state(POOL_TILE));
            fill(column, cell.stand, y, state(Blocks.IRON_BARS));
        }
        column[y] = one ? facing(room.roll(15, 2) == 0 ? RED_SLIDE : YELLOW_SLIDE, out) : facing(BLUE_SLIDE, along);
    }

    // ------------------------------------------------------------------ under water

    /** The shafts, the way between them with a pocket of air every twelve blocks, and a dry chamber at the bend. */
    private void under(BlockState[] column, int x, int z) {
        FloorPlan plan = plans[0];
        Dive dive = dive(plan.at(x, z)).orElse(null);
        if (dive == null) return;
        int lx = plan.local(x), lz = plan.local(z), floor = floorY(0), bed = floor - BED, surface = floor - SURFACE;
        for (FloorPlan.Room room : new FloorPlan.Room[] {dive.from, dive.to}) {
            int dx = Math.abs(lx - room.midX()), dz = Math.abs(lz - room.midZ());
            if (dx > 2 || dz > 2) continue;
            fill(column, bed + 1, floor + 1, WATER);
            column[bed] = state(dx == 2 || dz == 2 ? POOL_LIGHT : BLUE_POOL_TILE);
            // Bubbles show where it goes up again, and help.
            if (dx == 0 && dz == 0) {
                column[bed] = state(Blocks.SOUL_SAND);
                fill(column, bed + 1, floor + 1, Blocks.BUBBLE_COLUMN.defaultBlockState().setValue(BlockStateProperties.DRAG, false));
            }
            return;
        }
        int dx = lx - dive.bendX(), dz = lz - dive.bendZ();
        if (Math.abs(dx) <= 5 && Math.abs(dz) <= 5) {
            int ring = Math.max(Math.abs(dx), Math.abs(dz));
            if (ring == 5) {
                if (dive.along(lx, lz) >= 0) tunnel(column, bed, state(BLUE_POOL_TILE));
                return;
            }
            fill(column, surface + 1, surface + 5, AIR);
            column[surface + 5] = state(ring < 2 ? POOL_LIGHT : POOL_TILE);
            if (ring <= 2 || dive.along(lx, lz) >= 0) {
                fill(column, bed + 1, surface + 1, WATER);
                column[bed] = state(ring == 0 ? POOL_LIGHT : BLUE_POOL_TILE);
                // The ledge goes all the way round, above the ways in.
                if (ring > 2) column[surface] = state(POOL_TILE);
            } else {
                column[surface] = state(ring == 3 ? POOL_MOSAIC : POOL_TILE);
                if (ring == 4 && Math.abs(dx) == 4 && Math.abs(dz) == 4) {
                    boolean crate = dx > 0 == dz > 0;
                    column[surface + 1] = crate ? facing(ModBlocks.SUPPLY_CRATE, dz > 0 ? Direction.NORTH : Direction.SOUTH).setValue(SearchableBlock.SEARCHED, false) : state(POOL_LIGHT);
                }
            }
            return;
        }
        int along = dive.along(lx, lz);
        if (along < 0) return;
        tunnel(column, bed, state(along % 6 == 0 ? POOL_LIGHT : BLUE_POOL_TILE));
        if (Math.floorMod(along, 12) >= 6 && Math.floorMod(along, 12) < 9) {
            fill(column, bed + 4, bed + 6, AIR);
            column[bed + 6] = state(POOL_LIGHT);
        }
    }

    private static void tunnel(BlockState[] column, int bed, BlockState floor) {
        column[bed] = floor;
        fill(column, bed + 1, bed + 4, WATER);
    }

    // ------------------------------------------------------------------ people

    /** Not in the middle of a pool. */
    @Override
    @Nullable Spot stand(int storey, int cx, int cz) {
        Spot spot = super.stand(storey, cx, cz);
        if (spot == null) return null;
        FloorPlan.Room room = settled(storey, spot.x(), spot.z());
        if (room == null || depth(kind(room), room, room.midX(), room.midZ()) == 0) return spot;
        int ox = spot.x() - room.midX(), oz = spot.z() - room.midZ();
        for (int[] at : new int[][] {{room.x0, room.midZ()}, {room.midX(), room.z0}, {room.x1, room.midZ()}, {room.midX(), room.z1}}) {
            if (kind(room) != Kind.CHANNEL || !isWaterGate(storey, at[0] + ox + (at[0] == room.x0 ? -1 : at[0] == room.x1 ? 1 : 0), at[1] + oz + (at[1] == room.z0 ? -1 : at[1] == room.z1 ? 1 : 0))) {
                return new Spot(at[0] + ox, spot.y(), at[1] + oz);
            }
        }
        return null;
    }
}
