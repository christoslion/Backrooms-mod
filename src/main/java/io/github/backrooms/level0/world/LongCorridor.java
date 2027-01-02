package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Set;

import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/**
 * Level !: one corridor of a hospital, ten thousand blocks long, and whatever has fallen over in it. {@link Run} is what
 * makes people run. The way is never blocked: in every row there is a gap of at least three blocks.
 */
final class LongCorridor extends Realm {
    static final int LENGTH = 10000, FLOOR = 24;
    private static final int WING = 260, SLOT = 11;

    /** What the corridor is like for the next few hundred blocks. */
    enum Wing { WARD, WINDOWS, LOBBY, FLOODED, COLLAPSED, DARK }

    LongCorridor(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.LEVEL_RUN, seed, features, placement);
        sites().pin(Math.floorDiv(LENGTH, SITE), 0, Sites.Kind.RARE, Sublevel.SNACKROOMS);
        sites().onlyPins(Sites.Kind.values());
    }

    @Override
    BlockState frame() {
        return state(HOSPITAL_WALL);
    }

    private Wing wing(int x) {
        int k = Math.floorDiv(x, WING);
        return k <= 0 ? Wing.WARD : Wing.values()[(k + of(k, 0, 830) % 3) % Wing.values().length];
    }

    private int half(int x) {
        return switch (wing(x)) {
            case LOBBY -> 7;
            case WINDOWS, FLOODED -> 5;
            default -> 4;
        };
    }

    private int high(int x) {
        return wing(x) == Wing.LOBBY ? 8 : wing(x) == Wing.DARK ? 4 : 5;
    }

    /** The middle of the gap in a row of obstacles. */
    private int gap(int slot, int half) {
        return of(slot, 0, 831) % (half * 2 - 1) - half + 1;
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        fill(column, 0, column.length, BEDROCK);
        if (x < -6 || x > LENGTH + 2) return;
        int half = half(x), high = high(x), stand = FLOOR + 1, side = Math.abs(z), roll = of(x, z, 832) % 100;
        if (side > half + 1) {
            if (wing(x) == Wing.WINDOWS && side < half + 9) {
                // There is something like an outside. It is the wrong colour.
                fill(column, FLOOR - 6, FLOOR + 8, AIR);
                column[FLOOR - 6] = state(RED_MURK);
                if (side == half + 6 && Math.floorMod(x, 9) == 0) column[FLOOR - 2] = state(EMERGENCY_LIGHT);
            }
            return;
        }
        if (side == half + 1 || x == -6 || x == LENGTH + 2) {
            for (int h = 0; h <= high; h++) column[FLOOR + h] = state(HOSPITAL_WALL);
            if (wing(x) == Wing.WINDOWS && Math.floorMod(x, 6) < 4 && x < LENGTH) fill(column, stand + 1, stand + 3, state(Blocks.GLASS));
            else if (Math.floorMod(x, 13) == 5 && z < 0) fill(column, stand, stand + 2, state(Blocks.CONCRETE.black()));
            return;
        }
        Wing wing = wing(x);
        column[FLOOR] = state(wing == Wing.COLLAPSED && roll < 30 ? ModBlocks.CRACKED_CONCRETE : HOSPITAL_FLOOR);
        fill(column, stand, stand + high, AIR);
        int roof = stand + high;
        column[roof] = state(ModBlocks.DROP_CEILING_TILE);
        boolean lamp = Math.floorMod(x, wing == Wing.DARK ? 26 : 10) == 2 && side < 2;
        if (lamp) column[roof] = state(of(x, 0, 833) % 100 < 22 ? ModBlocks.FLUORESCENT_LIGHT : EMERGENCY_LIGHT);
        if (x < 24 || x > LENGTH - 24) return;
        if (wing == Wing.COLLAPSED && side > 1 && roll < 7) column[roof - 1] = state(ModBlocks.SAGGING_CABLE);

        int slot = Math.floorDiv(x, SLOT), at = Math.floorMod(x, SLOT), kind = of(slot, 1, 834) % 100, gap = gap(slot, half);
        if (Math.abs(z - gap) <= 1) {
            // Low enough to jump over, now and then.
            if (at == 5 && kind < 14) column[stand] = Blocks.SMOOTH_STONE_SLAB.defaultBlockState();
            return;
        }
        boolean flooded = wing == Wing.FLOODED;
        if (flooded && at < 3) column[FLOOR] = Blocks.WATER.defaultBlockState();
        if (flooded && at < 3) column[FLOOR - 1] = state(HOSPITAL_FLOOR);
        int h = of(slot, z, 835) % 100;
        if (at == 5 && kind < 62) {
            if (h < 34) column[stand] = axis(GURNEY, h % 2 == 0);
            else if (h < 52) column[stand] = facing(ModBlocks.OVERTURNED_CHAIR, SIDES[h % 4]);
            else if (h < 66) column[stand] = facing(ModBlocks.STEEL_LOCKER, SIDES[h % 4]);
            else if (h < 76) fill(column, stand, stand + 2, facing(ModBlocks.MEDICINE_SHELF, Direction.WEST));
        } else if (at == 6 && kind < 40 && h < 30) {
            column[stand] = facing(ModBlocks.FILING_CABINET, SIDES[h % 4]);
        } else if (at > 3 && at < 8 && kind >= 62 && kind < 84) {
            // Part of the ceiling has come down.
            int rubble = 2 - Math.abs(at - 5) + h % 2;
            for (int k = 0; k < rubble; k++) column[stand + k] = state(h % 3 == 0 ? HOSPITAL_WALL : ModBlocks.CRACKED_CONCRETE);
            if (rubble > 0) column[roof] = AIR;
        } else if (at == 5 && kind >= 84 && side == half) {
            column[stand] = facing(ModBlocks.WATER_COOLER, z > 0 ? Direction.NORTH : Direction.SOUTH);
        }
        if (flooded && at < 3 && !column[stand].isAir()) column[FLOOR] = state(HOSPITAL_FLOOR);
    }

    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        return new Door(LENGTH, FLOOR + 1, 0, Direction.WEST, exit);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        return null;
    }

    /** At the very beginning. The door behind has never been there. */
    @Override
    public Spot arrival(int x, int z) {
        return new Spot(2, FLOOR + 1, 0);
    }
}
