package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Set;

import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * What lies below Level 7. The Hadal Zone is water without a floor, full of floating bones and needles of rock. The
 * Tartareal Zone is further down: the water has turned red, and there is a city in it. Doorways are in diving bells.
 */
final class Trench extends Sea {
    private static final int SURFACE = 168, NEEDLES = 52, BLOCK = 40, STREET = 12;
    private final boolean city;

    Trench(Sublevel sublevel, long seed, Set<Feature> features, Placement placement) {
        super(sublevel, seed, features, placement, SURFACE);
        this.city = sublevel == Sublevel.TARTAREAL_ZONE;
    }

    @Override
    BlockState frame() {
        return state(RUSTED_HULL);
    }

    @Override
    int reach() {
        return 10;
    }

    @Override
    int seabed(int x, int z) {
        return city ? 8 + (int) Math.round(Noise.smooth(this, x, z, 60, 620) * 10.0) : 1;
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        column[0] = BEDROCK;
        fill(column, 1, column.length - 1, WATER);
        // There is no surface to come up to. Something like light comes from above all the same.
        fill(column, column.length - 4, column.length - 1, state(city ? RED_MURK : DIM_MURK));
        column[column.length - 1] = BEDROCK;
        if (city) city(column, x, z);
        else needles(column, x, z);
        skeleton(column, x, z, city ? 90 : 46, 621, true);
        for (Door door : doorsAround(Math.floorDiv(x, SITE), Math.floorDiv(z, SITE))) {
            // Room to swim out of it, whatever else is here.
            if (Math.hypot(out(door, x, z) - 3, across(door, x, z)) < 10.0) fill(column, Math.max(5, door.y() - 12), door.y() + 11, WATER);
            bell(column, x, z, door);
        }
    }

    /** Needles of rock that reach up out of nothing. No two end at the same height, and some carry a ledge. */
    private void needles(BlockState[] column, int x, int z) {
        fill(column, 1, 4, state(ModBlocks.VOIDSTONE));
        int px = Math.floorDiv(x, NEEDLES), pz = Math.floorDiv(z, NEEDLES);
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                int h = of(px + a, pz + b, 622), cx = (px + a) * NEEDLES + 10 + h % 32, cz = (pz + b) * NEEDLES + 10 + h / 32 % 32, top = 50 + h / 1024 % 96;
                double lean = (h / 97 % 21 - 10) / 120.0, d = Math.hypot(x - cx, z - cz);
                if (d > 34.0) continue;
                for (int y = 4; y <= top; y++) {
                    double thick = (top - y) * 0.13 + 1.2 + (Noise.smooth(this, x + y, z - y, 7, 623) - 0.5) * 3.0;
                    double here = Math.hypot(x - cx - (top - y) * lean, z - cz + (top - y) * lean * 0.6);
                    // A ledge every so often, for whatever used to rest there.
                    if (Math.floorMod(y + h, 31) < 2) thick += 3.5;
                    if (here < thick) column[y] = state(of(x, z * 200 + y, 624) % 17 == 0 ? Blocks.BONE_BLOCK : y > 90 ? Blocks.DEEPSLATE : Blocks.BLACKSTONE);
                }
            }
        }
        // Loose bones, more and larger ones the deeper it gets.
        for (int k = 0; k < 3; k++) {
            int y = 10 + of(x, z, 625 + k) % 140;
            if (of(x, z, 628 + k) % 1000 < 3 + (150 - y) / 14) fill(column, y, y + 1 + (y < 60 ? 2 : 0), state(Blocks.BONE_BLOCK));
        }
    }

    /** Streets, and towers on both sides of them that somebody lived in. Everything stands at a slightly different angle. */
    private void city(BlockState[] column, int x, int z) {
        int bed = seabed(x, z);
        fill(column, 1, bed + 1, state(TAR));
        // Streets that bend, because the whole city has slid.
        int bx = x + (int) Math.round((Noise.smooth(this, x, z, 90, 630) - 0.5) * 26.0), bz = z + (int) Math.round((Noise.smooth(this, x, z, 90, 631) - 0.5) * 26.0);
        int px = Math.floorDiv(bx, BLOCK), pz = Math.floorDiv(bz, BLOCK), lx = Math.floorMod(bx, BLOCK), lz = Math.floorMod(bz, BLOCK), h = of(px, pz, 632);
        if (lx < STREET || lz < STREET) {
            column[bed] = state(ModBlocks.ASPHALT);
            if (lx == STREET - 1 && lz % 13 == 6 || lz == STREET - 1 && lx % 13 == 6) {
                fill(column, bed + 1, bed + 6, state(RUSTED_HULL));
                column[bed + 6] = state(of(x, z, 633) % 3 == 0 ? Blocks.SHROOMLIGHT : RUSTED_HULL);
            }
            return;
        }
        int a = lx - STREET, b = lz - STREET, size = BLOCK - STREET, inset = h % 4, high = h % 100 < 12 ? 0 : 22 + h / 100 % 88;
        int edge = Math.min(Math.min(a, size - 1 - a), Math.min(b, size - 1 - b)) - inset;
        if (edge < 0 || high == 0) return;
        // Towers get thinner towards the top, and the tops have broken off unevenly.
        for (int y = bed + 1; y <= bed + high + (int) (Noise.smooth(this, x, z, 5, 634) * 9.0) && y < 150; y++) {
            int in = edge - (y - bed) / 34 * 3, floor = Math.floorMod(y - bed, 6);
            if (in < 0) break;
            if (in == 0) {
                boolean window = floor >= 2 && floor <= 4 && Math.floorMod(a + b, 4) > 1;
                column[y] = window ? of(px * 64 + a, pz * 64 + b + y / 6 * 991, 635) % 9 == 0 ? state(Blocks.STAINED_GLASS.red()) : WATER : state(ModBlocks.BRUTALIST_CONCRETE);
            } else if (floor == 0) {
                // Shafts and holes, so that one can swim up through a building.
                boolean shaft = Math.abs(a - size / 2) <= 1 && Math.abs(b - size / 2) <= 1 || Noise.smooth(this, x + y * 3, z, 7, 636) > 0.74;
                if (!shaft) column[y] = state(ModBlocks.BRUTALIST_CONCRETE);
            } else if (floor == 1 && in == 1 && of(x, z * 180 + y, 637) % 31 == 0 && !column[y - 1].is(Blocks.WATER)) {
                column[y] = facing(of(x, z + y, 638) % 2 == 0 ? ModBlocks.SUPPLY_CRATE : ModBlocks.FILING_CABINET, Direction.NORTH).setValue(SearchableBlock.SEARCHED, false);
            }
        }
    }

    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        int x = cx * SITE + 8, z = cz * SITE + 8;
        boolean down = exit != null && exit.target() == Sublevel.TARTAREAL_ZONE;
        int y = city ? 152 : down ? 22 : 150 - of(cx, cz, 639) % 8;
        return new Door(x, y, z, SIDES[of(cx, cz, 640) % 4], exit);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        return null;
    }
}
