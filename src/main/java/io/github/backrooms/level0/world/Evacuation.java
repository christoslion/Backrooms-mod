package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Set;

import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Level 7.6: the inside of a cruise ship that is far too long. Its decks are gone, and somebody has built platforms of shelves instead. */
final class Evacuation extends Sea {
    private static final int SURFACE = 20, STEP = 18, HIGHEST = 48;
    private static final int HULL = 216;

    Evacuation(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.EVACUATION, seed, features, placement, SURFACE);
    }

    @Override
    BlockState frame() {
        return state(RUSTED_HULL);
    }

    @Override
    int seabed(int x, int z) {
        return SURFACE - 5 - (int) (Noise.smooth(this, x, z, 19, 590) * 6.0);
    }

    /** The middle of a platform, how high it is, and how far it reaches. */
    private record Platform(int x, int y, int z, int w, int d) {}

    private Platform platform(int px, int pz) {
        int h = of(px, pz, 591);
        int y = SURFACE + 3 + (int) Math.round(Noise.smooth(this, px * STEP, pz * STEP, 74, 592) * (HIGHEST - SURFACE - 10) + h % 4);
        return new Platform(px * STEP + 9 + h / 4 % 5 - 2, y, pz * STEP + 9 + h / 20 % 5 - 2, 3 + h / 100 % 3, 3 + h / 300 % 3);
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        int bed = seabed(x, z), across = Math.floorMod(z, HULL) - HULL / 2;
        column[0] = BEDROCK;
        fill(column, 1, bed + 1, state(RUSTED_HULL));
        fill(column, bed + 1, SURFACE + 1, WATER);
        hull(column, x, z, across);
        int px = Math.floorDiv(x, STEP), pz = Math.floorDiv(z, STEP);
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) platform(column, x, z, px + a, pz + b);
        }
    }

    /** Ribs, plates with cracks in them, and a roof with the sky in it. */
    private void hull(BlockState[] column, int x, int z, int across) {
        int top = column.length - 2;
        column[top + 1] = BEDROCK;
        boolean gap = Noise.rough(this, x, z, 30, 593) > 0.63;
        fill(column, top - 2, top + 1, gap ? state(ModBlocks.FOG_BANK) : state(RUSTED_HULL));
        boolean rib = Math.floorMod(x, 24) < 2;
        // The roof curves down towards the sides, and the bulkheads between two halls have holes in them.
        int curve = top - 2 - Math.max(0, Math.abs(across) - 60) / 2;
        if (rib) fill(column, Math.max(SURFACE + 24, curve - 3), top, state(RUSTED_HULL));
        else if (!gap) fill(column, curve, top, state(RUSTED_HULL));
        if (Math.abs(across) >= HULL / 2 - 1 && Math.floorMod(x, 60) > 30) fill(column, 1, top, state(RUSTED_HULL));
    }

    private void platform(BlockState[] column, int x, int z, int px, int pz) {
        Platform p = platform(px, pz);
        int dx = x - p.x, dz = z - p.z;
        bridge(column, x, z, p, platform(px + 1, pz), true);
        bridge(column, x, z, p, platform(px, pz + 1), false);
        if (Math.abs(dx) > p.w || Math.abs(dz) > p.d) return;
        boolean edge = Math.abs(dx) == p.w || Math.abs(dz) == p.d, corner = Math.abs(dx) == p.w && Math.abs(dz) == p.d;
        column[p.y] = state((x + z) % 5 == 0 ? Blocks.SPRUCE_PLANKS : WET_PLANKS);
        if (corner) fill(column, seabed(x, z), p.y, state(RUSTED_HULL));
        // Nobody has to stay in the water: every platform has a ladder.
        if (dx == -p.w && dz == 0) {
            for (int y = seabed(x, z) + 1; y <= p.y; y++) column[y] = y <= SURFACE ? wet(Blocks.LADDER).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, Direction.WEST) : facing(Blocks.LADDER, Direction.WEST);
        }
        if (dx == 1 - p.w && dz == 0) fill(column, seabed(x, z), p.y, state(Blocks.STRIPPED_SPRUCE_LOG));
        if (edge || sites().at(Math.floorDiv(p.x, SITE), Math.floorDiv(p.z, SITE)) != null || Math.abs(dx) < 2 || Math.abs(dz) < 2) return;
        // Shelves, most of them empty, stacked higher than is wise.
        int roll = of(x, z, 594) % 100;
        if (Math.abs(dz) == p.d - 1 && roll < 75) {
            int high = 1 + of(px, pz, 595) % 4;
            for (int k = 0; k < high; k++) column[p.y + 1 + k] = facing(DUSTY_BOOKCASE, dz > 0 ? Direction.NORTH : Direction.SOUTH).setValue(SearchableBlock.SEARCHED, roll % 7 != k);
        } else if (roll > 92) {
            column[p.y + 1] = facing(roll > 96 ? ModBlocks.SUPPLY_CRATE : VELVET_ARMCHAIR, SIDES[roll % 4]);
            if (roll > 96) column[p.y + 1] = column[p.y + 1].setValue(SearchableBlock.SEARCHED, false);
        }
    }

    /** Stairs or planks between the edges of two platforms. */
    private void bridge(BlockState[] column, int x, int z, Platform a, Platform b, boolean alongX) {
        int from = alongX ? a.x + a.w + 1 : a.z + a.d + 1, to = alongX ? b.x - b.w - 1 : b.z - b.d - 1;
        int at = alongX ? x : z, middle = alongX ? Math.clamp(a.z, b.z - b.d + 1, b.z + b.d - 1) : Math.clamp(a.x, b.x - b.w + 1, b.x + b.w - 1);
        int off = (alongX ? z : x) - middle;
        if (at < from || at > to || Math.abs(off) > 1) return;
        int length = to - from + 1, rise = b.y - a.y;
        // Steep at the ends and flat in the middle would be a ladder. This is as even as blocks allow.
        int step = (int) Math.round((at - from + 1) * rise / (double) (length + 1)), y = a.y + step;
        int before = a.y + (int) Math.round((at - from) * rise / (double) (length + 1));
        if (y != before || at == from && rise < 0) {
            Direction up = alongX ? rise > 0 ? Direction.EAST : Direction.WEST : rise > 0 ? Direction.SOUTH : Direction.NORTH;
            column[y] = facing(Blocks.SPRUCE_STAIRS, up);
            if (rise < 0) column[y] = state(WET_PLANKS);
        } else {
            column[y] = state(WET_PLANKS);
        }
        if (Math.abs(off) == 1 && Math.floorMod(at, 4) == 0 && rise == 0) column[y + 1] = axis(BALCONY_RAILING, alongX);
    }

    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        int px = Math.floorDiv(cx * SITE + 8, STEP), pz = Math.floorDiv(cz * SITE + 8, STEP);
        Platform p = platform(px, pz);
        // At one end, looking along the platform. Nothing else stands on it then, but the bridges stay free.
        return new Door(p.x + 1, p.y + 1, p.z - p.d + 1, Direction.SOUTH, exit);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        int px = Math.floorDiv(cx * SITE + 8, STEP), pz = Math.floorDiv(cz * SITE + 8, STEP);
        Platform p = platform(px, pz);
        return sites().at(cx, cz) != null ? null : new Spot(p.x, p.y + 1, p.z);
    }
}
