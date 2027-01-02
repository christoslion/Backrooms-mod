package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;

/** Level 6.31, behind the veil: white halls that are far too large, where the architecture has stopped meaning anything. */
final class Veil extends Indoor {
    private static final FloorPlan.Style CONCOURSES = new FloorPlan.Style(112, 11, 8, 40, 52, 3, false, 96);

    enum Kind { PASSAGE, EMPTY, VEILS, STAIRS, TERRACES, POOL, GARDEN }

    Veil(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.PIERCE_THE_VEIL, seed, features, placement, 20, 36, CONCOURSES);
    }

    static Kind kind(FloorPlan.Room room) {
        if (room.street) return Kind.PASSAGE;
        int roll = room.roll(3, 100);
        if (room.area() < 180) return roll < 50 ? Kind.VEILS : roll < 75 ? Kind.EMPTY : Kind.GARDEN;
        return roll < 24 ? Kind.VEILS : roll < 50 ? Kind.STAIRS : roll < 74 ? Kind.TERRACES : roll < 88 ? Kind.POOL : Kind.GARDEN;
    }

    @Override
    int height(int storey, FloorPlan.Room room) {
        return room.street ? 7 + room.roll(4, 8) : Math.min(30, 6 + room.roll(4, 6) + (int) Math.sqrt(room.area()) / 2);
    }

    @Override
    BlockState wall(int storey, FloorPlan.Room room, int height, int x, int z) {
        return state(VANTAWHITE);
    }

    @Override
    BlockState floor(Cell cell) {
        return state(VANTAWHITE);
    }

    @Override
    BlockState ceiling(Cell cell) {
        return state(VANTAWHITE);
    }

    @Override
    Block filler() {
        return VANTAWHITE;
    }

    @Override
    Block stairs(int storey) {
        return Blocks.QUARTZ_STAIRS;
    }

    @Override
    BlockState railing(boolean alongX) {
        return AIR;
    }

    @Override
    BlockState frame() {
        return state(Blocks.SMOOTH_QUARTZ);
    }

    @Override
    void light(BlockState[] column, Cell cell) {}

    @Override
    void dress(BlockState[] column, Cell cell) {
        int high = cell.ceiling - cell.stand, dx = cell.dx(), dz = cell.dz();
        FloorPlan.Room room = cell.room;
        switch (kind(room)) {
            case PASSAGE -> {
                // Arches, at distances that do not repeat.
                int at = room.width() > room.depth() ? cell.lx : cell.lz;
                if (at % 13 == 4 || at % 17 == 9) fill(column, cell.stand + Math.max(4, high - 3 + Math.min(2, cell.edge())), cell.ceiling, state(VANTAWHITE));
            }
            case EMPTY -> {
                if (!cell.clear && dx == 2 && dz == 2) column[cell.stand] = facing(ModBlocks.OFFICE_CHAIR, Direction.NORTH);
            }
            case VEILS -> {
                // Sheets that hang all the way down. Something can stand behind any of them.
                boolean alongX = room.roll(5, 2) == 0;
                int row = alongX ? dz : dx, run = alongX ? dx : dz;
                if (cell.edge() > 0 && Math.floorMod(row, 4) == 2 && Math.floorMod(run + row, 9) < 6) fill(column, cell.stand + (cell.roll(550, 5) == 0 ? 1 : 0), cell.ceiling, axis(HANGING_VEIL, alongX));
            }
            case STAIRS -> flights(column, cell, high);
            case TERRACES -> {
                if (cell.clear) return;
                // Platforms on top of each other, each smaller than the last.
                int level = Math.min(Math.min(cell.edge() - 1, 7), high - 4);
                if (level > 0) fill(column, cell.stand, cell.stand + level, state(level % 2 == 0 ? VANTAWHITE : Blocks.SMOOTH_QUARTZ));
            }
            case POOL -> {
                double d = Math.hypot((dx - 1) * 1.3, dz + 1);
                if (!cell.clear && cell.edge() > 2 && d < Math.min(room.width(), room.depth()) / 2.5) {
                    column[cell.floor] = state(Blocks.WATER);
                    column[cell.floor - 1] = state(Blocks.WATER);
                    column[cell.floor - 2] = state(VANTAWHITE);
                }
            }
            case GARDEN -> {
                if (cell.clear || cell.edge() < 2) return;
                int x = Math.floorMod(dx, 5), z = Math.floorMod(dz, 7);
                if (x == 2 && z < 5) {
                    column[cell.floor] = state(Blocks.WATER);
                } else if ((x == 1 || x == 3) && z < 5) {
                    column[cell.floor] = Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7);
                    column[cell.stand] = (room.roll(6, 2) == 0 ? Blocks.WHEAT : Blocks.POTATOES).defaultBlockState().setValue(BlockStateProperties.AGE_7, 4 + cell.roll(551, 4));
                } else if (x == 0 && z == 5) {
                    column[cell.stand] = facing(ModBlocks.SUPPLY_CRATE, Direction.NORTH).setValue(SearchableBlock.SEARCHED, cell.roll(552, 2) == 0);
                }
            }
        }
    }

    /** Stairs that lead up to nothing, and others that hang from the ceiling for whoever walks there. */
    private void flights(BlockState[] column, Cell cell, int high) {
        int px = Math.floorDiv(cell.dx() + 40, 9), pz = Math.floorDiv(cell.dz() + 40, 5), x = Math.floorMod(cell.dx() + 40, 9), z = Math.floorMod(cell.dz() + 40, 5);
        int roll = of(px + cell.room.hash, pz, 553) % 100;
        if (roll > 62 || z > 1 || cell.edge() < 1) return;
        int step = Math.min(x + 1, high - 3);
        if (roll % 2 == 0) {
            if (cell.clear) return;
            fill(column, cell.stand, cell.stand + step - 1, state(VANTAWHITE));
            column[cell.stand + step - 1] = facing(Blocks.QUARTZ_STAIRS, Direction.EAST);
        } else if (high > 9) {
            fill(column, cell.ceiling - Math.min(step, high - 4) + 1, cell.ceiling, state(VANTAWHITE));
            column[cell.ceiling - Math.min(step, high - 4)] = facing(Blocks.QUARTZ_STAIRS, Direction.EAST).setValue(BlockStateProperties.HALF, Half.TOP);
        }
    }

    @Override
    List<Resident> residents(int chunkX, int chunkZ) {
        List<Resident> found = new ArrayList<>();
        Spot spot = stand(0, chunkX, chunkZ);
        if (spot == null || spot.x() >> 4 != chunkX || spot.z() >> 4 != chunkZ) return found;
        FloorPlan.Room room = roomAt(0, spot.x(), spot.z());
        if (room != null && kind(room) == Kind.VEILS) found.add(new Resident(ModEntities.VEILED, spot.x(), spot.y(), spot.z(), of(chunkX, chunkZ, 554) % 360));
        return found;
    }
}
