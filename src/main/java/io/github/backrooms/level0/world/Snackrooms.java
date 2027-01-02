package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;


import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.block.SnackMachineBlock;
import io.github.backrooms.level0.entity.Survivor;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/**
 * Level 6.1, the Snackrooms: six rooms around a food court. Bright, warm, and as safe as it gets down here. People
 * have found out, and stayed.
 */
final class Snackrooms extends Interior {
    private static final int HIGH = 9, LOW = 5;

    enum Room { COURT, KITCHEN, TAVERN, DINER, PANTRY, ARCADE, BEDS }

    Snackrooms(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.SNACKROOMS, seed, features, placement, 38, 26, 32);
        way(0, 26, Direction.NORTH, Sites.Kind.RETURN, Sublevel.LEVEL_6);
        // For those who have rested enough.
        way(0, -26, Direction.SOUTH, Sites.Kind.RARE, Sublevel.LEVEL_11);
        // Somebody has hung a balloon on it.
        way(38, 15, Direction.WEST, Sites.Kind.RARE, Sublevel.LEVEL_FUN);
    }

    @Override
    BlockState frame() {
        return state(ModBlocks.CORRUGATED_METAL);
    }

    @Override
    Block filler() {
        return SNACK_TILE;
    }

    @Override
    int height() {
        return HIGH;
    }

    @Override
    BlockState wall(int u, int v, int h) {
        return state(h < 2 ? CHECKER_TILE : SNACK_TILE);
    }

    /** Null for a wall between two of them. */
    private static @Nullable Room room(int u, int v) {
        if (Math.abs(u) < 16) return Room.COURT;
        if (Math.abs(u) == 16) return null;
        if (u < 0) return v == -4 ? null : v < -4 ? Room.KITCHEN : Room.TAVERN;
        return v == -9 || v == 8 ? null : v < -9 ? Room.PANTRY : v < 8 ? Room.DINER : Room.BEDS;
    }

    private static boolean isOpening(int u, int v) {
        if (u == -16) return Math.abs(v + 14) <= 1 || Math.abs(v - 10) <= 2;
        if (u == 16) return Math.abs(v + 17) <= 1 || Math.abs(v) <= 2 || Math.abs(v - 17) <= 1;
        return u < 0 ? Math.abs(u + 30) <= 1 : Math.abs(u - 32) <= 1;
    }

    @Override
    void inside(BlockState[] column, int u, int v) {
        int y = floor + 1;
        Room room = room(u, v);
        if (room == null) {
            column[floor] = state(HOTEL_MARBLE);
            for (int h = 1; h < HIGH; h++) column[floor + h] = wall(u, v, h);
            column[floor + HIGH] = state(SNACK_TILE);
            if (isOpening(u, v)) fill(column, y, y + 3, AIR);
            return;
        }
        column[floor] = state(switch (room) {
            case COURT -> Math.floorMod(u + v, 2) == 0 || Math.abs(u) < 3 ? HOTEL_MARBLE : CHECKER_TILE;
            case TAVERN -> Blocks.SPRUCE_PLANKS;
            case BEDS -> ModBlocks.FADED_CARPET;
            case DINER -> CHECKER_TILE;
            default -> SNACK_TILE;
        });
        if (room != Room.COURT) fill(column, floor + LOW, floor + HIGH + 1, state(room == Room.TAVERN ? Blocks.DARK_OAK_PLANKS : ModBlocks.DROP_CEILING_TILE));
        else column[floor + HIGH] = state(Math.floorMod(u, 5) != 0 && Math.floorMod(v, 5) != 0 ? DARK_SKYLIGHT : ModBlocks.CORRUGATED_METAL);
        if (Math.floorMod(u, 5) == 0 && Math.floorMod(v, 5) == 0) {
            if (room == Room.TAVERN) column[floor + LOW - 1] = state(Blocks.LANTERN).setValue(BlockStateProperties.HANGING, true);
            else if (room != Room.COURT) column[floor + LOW - 1] = axis(ModBlocks.RECESSED_LIGHT, true);
        }
        if (isInFrontOfDoor(u, v, 6) || isBeforeOpening(u, v)) return;
        switch (room) {
            case COURT -> court(column, u, v, y);
            case KITCHEN -> kitchen(column, u, v, y);
            case TAVERN -> tavern(column, u, v, y);
            case DINER -> diner(column, u, v, y);
            case PANTRY -> pantry(column, u, v, y);
            case BEDS -> beds(column, u, v, y);
            default -> {}
        }
    }

    private static boolean isBeforeOpening(int u, int v) {
        for (int k = -2; k <= 2; k++) {
            if (room(u + k, v) == null && isOpening(u + k, v) || room(u, v + k) == null && isOpening(u, v + k)) return true;
        }
        return false;
    }

    private BlockState machine(int u, int v, Direction facing) {
        return facing(SNACK_MACHINE, facing).setValue(SnackMachineBlock.STOCK, 1 + of(u, v, 516) % SnackMachineBlock.FULL);
    }

    /** Tables around a round hollow with a bench, and a machine wherever there is a wall. */
    private void court(BlockState[] column, int u, int v, int y) {
        double d = Math.hypot(u, v);
        if (d < 7.0) {
            int down = d > 6.0 ? 1 : 2;
            fill(column, floor - down + 1, y, AIR);
            column[floor - down] = state(ModBlocks.BLUE_TILE);
            if (d < 1.5) column[floor - down] = state(HOTEL_MARBLE);
            if (d < 1.0) column[floor - down + 1] = state(ModBlocks.PLANTER);
            return;
        }
        if (Math.abs(u) == 15) {
            if (v % 3 == 0) column[y] = machine(u, v, u < 0 ? Direction.EAST : Direction.WEST);
            else if (v % 3 == 1) column[y] = facing(u < 0 ? FRIDGE : VELVET_ARMCHAIR, u < 0 ? Direction.EAST : Direction.WEST);
            return;
        }
        if (Math.abs(v) < 9 || Math.abs(u) < 4 || Math.abs(u) > 12) return;
        int p = Math.floorMod(Math.abs(u) - 4, 5), q = Math.floorMod(Math.abs(v) - 10, 4);
        if (q != 0 || Math.abs(v) > 23) return;
        if (p == 1) column[y] = state(CAFETERIA_TABLE);
        else if (p == 0 || p == 2) column[y] = facing(DINER_SEAT, p == 0 == u > 0 ? Direction.EAST : Direction.WEST);
    }

    private void kitchen(BlockState[] column, int u, int v, int y) {
        if (v == -halfV || u == -halfU) {
            Direction in = inwards(u, v);
            switch (Math.floorMod(u + v, 6)) {
                case 0 -> column[y] = facing(FRIDGE, in).setValue(SearchableBlock.SEARCHED, of(u, v, 515) % 100 < 40);
                case 2 -> column[y] = Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3);
                case 4 -> column[y] = facing(Blocks.SMOKER, in);
                default -> column[y] = facing(KITCHEN_COUNTER, in).setValue(SearchableBlock.SEARCHED, of(u, v, 518) % 100 < 60);
            }
        } else if (u == -20 && v < -16 && v > -25) {
            // Where the food is handed out.
            column[y] = state(ModBlocks.TRADE_COUNTER);
        } else if ((v == -20 || v == -12) && u < -24 && u > -35) {
            column[y] = u % 4 == 0 ? facing(Blocks.STONECUTTER, Direction.SOUTH) : state(ModBlocks.LONG_TABLE);
        }
    }

    private void tavern(BlockState[] column, int u, int v, int y) {
        if (u == -33 && v > 2 && v < 19) column[y] = state(ModBlocks.TRADE_COUNTER);
        else if (u == -32 && v > 2 && v < 19 && v % 2 == 0) column[y] = state(BAR_STOOL);
        else if (u == -halfU && v > 1 && v < 21) {
            if (v % 5 == 0) column[y] = facing(ModBlocks.OIL_DRUM, Direction.EAST);
            else fill(column, y, y + 3, facing(PANTRY_SHELF, Direction.EAST).setValue(SearchableBlock.SEARCHED, of(u, v, 512) % 100 < 70));
        } else if (u > -30 && u < -18) {
            int p = Math.floorMod(u, 5), q = Math.floorMod(v, 5);
            if (q == 2 && p == 1) column[y] = state(CAFETERIA_TABLE);
            else if (q == 2 && (p == 0 || p == 2)) column[y] = facing(DINER_SEAT, p == 0 ? Direction.EAST : Direction.WEST);
        } else if (v == halfV && u % 4 == 0) {
            column[y] = state(ModBlocks.FIRE_BARREL);
        }
    }

    private void diner(BlockState[] column, int u, int v, int y) {
        if (u == halfU) column[y] = v % 3 == 0 ? state(CAFETERIA_TABLE) : facing(DINER_SEAT, Math.floorMod(v, 3) == 1 ? Direction.NORTH : Direction.SOUTH);
        else if (u == 27 && Math.abs(v) < 6) column[y] = state(ModBlocks.TRADE_COUNTER);
        else if (u == 28 && Math.abs(v) < 6 && v % 2 == 0) column[y] = state(BAR_STOOL);
        else if (u == 24 && Math.abs(v) < 6) column[y] = v % 2 == 0 ? facing(FRIDGE, Direction.EAST).setValue(SearchableBlock.SEARCHED, of(u, v, 511) % 100 < 45) : facing(KITCHEN_COUNTER, Direction.EAST);
    }

    private void pantry(BlockState[] column, int u, int v, int y) {
        boolean wall = v == -halfV || u == halfU;
        if (wall || Math.floorMod(u, 4) == 0 && v > -24 && v < -12 && v != -18 && u > 19) {
            for (int h = 0; h < 3; h++) column[y + h] = facing(PANTRY_SHELF, wall ? inwards(u, v) : Direction.EAST).setValue(SearchableBlock.SEARCHED, h != 1 || of(u, v, 514) % 100 < 50);
        } else if (u == 18 && v < -20) {
            column[y] = facing(ModBlocks.SUPPLY_CRATE, Direction.EAST).setValue(SearchableBlock.SEARCHED, v % 2 == 0);
        }
    }

    private void beds(BlockState[] column, int u, int v, int y) {
        if (v == halfV || v == 10) {
            int k = Math.floorMod(u, 4);
            Direction in = v == 10 ? Direction.SOUTH : Direction.NORTH;
            if (k == 0) column[y] = facing(ModBlocks.BUNK_BED, in);
            else if (k == 2) column[y] = facing(ModBlocks.STEEL_LOCKER, in).setValue(SearchableBlock.SEARCHED, of(u, v, 519) % 2 == 0);
        } else if (u == halfU && v % 3 == 0) {
            column[y] = facing(ModBlocks.WATER_COOLER, Direction.WEST);
        } else if (v == 18 && u > 24 && u < 34) {
            column[y] = u % 4 == 0 ? state(ModBlocks.LONG_TABLE) : u % 4 == 2 ? facing(SOFA, Direction.NORTH) : AIR;
        }
    }

    @Override
    List<Resident> residents(int chunkX, int chunkZ) {
        List<Resident> all = new ArrayList<>();
        all.add(someone(ModEntities.SURVIVOR, -22, -20, 0, 270.0F, Survivor.Role.TRADER));
        all.add(someone(ModEntities.SURVIVOR, -35, 10, 0, 270.0F, Survivor.Role.TRADER));
        all.add(someone(ModEntities.SURVIVOR, 25, 1, 0, 270.0F, Survivor.Role.RESIDENT));
        int[][] guests = {{-6, 12}, {8, 9}, {9, -11}, {-9, -12}, {-24, 6}, {30, 2}, {26, 15}, {31, 20}};
        for (int[] guest : guests) all.add(someone(ModEntities.SURVIVOR, guest[0], guest[1], 0, of(guest[0], guest[1], 517) % 360, Math.abs(guest[0]) < 12 ? Survivor.Role.SHOPPER : Survivor.Role.RESIDENT));
        return in(all, chunkX, chunkZ);
    }
}
