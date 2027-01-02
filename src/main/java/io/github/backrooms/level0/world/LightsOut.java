package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Set;

import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Level 6: tight corridors of cold concrete on two storeys, and no light at all. What stands around is there to be walked into. */
final class LightsOut extends Indoor {
    private static final FloorPlan.Style HALLWAYS = new FloorPlan.Style(64, 4, 2, 76, 12, 2, true, 12);

    LightsOut(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.LEVEL_6, seed, features, placement, 14, 11, HALLWAYS, HALLWAYS);
    }

    @Override
    int height(int storey, FloorPlan.Room room) {
        if (room.tower) return gap - 3;
        // Low enough to touch, but never so low that nobody can climb the steps to a door that is higher.
        return Math.max(4 - room.floor, room.street ? 2 + room.roll(4, 2) : room.area() > 90 ? 6 : 3 + room.roll(4, 2));
    }

    @Override
    BlockState wall(int storey, FloorPlan.Room room, int height, int x, int z) {
        return state(percent(x, z * 8 + height, 500, 5) ? ModBlocks.CRACKED_CONCRETE : COLD_CONCRETE);
    }

    @Override
    BlockState floor(Cell cell) {
        return state(cell.roll(501, 14) == 0 ? ModBlocks.WET_CONCRETE : COLD_CONCRETE);
    }

    @Override
    BlockState ceiling(Cell cell) {
        return state(COLD_CONCRETE);
    }

    @Override
    Block filler() {
        return COLD_CONCRETE;
    }

    @Override
    Block stairs(int storey) {
        return Blocks.POLISHED_DEEPSLATE_STAIRS;
    }

    @Override
    BlockState railing(boolean alongX) {
        return axis(ModBlocks.CONCRETE_BARRIER, alongX);
    }

    @Override
    BlockState frame() {
        return state(ModBlocks.CORRUGATED_METAL);
    }

    /** The way on is always further down. */
    @Override
    int storeyOf(Sites.@Nullable Exit exit, int cx, int cz) {
        return exit != null && exit.kind() == Sites.Kind.MAIN ? 0 : of(cx, cz, 502) % 2;
    }

    @Override
    void light(BlockState[] column, Cell cell) {}

    @Override
    void dress(BlockState[] column, Cell cell) {
        // Fittings that have not worked for a long time.
        if (cell.dx() == 0 && Math.floorMod(cell.dz(), 9) == 0 && cell.ceiling - cell.stand > 2) column[cell.ceiling - 1] = axis(ModBlocks.RECESSED_LIGHT, true).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT, false);
        if (cell.clear) return;
        int roll = cell.roll(503, 1000);
        if (cell.edge() == 0) {
            if (roll < 14) column[cell.stand] = facing(ModBlocks.SUPPLY_CRATE, cell.inwards()).setValue(SearchableBlock.SEARCHED, roll < 5);
            else if (roll < 24) column[cell.stand] = facing(ModBlocks.STEEL_LOCKER, cell.inwards()).setValue(SearchableBlock.SEARCHED, roll < 19);
            else if (roll < 34) column[cell.stand] = facing(ModBlocks.OVERTURNED_CHAIR, cell.inwards());
            else if (roll < 50 && cell.ceiling - cell.stand > 2) column[cell.ceiling - 1] = state(Blocks.COBWEB);
            else if (roll < 60) column[cell.stand] = facing(ModBlocks.FILING_CABINET, cell.inwards()).setValue(SearchableBlock.SEARCHED, roll < 56);
        } else if (roll < 12) {
            column[cell.stand] = state(ModBlocks.REBAR);
        } else if (roll < 22) {
            column[cell.stand] = state(ModBlocks.PUDDLE);
        } else if (roll < 27) {
            column[cell.stand] = facing(ModBlocks.OFFICE_DESK, cell.inwards());
        }
    }
}
