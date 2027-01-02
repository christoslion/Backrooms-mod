package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.block.SnackMachineBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 6.1: a shopping centre where every shop sells something to eat. Bright, warm, and as safe as it gets down here. */
final class Snackrooms extends Indoor {
    private static final FloorPlan.Style MALL = new FloorPlan.Style(96, 9, 7, 46, 44, 1, false, 92);

    enum Kind { CONCOURSE, FOOD_COURT, DINER, TAVERN, NOODLE_BAR, MACHINES, PANTRY, KITCHEN }

    Snackrooms(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.SNACKROOMS, seed, features, placement, 32, 15, MALL);
    }

    static Kind kind(FloorPlan.Room room) {
        int roll = room.roll(3, 100);
        if (room.street) return Kind.CONCOURSE;
        if (room.area() > 420) return Kind.FOOD_COURT;
        if (room.area() < 115) return roll < 35 ? Kind.PANTRY : roll < 65 ? Kind.KITCHEN : roll < 85 ? Kind.MACHINES : Kind.NOODLE_BAR;
        return roll < 30 ? Kind.DINER : roll < 50 ? Kind.TAVERN : roll < 70 ? Kind.NOODLE_BAR : roll < 88 ? Kind.MACHINES : Kind.PANTRY;
    }

    @Override
    int height(int storey, FloorPlan.Room room) {
        return switch (kind(room)) {
            case CONCOURSE -> 8;
            case FOOD_COURT -> 10;
            case PANTRY, KITCHEN -> 4;
            default -> 5;
        };
    }

    @Override
    BlockState wall(int storey, FloorPlan.Room room, int height, int x, int z) {
        return state(switch (kind(room)) {
            case CONCOURSE, FOOD_COURT -> height == 4 ? ORANGE_NEON : height < 1 ? SNACK_TILE : ModBlocks.PALE_WALL;
            case DINER -> height <= 1 ? CHECKER_TILE : height == 2 ? PINK_NEON : SNACK_TILE;
            case TAVERN -> (x + z) % 5 == 0 || height == 3 ? Blocks.STRIPPED_DARK_OAK_LOG : FACADE_PLASTER;
            case NOODLE_BAR -> height <= 1 ? Blocks.DYED_TERRACOTTA.red() : Blocks.STRIPPED_BAMBOO_BLOCK;
            case MACHINES -> ModBlocks.BLUE_TILE;
            default -> SNACK_TILE;
        });
    }

    @Override
    BlockState floor(Cell cell) {
        return state(switch (kind(cell.room)) {
            case CONCOURSE, FOOD_COURT -> Math.floorMod(cell.x, 6) == 0 || Math.floorMod(cell.z, 6) == 0 ? ModBlocks.BLUE_TILE : HOTEL_MARBLE;
            case DINER -> CHECKER_TILE;
            case TAVERN -> Blocks.SPRUCE_PLANKS;
            case NOODLE_BAR -> Blocks.POLISHED_BLACKSTONE;
            default -> SNACK_TILE;
        });
    }

    /** Skylights with nothing but darkness above, and daylight all the same. */
    @Override
    BlockState ceiling(Cell cell) {
        boolean pane = cell.edge() > 1 && Math.floorMod(cell.dx(), 5) != 0 && Math.floorMod(cell.dz(), 5) != 0;
        return switch (kind(cell.room)) {
            case CONCOURSE, FOOD_COURT -> state(pane ? DARK_SKYLIGHT : ModBlocks.PALE_WALL);
            case TAVERN -> state(Math.floorMod(cell.x, 4) == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.SPRUCE_PLANKS);
            case NOODLE_BAR -> state(Blocks.BAMBOO_PLANKS);
            default -> state(ModBlocks.DROP_CEILING_TILE);
        };
    }

    @Override
    Block filler() {
        return SNACK_TILE;
    }

    @Override
    BlockState threshold(int storey) {
        return state(HOTEL_MARBLE);
    }

    @Override
    Block stairs(int storey) {
        return Blocks.QUARTZ_STAIRS;
    }

    @Override
    BlockState railing(boolean alongX) {
        return axis(BALCONY_RAILING, alongX);
    }

    @Override
    BlockState frame() {
        return state(ModBlocks.CORRUGATED_METAL);
    }

    @Override
    void light(BlockState[] column, Cell cell) {}

    @Override
    void dress(BlockState[] column, Cell cell) {
        Kind kind = kind(cell.room);
        boolean lamp = cell.edge() > 0 && Math.floorMod(cell.dx(), 5) == 0 && Math.floorMod(cell.dz(), 5) == 0;
        if (lamp && kind != Kind.CONCOURSE && kind != Kind.FOOD_COURT) column[cell.ceiling - 1] = kind == Kind.TAVERN || kind == Kind.NOODLE_BAR ? state(Blocks.LANTERN).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HANGING, true) : axis(ModBlocks.RECESSED_LIGHT, true);
        if (kind == Kind.FOOD_COURT && dip(column, cell)) return;
        if (cell.clear) return;
        Direction in = cell.inwards();
        boolean wall = cell.edge() == 0 && !cell.isCorner() && !cell.isByDoor();
        switch (kind) {
            case CONCOURSE -> {
                if (wall && cell.along() % 9 == 4) machine(column, cell, in);
                else if (wall && cell.along() % 9 == 6) column[cell.stand] = facing(VELVET_ARMCHAIR, in);
                else if (cell.edge() == 2 && cell.along() % 11 == 5) column[cell.stand] = state(ModBlocks.PLANTER);
            }
            case FOOD_COURT -> {
                if (wall) {
                    if (cell.along() % 5 == 2) machine(column, cell, in);
                    else if (cell.along() % 11 < 2) column[cell.stand] = facing(FRIDGE, in).setValue(SearchableBlock.SEARCHED, cell.roll(510, 100) < 40);
                } else if (cell.edge() > 2) {
                    tables(column, cell, 5, 4);
                }
            }
            case DINER -> {
                if (wall) column[cell.stand] = cell.along() % 3 == 0 ? state(CAFETERIA_TABLE) : facing(DINER_SEAT, cell.along() % 3 == 1 ? turn(in) : turn(in).getOpposite());
                else if (cell.north == cell.room.depth() / 3 && cell.west > 1 && cell.east > 2) column[cell.stand] = state(ModBlocks.TRADE_COUNTER);
                else if (cell.north == cell.room.depth() / 3 + 1 && cell.west > 1 && cell.east > 2 && cell.lx % 2 == 0) column[cell.stand] = state(BAR_STOOL);
                else if (cell.north == cell.room.depth() / 3 - 2 && cell.west > 2 && cell.east > 3) column[cell.stand] = facing(FRIDGE, Direction.SOUTH).setValue(SearchableBlock.SEARCHED, cell.roll(511, 100) < 45);
            }
            case TAVERN -> {
                if (wall && cell.along() % 6 == 3) fill(column, cell.stand, cell.stand + 2, facing(PANTRY_SHELF, in).setValue(SearchableBlock.SEARCHED, cell.roll(512, 100) < 60));
                else if (wall && cell.along() % 13 == 6) column[cell.stand] = facing(ModBlocks.OIL_DRUM, in);
                else if (cell.edge() > 1) tables(column, cell, 5, 5);
            }
            case NOODLE_BAR -> {
                int ring = cell.edge();
                if (ring == 3 && cell.room.area() > 60) column[cell.stand] = state(ModBlocks.TRADE_COUNTER);
                else if (ring == 2 && (cell.lx + cell.lz) % 2 == 0) column[cell.stand] = state(BAR_STOOL);
                else if (ring == 5 && (cell.lx + cell.lz) % 2 == 0) column[cell.stand] = facing(Blocks.STONECUTTER, in);
                else if (wall && cell.along() % 7 == 3) column[cell.stand] = facing(PANTRY_SHELF, in).setValue(SearchableBlock.SEARCHED, cell.roll(513, 100) < 50);
            }
            case MACHINES -> {
                if (wall && cell.along() % 2 == 0) machine(column, cell, in);
                else if (cell.edge() > 2 && Math.floorMod(cell.dz() + 1, 6) == 0 && Math.floorMod(cell.dx(), 7) > 1) machine(column, cell, Direction.SOUTH);
                else if (cell.edge() > 2 && Math.floorMod(cell.dz() + 2, 6) == 0 && Math.floorMod(cell.dx(), 7) > 1) machine(column, cell, Direction.NORTH);
            }
            case PANTRY -> {
                boolean aisle = cell.edge() > 1 && Math.floorMod(cell.dx() + 2, 4) == 0 && cell.north > 1 && cell.south > 1;
                if (wall || aisle) {
                    for (int y = 0; y < 3; y++) column[cell.stand + y] = facing(PANTRY_SHELF, wall ? in : Direction.EAST).setValue(SearchableBlock.SEARCHED, y != 1 || cell.roll(514, 100) < 50);
                }
            }
            case KITCHEN -> {
                if (wall) {
                    int k = cell.along() % 6;
                    if (k == 0) column[cell.stand] = facing(FRIDGE, in).setValue(SearchableBlock.SEARCHED, cell.roll(515, 100) < 40);
                    else if (k == 2) column[cell.stand] = Blocks.WATER_CAULDRON.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LEVEL_CAULDRON, 3);
                    else if (k != 5) column[cell.stand] = state(ModBlocks.TRADE_COUNTER);
                } else if (cell.edge() > 2 && Math.floorMod(cell.dz() + 1, 4) == 0) {
                    column[cell.stand] = state(ModBlocks.LONG_TABLE);
                }
            }
        }
    }

    private static Direction turn(Direction side) {
        return side.getClockWise();
    }

    private void machine(BlockState[] column, Cell cell, Direction facing) {
        column[cell.stand] = facing(SNACK_MACHINE, facing).setValue(SnackMachineBlock.STOCK, cell.roll(516, SnackMachineBlock.FULL + 1));
    }

    /** A table with a seat on two of its sides. */
    private static void tables(BlockState[] column, Cell cell, int px, int pz) {
        int x = Math.floorMod(cell.dx() + 2, px), z = Math.floorMod(cell.dz() + 2, pz);
        if (z != 0 && z != pz) return;
        if (x == 1) column[cell.stand] = state(CAFETERIA_TABLE);
        else if (x == 0 || x == 2) column[cell.stand] = facing(DINER_SEAT, x == 0 ? Direction.EAST : Direction.WEST);
    }

    /** The round hollow in the middle of large halls: two steps down, and a bench all the way around. */
    private boolean dip(BlockState[] column, Cell cell) {
        double d = Math.hypot(cell.dx(), cell.dz());
        int radius = Math.min(7, Math.min(cell.room.width(), cell.room.depth()) / 2 - 3);
        if (radius < 4 || d > radius || cell.edge() < 2) return false;
        int down = d > radius - 1 ? 1 : 2;
        fill(column, cell.floor - down + 1, cell.stand, AIR);
        column[cell.floor - down] = state(d < 1.5 ? ModBlocks.PLANTER : ModBlocks.BLUE_TILE);
        if (d < 1.5) column[cell.floor - down] = state(HOTEL_MARBLE);
        if (d < 1.0) column[cell.floor - down + 1] = state(ModBlocks.PLANTER);
        return true;
    }

    /** The staff. */
    @Override
    List<Resident> residents(int chunkX, int chunkZ) {
        List<Resident> found = new ArrayList<>();
        Spot spot = stand(0, chunkX, chunkZ);
        if (spot != null && spot.x() >> 4 == chunkX && spot.z() >> 4 == chunkZ && percent(chunkX, chunkZ, 517, 55)) {
            found.add(new Resident(ModEntities.FACELING, spot.x(), spot.y(), spot.z(), 0.0F));
        }
        return found;
    }
}
