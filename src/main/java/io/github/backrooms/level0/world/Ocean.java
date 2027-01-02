package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Set;

import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Level 7, Thalassophobia: an ocean a hundred and forty blocks deep. The way on is in a cave near the top of an
 * underwater mountain. Everything else worth finding floats, or has sunk.
 */
final class Ocean extends Sea {
    private static final int SURFACE = 150, PEAK = 112, CAVE = 97;
    private static final Hut ENTRANCE = new Hut(COLD_CONCRETE, ModBlocks.DAMP_CARPET, COLD_CONCRETE, COLD_CONCRETE);
    private static final Hut WRECK = new Hut(RUSTED_HULL, WET_PLANKS, RUSTED_HULL, RUSTED_HULL);
    private static final Hut STILTS = new Hut(Blocks.SPRUCE_PLANKS, WET_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.STRIPPED_SPRUCE_LOG);
    private static final Hut BEACON = new Hut(ModBlocks.PALE_WALL, WET_PLANKS, RUSTED_HULL, RUSTED_HULL);

    Ocean(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.LEVEL_7, seed, features, placement, SURFACE);
    }

    @Override
    BlockState frame() {
        return state(COLD_CONCRETE);
    }

    @Override
    int reach() {
        return 40;
    }

    @Override
    int biome(int x, int y, int z) {
        return y < 78 ? 1 : 0;
    }

    private int plain(int x, int z) {
        double deep = Noise.smooth(this, x, z, 110, 570);
        // Flat in the shallows of the deep, steep where it drops into the abyss.
        return 12 + (int) Math.round(deep * deep * 56.0 + Noise.rough(this, x, z, 21, 571) * 9.0);
    }

    @Override
    int seabed(int x, int z) {
        int y = plain(x, z);
        int[] main = mainNear(Math.floorDiv(x, SITE), Math.floorDiv(z, SITE));
        if (main == null) return y;
        int mx = main[0] * SITE + SITE / 2, mz = main[1] * SITE + SITE / 2;
        double d = Math.hypot(x - mx, z - mz);
        if (d > 90.0) return y;
        double slope = PEAK - d * 1.15 + (Noise.rough(this, x, z, 13, 572) - 0.5) * Math.min(18.0, d * 0.6);
        return Math.max(y, (int) Math.round(slope));
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        column[0] = BEDROCK;
        int bed = seabed(x, z);
        boolean tar = bed < 24;
        fill(column, 1, bed + 1, state(tar ? TAR : bed > 70 ? Blocks.DEEPSLATE : Blocks.STONE));
        column[bed] = state(tar ? TAR : bed > 70 ? of(x, z, 573) % 3 == 0 ? Blocks.TUFF : Blocks.DEEPSLATE : of(x, z, 573) % 4 == 0 ? Blocks.GRAVEL : Blocks.SAND);
        fill(column, bed + 1, SURFACE + 1, WATER);
        sky(column, x, z, SURFACE + 14, 9);
        skeleton(column, x, z, 72, 574, false);
        if (!tar && bed < 80 && of(x, z, 575) % 160 == 0) fill(column, bed + 1, bed + 2, wet(Blocks.DEAD_TUBE_CORAL_FAN));
        island(column, x, z);
        for (Door door : doorsAround(Math.floorDiv(x, SITE), Math.floorDiv(z, SITE))) {
            if (door.exit() == null) continue;
            if (door.exit().kind() == Sites.Kind.MAIN) {
                cave(column, x, z, door);
            } else if (door.exit().target() == Sublevel.HADAL_ZONE) {
                bell(column, x, z, door);
            } else {
                Hut hut = door.exit().target() == Sublevel.EVACUATION ? WRECK : door.exit().target() == Sublevel.IMPALED_OCEAN ? STILTS : door.exit().target() == Sublevel.FORSAKEN_DEBRIS ? BEACON : ENTRANCE;
                if (hut(column, x, z, door, hut, true) && hut == ENTRANCE) furnish(column, x, z, door);
            }
        }
    }

    /** Somebody used to live in the entrance rooms. The carpet has been under water. */
    private void furnish(BlockState[] column, int x, int z, Door door) {
        int out = out(door, x, z), across = across(door, x, z), y = door.y();
        if (across == -3 && out >= 0 && out <= 4) column[y] = column[y + 1] = facing(DUSTY_BOOKCASE, door.side().getClockWise().getOpposite()).setValue(SearchableBlock.SEARCHED, out % 2 == 0);
        else if (across == 2 && out == 4) column[y] = state(ModBlocks.LONG_TABLE);
        else if (across == 3 && out == 4) column[y] = facing(VELVET_ARMCHAIR, door.side().getClockWise());
        else if (across == 2 && out == 1) column[y] = state(ModBlocks.PUDDLE);
    }

    /** A tunnel leads from the slope to a hole in the floor of a cave that has kept its air. */
    private void cave(BlockState[] column, int x, int z, Door door) {
        int out = out(door, x, z), across = across(door, x, z), y = door.y(), bed = seabed(x, z);
        double d = Math.hypot(out - 3, across);
        if (d < 6.0 + Noise.smooth(this, x, z, 4, 576)) {
            int high = 3 + (int) Math.round((6.5 - d) * 0.5);
            fill(column, y, y + high, AIR);
            column[y - 1] = state(Blocks.DEEPSLATE);
            if (d > 5.0 && Math.floorMod(out * 3 + across, 4) == 0) column[y] = state(Blocks.SEA_LANTERN);
            if (out == 2 && across == 4) column[y] = facing(ModBlocks.SUPPLY_CRATE, door.side()).setValue(SearchableBlock.SEARCHED, false);
        }
        if (out >= 5 && out <= 6 && Math.abs(across) <= 1) column[y - 1] = WATER;
        if (out >= 5 && out <= 60 && Math.abs(across) <= 1 && bed >= y - 5) {
            fill(column, y - 5, y - 1, WATER);
            if (bed < y - 1) return;
            if (out % 8 == 5 && across == 0) column[y - 6] = state(Blocks.SEA_LANTERN);
        }
        // Two lights at the mouth, for anyone who swims past.
        if (out > 6 && Math.abs(across) == 2 && bed >= y - 6 && seabed(x + door.side().getStepX() * 2, z + door.side().getStepZ() * 2) < y - 5) column[y - 3] = state(Blocks.SEA_LANTERN);
    }

    /** Rafts, and now and then an island of furniture that somebody has tarred together. */
    private void island(BlockState[] column, int x, int z) {
        int cx = Math.floorDiv(x, SITE), cz = Math.floorDiv(z, SITE), dx = Math.floorMod(x, SITE) - 8, dz = Math.floorMod(z, SITE) - 8;
        if (isRaft(cx, cz) && Math.abs(dx) <= 2 && Math.abs(dz) <= 2) {
            column[SURFACE] = state((dx + dz) % 2 == 0 ? WET_PLANKS : Blocks.SPRUCE_PLANKS);
            if (dx == 2 && dz == 2) column[SURFACE + 1] = facing(ModBlocks.SUPPLY_CRATE, Direction.NORTH).setValue(SearchableBlock.SEARCHED, of(cx, cz, 578) % 3 == 0);
            if (dx == -2 && dz == -2) column[SURFACE + 1] = state(Blocks.LANTERN);
            return;
        }
        int tx = Math.floorDiv(x, 320), tz = Math.floorDiv(z, 320), h = of(tx, tz, 579);
        if (h % 100 > 62) return;
        int ix = tx * 320 + 160 + h / 100 % 80 - 40, iz = tz * 320 + 160 + h / 8000 % 80 - 40;
        double d = Math.hypot(x - ix, z - iz) + (Noise.rough(this, x, z, 9, 580) - 0.5) * 9.0;
        if (d > 19.0) return;
        int high = Math.max(0, (int) Math.round((17.0 - d) * 0.35));
        int roll = of(x, z, 581) % 100;
        fill(column, SURFACE - 6 + (int) (d / 4.0), SURFACE + 1, state(TAR));
        fill(column, SURFACE + 1, SURFACE + 1 + high, state(roll < 45 ? TAR : roll < 70 ? WET_PLANKS : Blocks.SPRUCE_PLANKS));
        int top = SURFACE + 1 + high;
        if (d > 14.0 && d < 16.0 && roll < 55) column[top] = facing(ModBlocks.SCRAP_BARRICADE, towards(x - ix, z - iz));
        else if (d < 13.0 && roll > 95) column[top] = facing(roll == 96 ? WARDROBE : ModBlocks.SUPPLY_CRATE, SIDES[roll % 4]).setValue(SearchableBlock.SEARCHED, roll == 99);
        else if (d < 13.0 && roll == 90) column[top] = state(ModBlocks.FIRE_BARREL);
    }

    private boolean isRaft(int cx, int cz) {
        return of(cx, cz, 577) % 100 < 9 && sites().at(cx, cz) == null;
    }

    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        int x = cx * SITE + SITE / 2, z = cz * SITE + SITE / 2;
        Direction side = SIDES[of(cx, cz, 582) % 4];
        int y = exit != null && exit.kind() == Sites.Kind.MAIN ? CAVE : exit != null && exit.target() == Sublevel.HADAL_ZONE ? seabed(x, z) + 7 : SURFACE + 2;
        return new Door(x, y, z, side, exit);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        return isRaft(cx, cz) ? new Spot(cx * SITE + 8, SURFACE + 1, cz * SITE + 8) : null;
    }
}
