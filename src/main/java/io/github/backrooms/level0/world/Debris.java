package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Set;

import io.github.backrooms.level0.block.GlowBlock;
import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/** Level 7.7, The Forsaken Debris: a calm grey sea with one steep rock in it, and a lighthouse on top that shines for nobody. */
final class Debris extends Sea {
    private static final int SURFACE = 30, TILE = 160, TOP = SURFACE + 47, FLOORS = 7;
    /** The lighthouse is round, and this is the distance from its middle to its wall. */
    private static final int RADIUS = 7;

    Debris(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.FORSAKEN_DEBRIS, seed, features, placement, SURFACE);
    }

    @Override
    BlockState frame() {
        return state(ModBlocks.PALE_WALL);
    }

    private int[] rock(int x, int z) {
        int tx = Math.floorDiv(x, TILE), tz = Math.floorDiv(z, TILE);
        return new int[] {tx * TILE + 80 + of(tx, tz, 600) % 12, tz * TILE + 80 + of(tx, tz, 601) % 12, of(tx, tz, 602)};
    }

    @Override
    int seabed(int x, int z) {
        return 6 + (int) Math.round(Noise.rough(this, x, z, 33, 603) * 10.0);
    }

    /** The path winds around the rock three times before it is at the top: how high it is at this angle and turn. */
    private static double path(double angle, int turn) {
        return SURFACE + 1 + (turn + angle) * (TOP - SURFACE - 1) / 3.0;
    }

    private double radius(double y, int x, int z) {
        double up = Math.clamp((y - SURFACE) / (TOP - SURFACE), -0.6, 1.0);
        return 24.0 - up * 12.5 + (Noise.rough(this, x + (int) y * 2, z - (int) y * 2, 9, 604) - 0.5) * 3.0;
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        int bed = seabed(x, z);
        column[0] = BEDROCK;
        fill(column, 1, bed + 1, state(of(x, z, 605) % 3 == 0 ? Blocks.GRAVEL : Blocks.STONE));
        fill(column, bed + 1, SURFACE + 1, WATER);
        sky(column, x, z, 118, 0);
        if (Math.floorMod(x, 9) == 4 && Math.floorMod(z, 9) == 4) {
            for (int y = SURFACE + 8; y < 116; y += 10) column[y] = state(ModBlocks.GLOW).setValue(GlowBlock.LIGHT, 14);
        }
        int[] rock = rock(x, z);
        int dx = x - rock[0], dz = z - rock[1];
        double d = Math.hypot(dx, dz);
        if (d > 46.0) {
            flotsam(column, x, z);
            return;
        }
        if (d > 29.0) return;
        double angle = (Math.atan2(dz, dx) + Math.PI) / (Math.PI * 2.0);
        for (int y = 1; y <= TOP; y++) {
            if (d < radius(y, x, z)) column[y] = state(of(x, z * 64 + y, 606) % 9 == 0 ? Blocks.ANDESITE : Blocks.TUFF);
        }
        // A ledge that is always three blocks wide, with everything above it cut away.
        for (int turn = 0; turn < 3; turn++) {
            int y = (int) Math.floor(path(angle, turn));
            double edge = 24.0 - Math.clamp((double) (y - SURFACE) / (TOP - SURFACE), 0.0, 1.0) * 12.5;
            if (d > edge - 2.6 && d < edge + 2.2) {
                fill(column, y + 1, Math.min(y + 5, TOP + 6), AIR);
                fill(column, Math.max(1, y - 2), y + 1, state(Blocks.TUFF));
            }
        }
        if (d <= 12.4) {
            fill(column, TOP - 2, TOP + 1, state(Blocks.TUFF));
            fill(column, TOP + 1, TOP + 5, AIR);
        }
        lighthouse(column, dx, dz, d, rock[2]);
        // Down at the water somebody has left a landing stage.
        if (dx < -23 && dx > -29 && Math.abs(dz) <= 2) {
            fill(column, SURFACE, SURFACE + 1, state(WET_PLANKS));
            fill(column, SURFACE + 1, SURFACE + 5, AIR);
            if (dx == -28 && dz == 2) column[SURFACE + 1] = facing(ModBlocks.SUPPLY_CRATE, Direction.EAST).setValue(SearchableBlock.SEARCHED, false);
        }
    }

    private void lighthouse(BlockState[] column, int dx, int dz, double d, int hash) {
        if (d > RADIUS + 1.5) return;
        int y = TOP, high = FLOORS * 4;
        boolean wall = d > RADIUS - 0.6 && d <= RADIUS + 0.5;
        if (d > RADIUS + 0.5) {
            // The gallery around the lamp.
            column[y + high] = state(RUSTED_HULL);
            if (d > RADIUS + 1.0) column[y + high + 1] = state(Blocks.IRON_BARS);
            return;
        }
        column[y] = state(HOTEL_MARBLE);
        if (wall) {
            for (int h = 1; h < high; h++) column[y + h] = state(h / 4 % 2 == 0 ? ModBlocks.PALE_WALL : Blocks.DYED_TERRACOTTA.red());
            if (dz == 0 && dx < 0) fill(column, y + 1, y + 4, AIR);
            for (int h = 9; h < high; h += 4) if (dx == 0 || dz == 0) column[y + h + 1] = state(Blocks.GLASS);
            column[y + high] = state(RUSTED_HULL);
            fill(column, y + high + 1, y + high + 5, state(Blocks.GLASS));
            if (dz == 0 && dx < 0) fill(column, y + high + 1, y + high + 3, AIR);
            column[y + high + 5] = state(RUSTED_HULL);
            return;
        }
        // Stairs along the wall, all the way up, around an open middle.
        double angle = (Math.atan2(dz, dx) + Math.PI) / (Math.PI * 2.0);
        if (d > RADIUS - 3.0) {
            for (int turn = 0; turn < high / 8 + 1; turn++) {
                double rise = (turn + angle) * 8.0;
                int h = (int) Math.floor(rise);
                if (h >= 1 && h <= high) column[y + h] = state(Blocks.SPRUCE_PLANKS);
            }
        } else {
            // Two rooms in the middle: one on the ground, and the lamp.
            if (d < 1.0) column[y + 7] = state(Blocks.IRON_CHAIN);
            if (d < 1.0) column[y + 6] = state(HOTEL_CHANDELIER);
            if (dx == 2 && dz == 1) column[y + 1] = facing(WARDROBE, Direction.WEST).setValue(SearchableBlock.SEARCHED, hash % 3 == 0);
            else if (dx == 1 && dz == -2) column[y + 1] = state(ModBlocks.LONG_TABLE);
            else if (dx == 0 && dz == -2) column[y + 1] = facing(VELVET_ARMCHAIR, Direction.EAST);
        }
        column[y + high + 5] = state(RUSTED_HULL);
        if (d <= RADIUS - 3.0) column[y + high] = state(RUSTED_HULL);
        if (d < 2.2) fill(column, y + high + 1, y + high + 4, state(d < 1.3 ? LIGHTHOUSE_LAMP : Blocks.GLASS));
        else if (dx == 4 && dz == 0) column[y + high + 1] = facing(ModBlocks.CONTROL_DESK, Direction.WEST);
        else if (dx == 0 && dz == 4) column[y + high + 1] = facing(ModBlocks.SUPPLY_CRATE, Direction.NORTH).setValue(SearchableBlock.SEARCHED, false);
    }

    /** Pieces of ships, docks and houses that have drifted here from everywhere. */
    private void flotsam(BlockState[] column, int x, int z) {
        int px = Math.floorDiv(x, 22), pz = Math.floorDiv(z, 22), h = of(px, pz, 607);
        if (h % 100 > 46) return;
        int dx = x - px * 22 - 6 - h / 100 % 10, dz = z - pz * 22 - 6 - h / 1000 % 10, w = 2 + h / 7 % 4, d = 1 + h / 11 % 4;
        if (Math.abs(dx) > w || Math.abs(dz) > d) return;
        Block block = switch (h / 13 % 4) {
            case 0 -> RUSTED_HULL;
            case 1 -> ModBlocks.CORRUGATED_METAL;
            default -> WET_PLANKS;
        };
        // Tilted: one end is under water.
        int tilt = h / 17 % 3 == 0 ? dx / 2 : 0;
        column[SURFACE + Math.min(1, tilt)] = state(block);
        if (h / 19 % 4 == 0 && Math.abs(dx) == w) fill(column, SURFACE, SURFACE + 3, state(block));
        else if (tilt == 0 && dx == 0 && dz == 0 && h / 23 % 3 == 0) column[SURFACE + 1] = facing(ModBlocks.SUPPLY_CRATE, SIDES[h % 4]).setValue(SearchableBlock.SEARCHED, h / 29 % 3 == 0);
    }

    @Override
    boolean isSite(int cx, int cz) {
        int[] rock = rock(cx * SITE + 8, cz * SITE + 8);
        return Math.floorDiv(rock[0], SITE) == cx && Math.floorDiv(rock[1], SITE) == cz;
    }

    /** In the lighthouse, opposite its own door. */
    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        int[] rock = rock(cx * SITE + 8, cz * SITE + 8);
        return new Door(rock[0] + 3, TOP + 1, rock[1], Direction.WEST, exit);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        if (!isSite(cx, cz)) return null;
        int[] rock = rock(cx * SITE + 8, cz * SITE + 8);
        return new Spot(rock[0] - 10, TOP + 1, rock[1]);
    }
}
