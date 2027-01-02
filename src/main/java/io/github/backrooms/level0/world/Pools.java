package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.world.Sea.WATER;
import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Set;

import io.github.backrooms.level0.block.GlowBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/**
 * Sublimity, better known as the Poolrooms: white tiles and lukewarm water on two storeys, without an end and without
 * anybody in it. Pillars that carry nothing, stairs that go down into the dark, and slides.
 */
final class Pools extends Indoor {
    private static final FloorPlan.Style LOWER = new FloorPlan.Style(104, 10, 4, 26, 46, 2, true, 88, 24), UPPER = new FloorPlan.Style(104, 12, 5, 30, 38, 1, true, 88, 24);
    /** How deep the darkest water is. */
    private static final int DEEP = 11;

    enum Kind { CANAL, SHALLOWS, PILLARS, BASIN, WELL, ARCHES, STEPS, SLIDES, SKYLIGHT, LOUNGE }

    Pools(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.SUBLIMITY, seed, features, placement, 30, 20, LOWER, UPPER);
    }

    static Kind kind(FloorPlan.Room room) {
        if (room.street) return Kind.CANAL;
        int roll = room.roll(3, 100), side = Math.min(room.width(), room.depth());
        if (side < 9) return roll < 50 ? Kind.SHALLOWS : roll < 78 ? Kind.ARCHES : Kind.LOUNGE;
        if (side >= 15 && roll < 30) return Kind.SLIDES;
        return roll < 44 ? Kind.PILLARS : roll < 58 ? Kind.BASIN : roll < 68 ? Kind.WELL : roll < 79 ? Kind.STEPS : roll < 90 ? Kind.SKYLIGHT : Kind.ARCHES;
    }

    @Override
    int height(int storey, FloorPlan.Room room) {
        int most = gap - 3 - 2;
        if (room.street) return 4 + room.roll(4, 3);
        return Math.min(most, switch (kind(room)) {
            case SLIDES, SKYLIGHT, STEPS -> 13;
            case LOUNGE, SHALLOWS -> 4 + room.roll(4, 3);
            default -> 6 + room.roll(4, 7);
        });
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

    @Override
    BlockState ceiling(Cell cell) {
        int x = Math.floorMod(cell.dx(), 7), z = Math.floorMod(cell.dz(), 5);
        // Light comes from odd places. In some rooms it does not come at all.
        boolean lit = cell.room.roll(9, 10) > 1 || cell.room.street;
        return state(lit && x < 2 && z == 0 && kind(cell.room) != Kind.WELL ? POOL_LIGHT : POOL_TILE);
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

    @Override
    void paint(BlockState[] column, int x, int z) {
        super.paint(column, x, z);
        // The deep ends reach below what the building needs, so there has to be something around them.
        int base = floorY(0);
        if (column[base - 2].is(Blocks.BEDROCK)) column[base - 2] = state(POOL_TILE);
        for (int y = 1; y < base - 1; y++) if (column[y].isAir()) column[y] = state(POOL_TILE);
        column[0] = BEDROCK;
    }

    /** Water from just below the floor down, with tiles underneath. Never through the storey below. */
    private void water(BlockState[] column, Cell cell, int depth) {
        int most = cell.storey == 0 ? cell.floor - 14 : gap - 3 - height(0, roomBelow(cell)) - 4;
        int deep = Math.clamp(depth, 1, Math.max(1, most));
        for (int k = 0; k < deep; k++) column[cell.floor - k] = WATER;
        column[cell.floor - deep] = state(deep > 4 && cell.roll(801, 23) == 0 ? POOL_LIGHT : deep > 2 ? BLUE_POOL_TILE : POOL_TILE);
    }

    private FloorPlan.Room roomBelow(Cell cell) {
        FloorPlan.Room below = roomAt(0, cell.x, cell.z);
        return below == null ? cell.room : below;
    }

    @Override
    void dress(BlockState[] column, Cell cell) {
        FloorPlan.Room room = cell.room;
        int high = cell.ceiling - cell.stand, dx = cell.dx(), dz = cell.dz(), edge = cell.edge();
        boolean clear = cell.clear, shelf = edge == 0 && room.roll(5, 3) == 0;
        switch (kind(room)) {
            case CANAL -> {
                if (!clear) water(column, cell, 1);
                int at = room.width() > room.depth() ? cell.lx : cell.lz;
                if (at % 11 == 3 || at % 17 == 8) fill(column, cell.stand + Math.max(3, high - 2 + Math.min(1, edge)), cell.ceiling, state(POOL_TILE));
            }
            case SHALLOWS -> {
                if (!clear && !shelf) water(column, cell, 1);
            }
            case PILLARS -> {
                // Far more, and far thicker, than any roof would need.
                int step = 5 + room.roll(6, 4), px = Math.floorMod(dx + 2, step), pz = Math.floorMod(dz + 2, step + 1), wide = 1 + room.roll(10, 2);
                if (!clear && edge > 1 && px < wide && pz < wide) fill(column, cell.floor - 1, cell.ceiling, state(room.roll(11, 4) == 0 ? BLUE_POOL_TILE : POOL_TILE));
                else if (!clear) water(column, cell, 1 + Math.min(2, edge / 3));
            }
            case BASIN -> {
                double d = Math.hypot(dx * 2.0 / room.width(), dz * 2.0 / room.depth());
                if (clear) return;
                if (d < 0.86) water(column, cell, 1 + (int) ((0.86 - d) * 9.0));
                else if (d < 0.98) column[cell.floor] = state(POOL_MOSAIC);
            }
            case WELL -> {
                if (clear || edge < 2) return;
                // Nobody has found out how deep these are. The light does not reach that far.
                water(column, cell, cell.storey == 0 ? DEEP + 4 : 3);
                if (edge == 2 && cell.roll(802, 7) == 0) column[cell.stand] = state(Blocks.IRON_BARS);
            }
            case ARCHES -> {
                int at = room.width() > room.depth() ? cell.lx : cell.lz, across = room.width() > room.depth() ? Math.min(cell.north, cell.south) : Math.min(cell.west, cell.east);
                if (!clear) water(column, cell, 1);
                if (Math.floorMod(at, 4) == 1) {
                    fill(column, Math.min(cell.ceiling, cell.stand + Math.max(3, Math.min(high, 3 + across))), cell.ceiling, state(POOL_TILE));
                    if (across == 0 && !clear) fill(column, cell.floor, cell.ceiling, state(POOL_TILE));
                }
            }
            case STEPS -> {
                // Terraces that lead down into the water, and others that lead up to nothing.
                if (clear) return;
                int down = Math.min(edge, 6);
                if (room.roll(12, 2) == 0) {
                    if (down > 1) water(column, cell, down - 1);
                } else {
                    int up = Math.min(Math.min(edge, 7), high - 4);
                    fill(column, cell.stand, cell.stand + up, state(up % 2 == 0 ? POOL_TILE : BLUE_POOL_TILE));
                    if (up == 7 || up == high - 4) column[cell.stand + up - 1] = cell.roll(803, 3) == 0 ? state(POOL_LIGHT) : WATER;
                }
            }
            case SKYLIGHT -> {
                if (!clear && edge > 0) water(column, cell, 2);
                if (Math.abs(dx) < 4 && Math.abs(dz) < 3) column[cell.ceiling] = state(POOL_LIGHT);
                // An island with something green on it. Who waters it is a good question.
                double d = Math.hypot(dx - 4, dz + 4);
                if (!clear && edge > 2 && d < 2.6) {
                    column[cell.floor] = state(d < 1.5 ? Blocks.MOSS_BLOCK : POOL_TILE);
                    if (d < 0.5) fill(column, cell.stand, cell.stand + 4, state(Blocks.JUNGLE_LOG));
                    else if (d < 1.5) column[cell.stand] = state(cell.roll(804, 2) == 0 ? Blocks.FERN : Blocks.MOSS_CARPET);
                }
                if (edge > 1 && d < 3.1 && high > 9) column[cell.stand + 4] = Blocks.JUNGLE_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
            }
            case SLIDES -> slides(column, cell, high);
            case LOUNGE -> {
                if (!clear && edge == 0 && cell.along() % 3 == 1) column[cell.stand] = facing(Blocks.SMOOTH_QUARTZ_STAIRS, cell.inwards().getOpposite());
                else if (!clear && edge == 0 && cell.along() % 9 == 3) column[cell.stand] = state(ModBlocks.PLANTER);
            }
        }
    }

    /** A tower in one corner with a ladder, and slides down into the water on two sides of it. */
    private void slides(BlockState[] column, Cell cell, int high) {
        FloorPlan.Room room = cell.room;
        boolean east = room.roll(13, 2) == 0, south = room.roll(14, 2) == 0;
        // From the tower's corner: u and v grow towards the other side of the room.
        int u = (east ? cell.east : cell.west) - 1, v = (south ? cell.south : cell.north) - 1, top = Math.min(8, high - 4);
        Direction out = east ? Direction.WEST : Direction.EAST, along = south ? Direction.NORTH : Direction.SOUTH;
        boolean free = !isDoorstep(cell.x, cell.z, cell.stand, 4);
        int first = u - 3, second = v - 3;
        if (free && u >= 0 && v >= 0 && u < 3 && v < 3) {
            fill(column, cell.stand, cell.stand + top, state(u == 1 && v == 1 ? BLUE_POOL_TILE : POOL_TILE));
            if (u == 0 && v == 0) return;
            return;
        }
        // The ladder leans against the wall side of the tower, where nobody swims.
        if (free && v == -1 && u == 1) {
            for (int k = 0; k < top; k++) column[cell.stand + k] = facing(Blocks.LADDER, along.getOpposite());
            return;
        }
        if (free && v == 1 && first >= 0 && first < top) {
            fill(column, cell.stand, cell.stand + top - 1 - first, state(POOL_TILE));
            column[cell.stand + top - 1 - first] = facing(room.roll(15, 2) == 0 ? RED_SLIDE : YELLOW_SLIDE, out);
            return;
        }
        if (free && u == 1 && second >= 0 && second < top) {
            fill(column, cell.stand, cell.stand + top - 1 - second, state(POOL_TILE));
            column[cell.stand + top - 1 - second] = facing(BLUE_SLIDE, along);
            return;
        }
        if (!cell.clear && cell.edge() > 0) water(column, cell, first >= top || second >= top ? 3 : 2);
    }
}
