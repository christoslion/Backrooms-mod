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

/** Level 5.1, the casino of the hotel: one hall with every game in it, a bar, a lounge, and a booth to buy chips at. */
final class Casino extends Interior {
    private static final int HIGH = 11;

    Casino(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.CASINO, seed, features, placement, 30, 22, 32);
        way(0, 22, Direction.NORTH, Sites.Kind.RETURN, Sublevel.LEVEL_5);
    }

    @Override
    BlockState frame() {
        return state(HOTEL_WAINSCOT);
    }

    @Override
    Block filler() {
        return CASINO_WALL;
    }

    @Override
    int height() {
        return HIGH;
    }

    @Override
    BlockState wall(int u, int v, int h) {
        int along = Math.abs(u) > halfU ? v : u;
        if (h <= 1 || h == HIGH || Math.floorMod(along, 8) == 0) return state(HOTEL_WAINSCOT);
        return state(h == 6 ? HOTEL_MARBLE : CASINO_WALL);
    }

    private static boolean isWalk(int u, int v) {
        return Math.abs(u) <= 2 || Math.abs(v - 2) <= 1;
    }

    @Override
    void inside(BlockState[] column, int u, int v) {
        int y = floor + 1, edge = edge(u, v);
        double d = Math.hypot(u, v - 2);
        column[floor] = state(d < 7.5 ? (int) d % 3 == 0 ? HOTEL_WAINSCOT : HOTEL_MARBLE : isWalk(u, v) ? HOTEL_MARBLE : v < -14 ? HOTEL_CARPET : CASINO_CARPET);
        int roof = floor + HIGH;
        column[roof] = state(Math.floorMod(u, 6) == 0 || Math.floorMod(v - 2, 6) == 0 ? HOTEL_WAINSCOT : GILDED_CEILING);
        lights(column, u, v, roof, edge);
        if (edge == 0 && Math.floorMod(Math.abs(u) == halfU ? v : u, 8) == 4 && !isInFrontOfDoor(u, v, 3)) column[y + 2] = facing(WALL_SCONCE, inwards(u, v));
        if (isInFrontOfDoor(u, v, 5)) return;
        if (d < 7.5) wheel(column, u, v - 2, y, d);
        else if (v < -14) cashier(column, u, v, y);
        else if (u < -5) slots(column, u, v, y);
        else if (u > 5 && v < 1) cards(column, u, v, y);
        else if (u > 5) bar(column, u, v, y);
        else if (Math.abs(u) == 4 && v > 11 && v < 21) column[y] = v % 4 == 0 ? state(ModBlocks.PLANTER) : axis(VELVET_ROPE, false);
    }

    private void lights(BlockState[] column, int u, int v, int roof, int edge) {
        double d = Math.hypot(u, v - 2);
        // One of them is as large as a car.
        if (d < 3.6) {
            if (d < 1.0) fill(column, roof - 3, roof, state(Blocks.IRON_CHAIN));
            int down = d > 2.5 ? 4 : 3;
            if (d < 1.0 || d >= 2.5) column[roof - down] = state(HOTEL_CHANDELIER);
            else column[roof - 3] = state(HOTEL_WAINSCOT);
            return;
        }
        if (edge > 1 && Math.floorMod(u - 3, 6) == 0 && Math.floorMod(v - 5, 6) == 0) {
            column[roof - 1] = state(Blocks.IRON_CHAIN);
            column[roof - 2] = state(HOTEL_CHANDELIER);
        }
    }

    /** In the middle: four roulette tables around a pillar with a clock. */
    private void wheel(BlockState[] column, int u, int v, int y, double d) {
        if (u == 0 && v == 0) {
            fill(column, y, y + 3, state(HOTEL_MARBLE));
            column[y + 3] = state(ModBlocks.PLANTER);
        } else if (Math.abs(u) == 4 && Math.abs(v) == 3) {
            column[y] = facing(ROULETTE_TABLE, v > 0 ? Direction.SOUTH : Direction.NORTH);
        } else if (Math.abs(u) == 4 && Math.abs(v) == 4 || Math.abs(v) == 3 && Math.abs(u) == 6) {
            column[y] = state(BAR_STOOL);
        }
    }

    /** Rows of machines, back to back. */
    private void slots(BlockState[] column, int u, int v, int y) {
        if (Math.abs(v - 2) <= 2) return;
        if (u == -halfU) {
            if (v % 2 == 0) column[y] = facing(SLOT_MACHINE, Direction.EAST);
            return;
        }
        int row = Math.floorMod(v + 13, 6), k = -6 - u;
        if (k < 1 || k > 20 || k == 10 || k == 11 || v > 20) return;
        if (row == 2 || row == 3) column[y] = facing(SLOT_MACHINE, row == 2 ? Direction.NORTH : Direction.SOUTH);
        else if ((row == 1 || row == 4) && k % 2 == 0) column[y] = state(BAR_STOOL);
    }

    /** Six tables of blackjack and two of mahjong, each with a rope around its back. */
    private void cards(BlockState[] column, int u, int v, int y) {
        int a = u - 8, b = v + 13, i = Math.floorDiv(a, 7), j = Math.floorDiv(b, 6), p = Math.floorMod(a, 7), q = Math.floorMod(b, 6);
        if (i < 0 || i > 2 || j < 0 || j > 1 || u > 28) return;
        boolean mahjong = i == 2;
        if (p == 3 && q == 3) column[y] = mahjong ? state(MAHJONG_TABLE) : facing(BLACKJACK_TABLE, Direction.NORTH);
        else if (q == 4 && (p == 2 || p == 4) || mahjong && q == 2 && (p == 2 || p == 4)) column[y] = state(BAR_STOOL);
        else if (!mahjong && q == 0 && p > 0 && p < 6) column[y] = axis(VELVET_ROPE, true);
    }

    private void bar(BlockState[] column, int u, int v, int y) {
        if (v <= 4) return;
        if (u >= 21) {
            // The bar. Whoever works here comes in from the south.
            if (u == 23 && v >= 6 && v <= 16 || v == 6 && u > 23 && u <= 29) column[y] = state(ModBlocks.TRADE_COUNTER);
            else if (u == 22 && v % 2 == 0 && v >= 6 && v <= 16) column[y] = state(BAR_STOOL);
            else if (u == halfU && v >= 7 && v <= 16) fill(column, y, y + 3, facing(ModBlocks.MEDICINE_SHELF, Direction.WEST));
            else if (u == halfU && v > 17 && v < 21) column[y] = facing(SNACK_MACHINE, Direction.WEST).setValue(io.github.backrooms.level0.block.SnackMachineBlock.STOCK, io.github.backrooms.level0.block.SnackMachineBlock.FULL);
            return;
        }
        // The lounge.
        int p = Math.floorMod(u - 7, 5), q = Math.floorMod(v - 7, 5);
        if (v > 20) {
            if (v == halfV && u > 6) column[y] = u % 3 == 0 ? state(ModBlocks.PLANTER) : facing(VELVET_ARMCHAIR, Direction.NORTH);
            return;
        }
        if (p == 1 && q == 1) column[y] = of(u, v, 334) % 3 == 0 ? state(MAHJONG_TABLE) : state(ModBlocks.LONG_TABLE);
        else if (q == 1 && (p == 0 || p == 2)) column[y] = facing(VELVET_ARMCHAIR, p == 0 ? Direction.EAST : Direction.WEST);
    }

    /** Along the north wall: where chips are bought, where prizes are handed out, and a room with a lock that no longer works. */
    private void cashier(BlockState[] column, int u, int v, int y) {
        if (Math.abs(u) <= 12) {
            if (v == -19) column[y] = Math.abs(u) % 4 == 2 || Math.abs(u) == 12 ? state(ModBlocks.TRADE_COUNTER) : facing(CASHIER_BOOTH, Direction.SOUTH);
            else if (v == -halfV && u % 3 == 0) column[y] = facing(ModBlocks.STEEL_LOCKER, Direction.SOUTH).setValue(SearchableBlock.SEARCHED, of(u, v, 333) % 2 == 0);
            else if (v == -15 && Math.abs(u) > 2 && Math.abs(u) < 11) column[y] = axis(VELVET_ROPE, true);
            return;
        }
        if (u > 12) {
            // The back room.
            boolean wall = u == 16 || v == -15;
            if (wall && u >= 16) {
                fill(column, y, floor + HIGH, state(CASINO_WALL));
                if (u == 16 && (v == -18 || v == -17)) fill(column, y, y + 2, AIR);
                return;
            }
            if (u < 16) return;
            column[floor] = state(ModBlocks.OFFICE_CARPET);
            if (u == 23 && v == -19) column[y + 3] = axis(ModBlocks.RECESSED_LIGHT, true);
            fill(column, y + 4, floor + HIGH, state(ModBlocks.DROP_CEILING_TILE));
            if (v == -halfV && u > 17) column[y] = switch (u % 4) {
                case 0 -> facing(ModBlocks.STEEL_LOCKER, Direction.SOUTH).setValue(SearchableBlock.SEARCHED, u % 8 == 0);
                case 1 -> facing(ModBlocks.SUPPLY_CRATE, Direction.SOUTH).setValue(SearchableBlock.SEARCHED, false);
                case 2 -> facing(ModBlocks.FILING_CABINET, Direction.SOUTH).setValue(SearchableBlock.SEARCHED, false);
                default -> facing(SLOT_MACHINE, Direction.SOUTH);
            };
            else if (u == halfU && v == -18) column[y] = facing(HOTEL_BED, Direction.WEST);
            else if (v == -18 && u == 20) column[y] = facing(ModBlocks.OFFICE_DESK, Direction.SOUTH);
            return;
        }
        // And opposite of it, luggage that nobody has come back for.
        if (v == -halfV && u % 3 == 0) column[y] = facing(LUGGAGE_CART, Direction.SOUTH);
        else if (v == -18 && Math.floorMod(u, 5) < 2) column[y] = facing(WARDROBE, Direction.SOUTH).setValue(SearchableBlock.SEARCHED, u % 2 == 0);
    }

    /** The staff, and a few guests without a face. */
    @Override
    List<Resident> residents(int chunkX, int chunkZ) {
        List<Resident> all = new ArrayList<>();
        for (int u = -8; u <= 8; u += 8) all.add(someone(ModEntities.CROUPIER, u, -20, 0, 0.0F, null));
        for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) all.add(someone(ModEntities.CROUPIER, 11 + i * 7, -11 + j * 6, 0, 0.0F, null));
        all.add(someone(ModEntities.CROUPIER, 3, 2, 0, 270.0F, null));
        all.add(someone(ModEntities.CROUPIER, -3, 2, 0, 90.0F, null));
        all.add(someone(ModEntities.CROUPIER, 26, 10, 0, 90.0F, null));
        int[][] guests = {{-13, 2}, {-22, 1}, {10, 2}, {16, 11}, {12, 17}, {-10, 8}};
        for (int[] guest : guests) all.add(someone(ModEntities.FACELING, guest[0], guest[1], 0, of(guest[0], guest[1], 337) % 360, null));
        return in(all, chunkX, chunkZ);
    }
}
