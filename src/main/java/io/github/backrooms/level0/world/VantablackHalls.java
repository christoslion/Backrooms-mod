package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Set;

import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 6.3. All of it is painted in a black that swallows light. Here and there the ceiling is missing, and there is a sky. */
final class VantablackHalls extends Indoor {
    private static final FloorPlan.Style HALLS = new FloorPlan.Style(80, 5, 4, 54, 34, 3, false, 42);

    VantablackHalls(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.VANTABLACK, seed, features, placement, 24, 30, HALLS);
    }

    /** Whether the ceiling of this room has come down. */
    private static boolean hasSky(FloorPlan.Room room) {
        return room.area() > 50 && room.roll(5, 100) < 26;
    }

    private static boolean isRotten(FloorPlan.Room room) {
        return !room.street && !hasSky(room) && room.roll(6, 100) < 22;
    }

    @Override
    int height(int storey, FloorPlan.Room room) {
        return hasSky(room) ? 20 : room.street ? 3 + room.roll(4, 5) : 3 + room.roll(4, 9);
    }

    @Override
    BlockState wall(int storey, FloorPlan.Room room, int height, int x, int z) {
        if (isRotten(room) && Noise.rough(this, x, z + height * 3, 7, 540) > 0.52) return state(ROTTEN_PAINT);
        return state(VANTABLACK);
    }

    @Override
    BlockState floor(Cell cell) {
        // Where people have always walked, the paint has come off. There is no other way to see the floor.
        if (cell.clear && cell.roll(548, 100) < 24) return state(Blocks.POLISHED_BLACKSTONE);
        return state(isRotten(cell.room) && Noise.rough(this, cell.x, cell.z, 7, 541) > 0.5 ? ROTTEN_PAINT : VANTABLACK);
    }

    @Override
    BlockState ceiling(Cell cell) {
        return state(VANTABLACK);
    }

    @Override
    Block filler() {
        return VANTABLACK;
    }

    @Override
    Block stairs(int storey) {
        return Blocks.POLISHED_BLACKSTONE_STAIRS;
    }

    @Override
    BlockState railing(boolean alongX) {
        return AIR;
    }

    @Override
    BlockState frame() {
        return state(ModBlocks.VOIDSTONE);
    }

    @Override
    void light(BlockState[] column, Cell cell) {}

    @Override
    void dress(BlockState[] column, Cell cell) {
        FloorPlan.Room room = cell.room;
        if (hasSky(room)) {
            sky(column, cell);
        } else if (room.area() > 120 && !cell.clear && cell.edge() >= 2) {
            // Blocks to climb, of every height, that cannot be seen until one walks into them.
            int px = Math.floorDiv(cell.dx(), 3), pz = Math.floorDiv(cell.dz(), 3), roll = of(px + room.hash, pz, 542) % 100;
            if (roll < 26) fill(column, cell.stand, Math.min(cell.ceiling - 2, cell.stand + 1 + roll % 4), state(VANTABLACK));
        }
        if (cell.clear || !column[cell.stand].isAir()) return;
        int roll = cell.roll(543, 1000);
        if (cell.edge() == 0 && roll < 9) column[cell.stand] = facing(ModBlocks.SUPPLY_CRATE, cell.inwards()).setValue(SearchableBlock.SEARCHED, roll < 3);
    }

    /** A ragged hole, clouds, and a moon that never moves. */
    private void sky(BlockState[] column, Cell cell) {
        int y = cell.room.floor + floorY(0) + 1, rim = 5 + cell.room.roll(7, 3);
        if (cell.edge() < 1 + (Noise.smooth(this, cell.x, cell.z, 5, 544) > 0.5 ? 1 : 0)) {
            // What is left of the ceiling.
            fill(column, y + rim, cell.ceiling, state(VANTABLACK));
            return;
        }
        double moon = Math.hypot(cell.dx() - 2, cell.dz() + 1);
        boolean full = Math.min(cell.room.width(), cell.room.depth()) >= 7;
        if (full && moon < 2.4) column[cell.ceiling] = state(PALE_MOON);
        else if (Noise.rough(this, cell.x, cell.z, 9, 545) > 0.6) column[cell.ceiling - 1 - cell.roll(546, 2)] = state(Blocks.WOOL.gray());
        else if (cell.roll(547, 60) == 0) column[cell.ceiling] = state(ModBlocks.SHADED_WALL);
    }
}
