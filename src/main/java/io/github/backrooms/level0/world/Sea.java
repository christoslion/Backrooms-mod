package io.github.backrooms.level0.world;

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

/** A level that is mostly water. Doorways stand in small buildings of their own, above the surface or in a bubble of air below it. */
abstract class Sea extends Realm {
    static final BlockState WATER = Blocks.WATER.defaultBlockState();

    /** What one of those buildings is made of. */
    record Hut(Block wall, Block floor, Block roof, Block post) {}

    /** The highest block of water. */
    final int surface;

    Sea(Sublevel sublevel, long seed, Set<Feature> features, Placement placement, int surface) {
        super(sublevel, seed, features, placement);
        this.surface = surface;
    }

    @Override
    int reach() {
        return 14;
    }

    /** The highest solid block under the water. */
    abstract int seabed(int x, int z);

    static BlockState wet(Block block) {
        return block.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
    }

    /** Fog above the water, with a little light in it. */
    final void sky(BlockState[] column, int x, int z, int clouds, int light) {
        column[column.length - 1] = BEDROCK;
        fill(column, clouds + (int) (Noise.rough(this, x, z, 24, 560) * 2.0), column.length - 1, state(ModBlocks.FOG_BANK));
        if (light > 0 && Math.floorMod(x, 9) == 4 && Math.floorMod(z, 9) == 4) column[surface + 7] = state(ModBlocks.GLOW).setValue(GlowBlock.LIGHT, light);
    }

    /** Steps out of a doorway at positive numbers, and across it. */
    static int out(Door door, int x, int z) {
        return (x - door.x()) * door.side().getStepX() + (z - door.z()) * door.side().getStepZ();
    }

    static int across(Door door, int x, int z) {
        return (x - door.x()) * -door.side().getStepZ() + (z - door.z()) * door.side().getStepX();
    }

    /**
     * A room on posts above the water. The doorway is in its back wall, and a jetty with a ladder in front of it.
     * Returns whether this column belongs to it.
     */
    final boolean hut(BlockState[] column, int x, int z, Door door, Hut hut, boolean walls) {
        int out = out(door, x, z), across = across(door, x, z), y = door.y();
        Direction side = door.side();
        if (Math.abs(across) <= 1 && out >= 8 && out <= 12) {
            // The jetty. Its last block is a ladder down into the water.
            if (out == 12) {
                if (across == 0) fill(column, surface - 2, y, wet(Blocks.LADDER).setValue(BlockStateProperties.HORIZONTAL_FACING, side));
                for (int h = surface + 1; h < y && across == 0; h++) column[h] = facing(Blocks.LADDER, side);
                return across == 0;
            }
            column[y - 1] = state(hut.floor);
            if (out == 11) fill(column, seabed(x, z), y - 1, state(hut.post));
            return true;
        }
        if (out < -1 || out > 7 || Math.abs(across) > 4) return false;
        boolean edge = out == -1 || out == 7 || Math.abs(across) == 4, corner = (out == -1 || out == 7) && Math.abs(across) == 4;
        if (corner) fill(column, seabed(x, z), y - 1, state(hut.post));
        column[y - 1] = state(hut.floor);
        fill(column, y, y + 4, AIR);
        column[y + 4] = state(hut.roof);
        if (!walls) {
            if (corner) fill(column, y, y + 4, state(hut.post));
            return true;
        }
        if (edge) {
            fill(column, y, y + 4, state(hut.wall));
            if (out == 7 && Math.abs(across) <= 1) fill(column, y, y + 3, AIR);
            else if (!corner && out == 3 || out == 7 && Math.abs(across) == 3) column[y + 1] = column[y + 2] = state(Blocks.GLASS);
        } else if (out == 3 && across == 0) {
            column[y + 3] = state(Blocks.LANTERN).setValue(BlockStateProperties.HANGING, true);
        }
        return true;
    }

    /** A dome of glass full of air. The way in is a hole in its floor. */
    final boolean bell(BlockState[] column, int x, int z, Door door) {
        int out = out(door, x, z), across = across(door, x, z), y = door.y();
        double flat = Math.hypot(out - 3, across);
        if (flat > 6.4) return false;
        int high = (int) Math.round(Math.sqrt(Math.max(0.0, 6.4 * 6.4 - flat * flat)) * 0.9);
        boolean hole = Math.abs(out - 5) <= 1 && Math.abs(across) <= 1;
        fill(column, y - 1, y + high + 1, flat > 5.4 ? state(Blocks.GLASS) : AIR);
        column[y + high] = state(Blocks.GLASS);
        if (!hole) column[y - 1] = state(RUSTED_HULL);
        else column[y - 1] = WATER;
        if (Math.abs(flat - 5.9) < 0.6 && Math.floorMod(out + across, 5) == 0) fill(column, seabed(x, z), y - 1, state(RUSTED_HULL));
        if (out == 5 && across == 3) column[y] = state(Blocks.LANTERN);
        if (out == 2 && across == -3) column[y] = facing(ModBlocks.SUPPLY_CRATE, door.side()).setValue(io.github.backrooms.level0.block.SearchableBlock.SEARCHED, false);
        return true;
    }

    /** Bones. Large ones: a spine along x or z with ribs, as if something had lain down here. */
    final void skeleton(BlockState[] column, int x, int z, int tile, int salt, boolean afloat) {
        int tx = Math.floorDiv(x, tile), tz = Math.floorDiv(z, tile), h = of(tx, tz, salt);
        if (h % 100 > 55) return;
        int cx = tx * tile + tile / 2 + h / 100 % 12 - 6, cz = tz * tile + tile / 2 + h / 1200 % 12 - 6, length = 14 + h / 14400 % 14;
        boolean alongX = h / 7 % 2 == 0;
        int run = alongX ? x - cx : z - cz, off = Math.abs(alongX ? z - cz : x - cx);
        if (Math.abs(run) > length || off > 7) return;
        int base = afloat ? 30 + h / 31 % (surface - 60) : seabed(cx, cz) + 1;
        double size = 1.0 - Math.abs(run) / (double) (length + 4);
        int arch = (int) Math.round(7 * size);
        BlockState bone = Blocks.BONE_BLOCK.defaultBlockState();
        if (off <= (run > length - 5 ? 2 : 0)) put(column, base + arch + 1, bone);
        if (run > length - 5 && off <= 2) put(column, base + arch, bone);
        if (Math.floorMod(run, 3) == 0 && off > 0 && off <= arch) {
            int y = base + (int) Math.round(Math.sqrt(Math.max(0, arch * arch - off * off)));
            put(column, y, bone);
            if (off == arch) for (int k = Math.max(1, base - (afloat ? 0 : 1)); k < y; k++) put(column, k, bone);
            else put(column, y - 1, bone);
        }
    }
}
