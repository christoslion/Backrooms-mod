package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.world.Furniture.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/** A level that is a building: storeys on top of each other, each with its own {@link FloorPlan}, joined by stairwells. */
abstract class Indoor extends Realm {
    /** From the first steps of a flight to its last there are this many blocks without a ceiling. */
    private static final int STAIR_START = 2, GAP_IN_FLOOR = 7;

    /** One column of one room, and everything a decorator wants to know about it. */
    final class Cell {
        int storey, x, z, lx, lz;
        FloorPlan.Room room;
        FloorPlan.Tile tile;
        /** The floor block, the first block above it, and the ceiling block. */
        int floor, stand, ceiling;
        /** Blocks between here and the wall on each side. */
        int west, east, north, south;
        /** Nothing solid may stand here. */
        boolean clear;

        int edge() {
            return Math.min(Math.min(west, east), Math.min(north, south));
        }

        boolean isCorner() {
            return Math.min(west, east) == 0 && Math.min(north, south) == 0;
        }

        /** Away from the nearest wall. */
        Direction inwards() {
            int edge = edge();
            return edge == north ? Direction.SOUTH : edge == south ? Direction.NORTH : edge == west ? Direction.EAST : Direction.WEST;
        }

        /** Along the nearest wall, from its end. */
        int along() {
            return inwards().getAxis() == Direction.Axis.Z ? west : north;
        }

        int roll(int salt, int bound) {
            return of(x, z, salt + storey * 200) % bound;
        }

        /** Whether the wall next to this cell has a door in it. */
        boolean isByDoor() {
            Direction in = inwards();
            int wx = lx - in.getStepX(), wz = lz - in.getStepZ();
            return wx >= 0 && wz >= 0 && wx < tile.size() && wz < tile.size() && tile.opening(wx, wz) >= 0;
        }

        int dx() {
            return lx - room.midX();
        }

        int dz() {
            return lz - room.midZ();
        }
    }

    final FloorPlan[] plans;
    private final int[] floors;
    /** Blocks from one floor to the next. */
    final int gap;

    Indoor(Sublevel sublevel, long seed, Set<Feature> features, Placement placement, int lowest, int gap, FloorPlan.Style... styles) {
        super(sublevel, seed, features, placement);
        this.gap = gap;
        plans = new FloorPlan[styles.length];
        floors = new int[styles.length];
        for (int i = 0; i < styles.length; i++) {
            plans[i] = new FloorPlan(styles[i], this, 1000 + i * 100);
            floors[i] = lowest + i * gap;
        }
    }

    // ------------------------------------------------------------------ for each building

    /** Blocks of air between the floor and the ceiling. At most the gap minus three, minus how high the floor can be. */
    abstract int height(int storey, FloorPlan.Room room);

    abstract BlockState wall(int storey, FloorPlan.Room room, int height, int x, int z);

    abstract BlockState floor(Cell cell);

    abstract BlockState ceiling(Cell cell);

    /** Puts furniture, lights and everything else into a column whose floor, walls and ceiling are done. */
    abstract void dress(BlockState[] column, Cell cell);

    /** What is inside the walls and between the storeys. */
    abstract Block filler();

    abstract Block stairs(int storey);

    abstract BlockState railing(boolean alongX);

    int storeyOf(Sites.@Nullable Exit exit, int cx, int cz) {
        return 0;
    }

    /** What is around the edge of a door. Null leaves the hole as it is. */
    @Nullable BlockState lintel(int storey) {
        return null;
    }

    final int floorY(int storey) {
        return floors[storey];
    }

    /** The storey somebody at this height is on. */
    final int storeyAt(int y) {
        return Math.clamp(Math.floorDiv(y - floors[0], gap), 0, floors.length - 1);
    }

    final FloorPlan.@Nullable Room roomAt(int storey, int x, int z) {
        FloorPlan plan = plans[storey];
        return plan.at(x, z).room(plan.local(x), plan.local(z));
    }

    // ------------------------------------------------------------------ building

    @Override
    void paint(BlockState[] column, int x, int z) {
        column[floors[0] - 2] = BEDROCK;
        int top = floors[floors.length - 1] + gap;
        fill(column, floors[0] - 1, Math.min(column.length - 1, top), state(filler()));
        put(column, top, BEDROCK);
        for (int storey = 0; storey < plans.length; storey++) storey(column, storey, x, z);
        for (int storey = 0; storey + 1 < plans.length; storey++) flight(column, storey, x, z);
    }

    private void storey(BlockState[] column, int storey, int x, int z) {
        FloorPlan plan = plans[storey];
        FloorPlan.Tile tile = plan.at(x, z);
        int lx = plan.local(x), lz = plan.local(z), base = floors[storey];
        FloorPlan.Room room = tile.room(lx, lz);
        if (room == null) {
            FloorPlan.Room owner = owner(plan, tile, lx, lz, x, z);
            int up = owner == null ? gap - 2 : owner.floor + height(storey, owner) + 1;
            for (int h = 0; h <= up && h < gap; h++) column[base + h] = wall(storey, owner == null ? tile.rooms[0] : owner, h - (owner == null ? 0 : owner.floor), x, z);
            int open = tile.opening(lx, lz);
            if (open >= 0) {
                int y = base + open, high = tile.isWide(lx, lz) ? 3 : 2;
                fill(column, y + 1, y + 1 + high, AIR);
                column[y] = threshold(storey);
                gate(column, storey, x, z, y);
                BlockState lintel = lintel(storey);
                if (lintel != null) column[y + 1 + high] = lintel;
            }
            return;
        }
        Cell cell = new Cell();
        cell.storey = storey;
        cell.x = x;
        cell.z = z;
        cell.lx = lx;
        cell.lz = lz;
        cell.room = room;
        cell.tile = tile;
        cell.floor = base + room.floor + tile.rise(lx, lz);
        cell.stand = cell.floor + 1;
        cell.ceiling = base + room.floor + height(storey, room) + 1;
        cell.west = lx - room.x0;
        cell.east = room.x1 - lx;
        cell.north = lz - room.z0;
        cell.south = room.z1 - lz;
        cell.clear = tile.isClear(lx, lz) || isDoorstep(x, z, cell.stand, 3);
        fill(column, base + 1, cell.ceiling, AIR);
        fill(column, base, cell.stand, floor(cell));
        column[cell.ceiling] = ceiling(cell);
        if (!room.tower) dress(column, cell);
        else if (cell.edge() == 0 && (lx + lz) % 7 == 3) light(column, cell);
    }

    /** What stairwells are lit with. */
    abstract void light(BlockState[] column, Cell cell);

    /** The last word on an opening in a wall whose floor is at y. */
    void gate(BlockState[] column, int storey, int x, int z, int y) {}

    BlockState threshold(int storey) {
        return state(filler());
    }

    /** The room a piece of wall is painted to match. */
    private static FloorPlan.@Nullable Room owner(FloorPlan plan, FloorPlan.Tile tile, int lx, int lz, int x, int z) {
        int[][] around = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}, {1, 1}, {-1, 1}, {1, -1}, {-1, -1}};
        FloorPlan.Room best = null;
        for (int[] step : around) {
            int px = lx + step[0], pz = lz + step[1];
            if (px < 0 || pz < 0 || px >= plan.style.tile() || pz >= plan.style.tile()) continue;
            FloorPlan.Room room = tile.room(px, pz);
            // The bigger the room, the more its walls matter.
            if (room != null && (best == null || room.area() > best.area())) best = room;
        }
        return best;
    }

    /** One step of a flight that goes up to the south. Lanes are 0 and 1. */
    BlockState step(int storey, int lane) {
        return facing(stairs(storey), Direction.SOUTH);
    }

    private void flight(BlockState[] column, int storey, int x, int z) {
        FloorPlan plan = plans[storey];
        int lx = plan.local(x), lz = plan.local(z), base = floors[storey], from = storey % 2 == 0 ? 2 : 6;
        if (!plan.style.tower() || lx < 1 || lz < 1 || lx > FloorPlan.TOWER_X || lz > plan.style.towerZ()) return;
        int rise = lz - STAIR_START;
        boolean inHole = rise >= gap - GAP_IN_FLOOR && rise < gap;
        int rail = storey % 2 == 0 ? 4 : 5;
        if (lx == rail && inHole) column[base + gap + 1] = railing(false);
        if (lx < from || lx > from + 1) return;
        if (rise == gap - GAP_IN_FLOOR - 1) column[base + gap + 1] = railing(true);
        if (rise < 1 || rise > gap) return;
        int y = base + rise;
        fill(column, base + 1, y, state(filler()));
        if (rise < gap) {
            column[y] = step(storey, lx - from);
            fill(column, y + 1, inHole ? base + gap + 1 : Math.min(y + 4, base + gap - 2), AIR);
        }
    }

    // ------------------------------------------------------------------ doorways

    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        int storey = Math.min(storeyOf(exit, cx, cz), plans.length - 1);
        FloorPlan plan = plans[storey];
        int px = cx * SITE + SITE / 2, pz = cz * SITE + SITE / 2;
        FloorPlan.Tile tile = plan.at(px, pz);
        int ox = px - plan.local(px), oz = pz - plan.local(pz), tx = plan.local(px), tz = plan.local(pz);
        Door best = null;
        double score = Double.MAX_VALUE;
        for (FloorPlan.Room room : tile.rooms) {
            if (room.tower || room.width() < 5 || room.depth() < 5) continue;
            for (Direction side : SIDES) {
                boolean alongX = side.getAxis() == Direction.Axis.Z;
                int from = (alongX ? room.x0 : room.z0) + 1, to = (alongX ? room.x1 : room.z1) - 1;
                for (int t = from; t <= to; t++) {
                    int lx = alongX ? t : side == Direction.EAST ? room.x0 : room.x1;
                    int lz = alongX ? side == Direction.SOUTH ? room.z0 : room.z1 : t;
                    double distance = Math.hypot(lx - tx, lz - tz) + of(ox + lx, oz + lz, 901) % 5;
                    if (distance >= score || !fits(tile, lx, lz, side)) continue;
                    score = distance;
                    best = new Door(ox + lx, floors[storey] + room.floor + 1, oz + lz, side, exit);
                }
            }
        }
        // Cannot happen with sensible styles, but a broken doorway is better than a broken world.
        return best != null ? best : new Door(px, floors[storey] + 1, pz, Direction.SOUTH, exit);
    }

    private boolean fits(FloorPlan.Tile tile, int lx, int lz, Direction side) {
        int ax = side.getStepZ() == 0 ? 0 : 1, az = 1 - ax;
        for (int a = -1; a <= 1; a++) {
            int x = lx + ax * a, z = lz + az * a, wx = x - side.getStepX(), wz = z - side.getStepZ();
            if (tile.isClear(x, z)) return false;
            if (wx >= 0 && wz >= 0 && wx < tile.size() && wz < tile.size() ? tile.opening(wx, wz) >= 0 : wx >= tile.size() || wz >= tile.size()) return false;
            for (int out = 1; out <= 3; out++) {
                int fx = x + side.getStepX() * out, fz = z + side.getStepZ() * out;
                if (fx < 1 || fz < 1 || fx >= tile.size() || fz >= tile.size() || tile.room(fx, fz) != tile.room(lx, lz) || tile.rise(fx, fz) > 0) return false;
            }
        }
        return true;
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        return stand(of(cx, cz, 902) % plans.length, cx, cz);
    }

    @Override
    List<Spot> stands(int cx, int cz) {
        List<Spot> spots = new ArrayList<>();
        for (int storey = 0; storey < plans.length; storey++) {
            Spot spot = stand(storey, cx, cz);
            if (spot != null) spots.add(spot);
        }
        return spots;
    }

    @Nullable Spot stand(int storey, int cx, int cz) {
        FloorPlan plan = plans[storey];
        int px = cx * SITE + SITE / 2, pz = cz * SITE + SITE / 2;
        FloorPlan.Tile tile = plan.at(px, pz);
        FloorPlan.Room room = tile.room(plan.local(px), plan.local(pz));
        if (room == null || room.tower) return null;
        int x = room.midX(), z = room.midZ();
        if (!tile.isClear(x, z) || tile.rise(x, z) > 0) return null;
        return new Spot(px - plan.local(px) + x, floors[storey] + room.floor + 1, pz - plan.local(pz) + z);
    }

    static BlockState slab(Block block, boolean top) {
        return block.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE,
                top ? net.minecraft.world.level.block.state.properties.SlabType.TOP : net.minecraft.world.level.block.state.properties.SlabType.BOTTOM);
    }
}
