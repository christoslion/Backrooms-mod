package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;


import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Level 5.3, Promethei Bibliotheca: one reading room as large as a cathedral, with three galleries of books around it. */
final class Library extends Interior {
    private static final int HIGH = 36, GALLERY = 8, GALLERIES = 3, WIDE = 5;
    /** Blocks along the wall for one flight of stairs and the landing after it. */
    private static final int FLIGHT = 13;

    Library(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.LIBRARY, seed, features, placement, 38, 30, 24);
        way(0, 30, Direction.NORTH, Sites.Kind.RETURN, Sublevel.LEVEL_5);
    }

    @Override
    BlockState frame() {
        return state(HOTEL_WAINSCOT);
    }

    @Override
    Block filler() {
        return Blocks.TUFF_BRICKS;
    }

    @Override
    int height() {
        return HIGH;
    }

    @Override
    BlockState wall(int u, int v, int h) {
        int along = Math.abs(u) > halfU ? v : u;
        boolean window = h > GALLERY * 3 + 3 && h < HIGH - 1 && Math.floorMod(along, 8) > 1 && Math.floorMod(along, 8) < 7;
        return state(window ? MIRROR_GLASS : h % GALLERY == 0 || Math.floorMod(along, 8) == 0 ? LIBRARY_MARBLE : HOTEL_WAINSCOT);
    }

    private BlockState books(int u, int v, int y, Direction facing) {
        return facing(DUSTY_BOOKCASE, facing).setValue(SearchableBlock.SEARCHED, y > 1 || of(u, v * 64 + y, 421) % 100 < 84);
    }

    @Override
    void inside(BlockState[] column, int u, int v) {
        int y = floor + 1, roof = floor + HIGH, edge = edge(u, v);
        boolean cross = Math.abs(u) <= 2 || Math.abs(v) <= 2;
        double d = Math.hypot(u, v);
        column[floor] = state(d < 9.0 ? (int) d % 4 == 0 ? Blocks.POLISHED_GRANITE : LIBRARY_MARBLE : Math.abs(u) <= 1 || Math.abs(v) <= 1 ? HOTEL_CARPET : cross ? LIBRARY_MARBLE : WALNUT_FLOOR);
        column[roof] = state(Math.floorMod(u, 6) == 0 || Math.floorMod(v, 6) == 0 ? HOTEL_WAINSCOT : GILDED_CEILING);
        chandeliers(column, u, v, roof, d);
        if (edge < WIDE) galleries(column, u, v, edge);
        else if (Math.abs(u) > halfU - WIDE - 2) {
            stairs(column, u, v);
            return;
        }
        if (isInFrontOfDoor(u, v, 6)) return;
        if (edge == 0) {
            shelves(column, u, v, y, 6);
            return;
        }
        if (edge < WIDE) {
            if (edge == WIDE - 1 && isPillar(u, v)) fill(column, y, floor + GALLERY * GALLERIES, state(LIBRARY_MARBLE));
            return;
        }
        if (cross) return;
        if (d < 9.0) globe(column, u, v, y, d);
        else if (v < -16 && Math.abs(u) < 14) archive(column, u, v, y);
        else if (Math.abs(u) > 11) aisles(column, u, v, y);
        else reading(column, u, v, y);
    }

    private void chandeliers(BlockState[] column, int u, int v, int roof, double d) {
        int a = Math.floorMod(u, 12), b = Math.floorMod(v, 12);
        if (a == 0 && b == 0 && edge(u, v) > WIDE + 2) {
            int drop = d < 2.0 ? 14 : 20;
            fill(column, roof - drop, roof, state(Blocks.IRON_CHAIN));
            column[roof - drop] = state(HOTEL_CHANDELIER);
        } else if ((a == 1 || a == 11) && b == 0 || a == 0 && (b == 1 || b == 11)) {
            if (edge(u, v) > WIDE + 3) column[roof - (Math.hypot(u - Math.rint(u / 12.0) * 12.0, 0) + d < 3.0 ? 14 : 20) + 1] = state(HOTEL_CHANDELIER);
        }
    }

    private boolean isPillar(int u, int v) {
        return Math.floorMod(Math.abs(u) >= halfU - WIDE ? v : u, 8) == 4;
    }

    private void shelves(BlockState[] column, int u, int v, int y, int high) {
        boolean corner = Math.abs(u) == halfU && Math.abs(v) == halfV;
        int along = Math.abs(u) == halfU ? v : u;
        if (corner) return;
        if (Math.floorMod(along, 8) == 0) {
            column[y + 2] = facing(WALL_SCONCE, inwards(u, v));
            return;
        }
        for (int h = 0; h < high; h++) column[y + h] = books(u, v, h, inwards(u, v));
    }

    private void galleries(BlockState[] column, int u, int v, int edge) {
        boolean atStairs = Math.abs(u) == halfU - WIDE + 1 && Math.abs(v) < halfV - WIDE + 2;
        for (int k = 1; k <= GALLERIES; k++) {
            int y = floor + k * GALLERY;
            column[y] = state(edge == WIDE - 1 ? HOTEL_WAINSCOT : WALNUT_FLOOR);
            if (edge == 0) shelves(column, u, v, y + 1, k == GALLERIES ? 5 : 6);
            else if (edge == WIDE - 1 && !(atStairs && isLanding(v, k))) column[y + 1] = axis(BALCONY_RAILING, Math.abs(u) < halfU - WIDE + 1);
            else if (edge == 2 && Math.floorMod(Math.abs(u) > halfU - WIDE ? v : u, 9) == 4) column[y + 1] = facing(of(u, v + k, 422) % 3 == 0 ? READING_DESK : VELVET_ARMCHAIR, inwards(u, v));
            if (edge == 2 && Math.floorMod(Math.abs(u) > halfU - WIDE ? v : u, 8) == 4) column[y - 1] = state(Blocks.LANTERN).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HANGING, true);
        }
    }

    /** Flights along the western and the eastern gallery, one after the other, two blocks wide. */
    private static int along(int v) {
        return 20 - v;
    }

    private static boolean isLanding(int v, int gallery) {
        int t = along(v) - (gallery - 1) * FLIGHT;
        return t >= GALLERY && t < FLIGHT - 1;
    }

    private void stairs(BlockState[] column, int u, int v) {
        int t = along(v);
        if (t < 0 || t >= FLIGHT * GALLERIES) return;
        int flight = t / FLIGHT, step = t % FLIGHT, base = floor + flight * GALLERY;
        boolean outer = Math.abs(u) == halfU - WIDE - 1;
        if (step < GALLERY) {
            int y = base + step + 1;
            column[y] = facing(Blocks.DARK_OAK_STAIRS, Direction.NORTH);
            if (step > 0) column[y - 1] = state(HOTEL_WAINSCOT);
            if (outer && step % 4 == 1) column[y + 1] = AIR;
        } else {
            column[base + GALLERY] = state(WALNUT_FLOOR);
            if (outer && flight < GALLERIES) column[base + GALLERY + 1] = axis(BALCONY_RAILING, false);
            if (outer && step == GALLERY + 2) fill(column, floor + 1, base + GALLERY, state(LIBRARY_MARBLE));
        }
    }

    /** Somebody's model of the world. It is not this one. */
    private void globe(BlockState[] column, int u, int v, int y, double d) {
        if (Math.abs(u) == 4 && Math.abs(v) == 4) column[y] = facing(READING_DESK, v > 0 ? Direction.NORTH : Direction.SOUTH);
        else if (d > 7.0 && d < 8.2 && Math.abs(u) == Math.abs(v)) column[y] = state(ModBlocks.PLANTER);
    }

    /** Cases back to back, with gaps to slip through. Some have been pulled over. */
    private void aisles(BlockState[] column, int u, int v, int y) {
        int k = Math.abs(u) - 13, row = Math.floorMod(v - 3, 5);
        if (k < 0 || k > 16 || k == 8 || row > 1 || Math.abs(v) < 4 || Math.abs(v) > 23) return;
        int high = of(u / 3, Math.floorDiv(v - 3, 5), 423) % 7 == 0 ? 2 : 5;
        for (int h = 0; h < high; h++) column[y + h] = books(u, v, h, row == 0 ? Direction.NORTH : Direction.SOUTH);
    }

    private void reading(BlockState[] column, int u, int v, int y) {
        int p = Math.abs(u) - 4, q = Math.floorMod(v, 5);
        if (p < 0 || p > 6) return;
        if (q == 2 && p < 5) column[y] = p == 2 ? state(NIGHTSTAND_LAMP) : facing(READING_DESK, Direction.SOUTH);
        else if (q == 3 && p % 2 == 0 && p < 5) column[y] = facing(VELVET_ARMCHAIR, Direction.NORTH);
    }

    /** Behind bars like those of Level 3: whatever somebody did not want to be read. */
    private void archive(BlockState[] column, int u, int v, int y) {
        boolean bars = v == -17 || Math.abs(u) == 13;
        if (bars) {
            if (Math.abs(u) < 5 || Math.abs(u) > 6) fill(column, y, y + 5, state(ModBlocks.RUSTY_BARRIER_BARS));
            return;
        }
        if (Math.floorMod(u, 4) == 0 && v < -18 && v > -24) for (int h = 0; h < 3; h++) column[y + h] = facing(ModBlocks.ARCHIVE_SHELF, u > 0 ? Direction.WEST : Direction.EAST);
        else if (Math.abs(u) == 11 && v == -22) column[y] = facing(ModBlocks.SUPPLY_CRATE, Direction.SOUTH).setValue(SearchableBlock.SEARCHED, false);
    }
}
