package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import io.github.backrooms.level0.block.GlowBlock;
import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/** Level 7.8, the Impaled Ocean: villages of houses on stilts in a warm, shallow sea, and round holes in its floor without an end. */
final class StiltSea extends Sea {
    private static final int SURFACE = 36;
    /** Inside Level 7: from its own surface up to that of the ocean, and how much of it is needed there. */
    static final int LIFT = Ocean.SURFACE - SURFACE, TOP = 61;
    private static final int PLOT = 17, VILLAGE = 128;

    /** One house: its middle, half its size, and how high its floor is. */
    private record House(int x, int z, int w, int d, int y, int look) {}

    StiltSea(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.IMPALED_OCEAN, seed, features, placement, SURFACE);
    }

    @Override
    BlockState frame() {
        return state(Blocks.STRIPPED_SPRUCE_LOG);
    }

    /** How deep into one of the Deep Eyes this is, 0 to 1. */
    private double eye(int x, int z) {
        int tx = Math.floorDiv(x, 230), tz = Math.floorDiv(z, 230), h = of(tx, tz, 610);
        if (h % 100 > 55) return 0.0;
        double radius = 22 + h / 100 % 30, d = Math.hypot(x - tx * 230 - 115, z - tz * 230 - 115);
        return Math.clamp((radius - d) / 9.0, 0.0, 1.0);
    }

    @Override
    int seabed(int x, int z) {
        int y = SURFACE - 17 + (int) Math.round(Noise.rough(this, x, z, 27, 611) * 9.0);
        return Math.max(2, y - (int) Math.round(eye(x, z) * 40.0));
    }

    /** The plots of a village that have a house on them. Denser towards the middle. */
    private @Nullable House house(int px, int pz) {
        int h = of(px, pz, 612), x = px * PLOT + 8, z = pz * PLOT + 8;
        int vx = Math.floorDiv(x, VILLAGE) * VILLAGE + 64, vz = Math.floorDiv(z, VILLAGE) * VILLAGE + 64;
        double away = Math.hypot(x - vx, z - vz);
        if (h % 100 > 86 - away * 1.05 || eye(x, z) > 0.0 || depthInside(x, z) < 12) return null;
        return new House(x + h / 100 % 3 - 1, z + h / 300 % 3 - 1, 3 + h / 900 % 3, 3 + h / 2700 % 3, SURFACE + 4 + Math.floorMod(vx * 7 + vz * 3, 4), h / 8100);
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        int bed = seabed(x, z);
        column[0] = BEDROCK;
        fill(column, 1, bed + 1, state(Blocks.STONE));
        column[bed] = state(eye(x, z) > 0.1 ? Blocks.PRISMARINE : Blocks.SAND);
        fill(column, bed + 1, SURFACE + 1, WATER);
        sky(column, x, z, 86, 0);
        if (Math.floorMod(x, 9) == 4 && Math.floorMod(z, 9) == 4) {
            for (int y = SURFACE + 7; y < 84; y += 10) column[y] = state(ModBlocks.GLOW).setValue(GlowBlock.LIGHT, 15);
        }
        reef(column, x, z, bed);
        boolean station = false;
        for (Door door : doorsAround(Math.floorDiv(x, SITE), Math.floorDiv(z, SITE))) {
            station |= hut(column, x, z, door, new Hut(Blocks.SPRUCE_PLANKS, WET_PLANKS, door.exit() != null && door.exit().target() == Sublevel.FORSAKEN_DEBRIS ? Blocks.SNOW_BLOCK : Blocks.DARK_OAK_PLANKS, Blocks.STRIPPED_SPRUCE_LOG), true);
        }
        if (station) return;
        int px = Math.floorDiv(x, PLOT), pz = Math.floorDiv(z, PLOT);
        for (int a = -1; a <= 0; a++) {
            bridge(column, x, z, house(px + a, pz), house(px + a + 1, pz), true);
            bridge(column, x, z, house(px, pz + a), house(px, pz + a + 1), false);
        }
        House house = house(px, pz);
        if (house != null && !isTaken(house)) house(column, x, z, house);
    }

    private void reef(BlockState[] column, int x, int z, int bed) {
        int roll = of(x, z, 613) % 1000;
        double rich = Noise.smooth(this, x, z, 31, 614) + eye(x, z);
        if (bed >= SURFACE - 3 || roll > rich * 210.0) return;
        Block coral = switch (roll % 5) {
            case 0 -> Blocks.TUBE_CORAL_BLOCK;
            case 1 -> Blocks.BRAIN_CORAL_BLOCK;
            case 2 -> Blocks.FIRE_CORAL_BLOCK;
            case 3 -> Blocks.HORN_CORAL_BLOCK;
            default -> Blocks.BUBBLE_CORAL_BLOCK;
        };
        if (roll < 60) fill(column, bed + 1, bed + 2 + roll % 3, state(coral));
        else if (roll < 120) column[bed + 1] = state(Blocks.SEAGRASS);
        else if (roll < 126) column[bed + 1] = Blocks.SEA_PICKLE.defaultBlockState().setValue(BlockStateProperties.PICKLES, 3).setValue(BlockStateProperties.WATERLOGGED, true);
    }

    /** Whether a doorway has been put where this house would be. */
    private boolean isTaken(House house) {
        for (Door door : doorsAround(Math.floorDiv(house.x, SITE), Math.floorDiv(house.z, SITE))) {
            if (Math.abs(door.x() - house.x) < 16 && Math.abs(door.z() - house.z) < 16) return true;
        }
        return false;
    }

    private void house(BlockState[] column, int x, int z, House house) {
        int dx = x - house.x, dz = z - house.z, adx = Math.abs(dx), adz = Math.abs(dz), y = house.y, look = house.look;
        if (adx > house.w + 1 || adz > house.d + 1) return;
        Block wall = switch (look % 4) {
            case 0 -> Blocks.SPRUCE_PLANKS;
            case 1 -> ModBlocks.CORRUGATED_METAL;
            case 2 -> FACADE_PLASTER;
            default -> Blocks.OAK_PLANKS;
        };
        Block post = look % 7 == 0 ? Blocks.CONCRETE.lightGray() : Blocks.STRIPPED_SPRUCE_LOG;
        column[y] = state(WET_PLANKS);
        if (adx == house.w + 1 || adz == house.d + 1) {
            // A walkway all around, so that the bridges always find something.
            if (adx == house.w + 1 && adz == house.d + 1) fill(column, seabed(x, z), y, state(post));
            if (dx == -house.w - 1 && dz == 0) {
                for (int h = SURFACE - 2; h <= y; h++) column[h] = h <= SURFACE ? wet(Blocks.LADDER).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST) : facing(Blocks.LADDER, Direction.WEST);
            }
            return;
        }
        int storeys = look / 7 % 5 == 0 ? 2 : 1, roof = y + 1 + storeys * 4;
        boolean gable = look / 3 % 2 == 0;
        int peak = gable ? house.w - adx : house.d - adz;
        for (int h = roof; h < roof + peak; h++) column[h] = adx == house.w || adz == house.d ? state(wall) : AIR;
        column[roof + peak] = state(look % 11 == 0 ? Blocks.SNOW_BLOCK : Blocks.DARK_OAK_PLANKS);
        boolean edge = adx == house.w || adz == house.d;
        if (edge) {
            if (dx == -house.w && dz == 0) fill(column, y - 3, y, state(post));
            for (int h = y + 1; h < roof; h++) column[h] = state(adx == house.w && adz == house.d ? post : wall);
            if (dz == house.d && dx == 0 || dz == -house.d && dx == 0) fill(column, y + 1, y + 3, AIR);
            else if (adx == house.w && adz % 2 == 1 || adz == house.d && adx == 2) for (int h = y + 2; h < roof; h += 4) column[h] = state(Blocks.GLASS);
            return;
        }
        if (storeys == 2) {
            column[y + 4] = state(Blocks.SPRUCE_PLANKS);
            if (dx == house.w - 1 && dz == house.d - 1) for (int h = y + 1; h <= y + 4; h++) column[h] = facing(Blocks.LADDER, Direction.WEST);
        }
        if (dx == 0 && dz == 0) column[y + 3] = state(Blocks.LANTERN).setValue(BlockStateProperties.HANGING, true);
        else if (dx == 1 - house.w && dz == 1 - house.d) column[y + 1] = facing(ModBlocks.SUPPLY_CRATE, Direction.SOUTH).setValue(SearchableBlock.SEARCHED, look % 5 < 2);
        else if (dx == house.w - 1 && dz == 1 - house.d) column[y + 1] = facing(HOTEL_BED, Direction.SOUTH);
        else if (dx == 1 - house.w && dz == house.d - 1) column[y + 1] = look % 3 == 0 ? state(Blocks.CRAFTING_TABLE) : facing(ModBlocks.OIL_DRUM, Direction.NORTH);
    }

    /** Planks and rope, with a board missing here and there. */
    private void bridge(BlockState[] column, int x, int z, @Nullable House a, @Nullable House b, boolean alongX) {
        if (a == null || b == null || isTaken(a) || isTaken(b) || a.y != b.y) return;
        int from = alongX ? a.x + a.w + 2 : a.z + a.d + 2, to = alongX ? b.x - b.w - 2 : b.z - b.d - 2, at = alongX ? x : z;
        int off = alongX ? z - (a.z + b.z) / 2 : x - (a.x + b.x) / 2;
        if (at < from || at > to || off < 0 || off > 1) return;
        if (off == 1 && percent(x, z, 615, 12)) return;
        column[a.y] = state(Blocks.SPRUCE_PLANKS);
    }

    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        return new Door(cx * SITE + 8, SURFACE + 3, cz * SITE + 8, SIDES[of(cx, cz, 616) % 4], exit);
    }

    @Override
    boolean isSite(int cx, int cz) {
        return eye(cx * SITE + 8, cz * SITE + 8) <= 0.0;
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        House house = house(Math.floorDiv(cx * SITE + 8, PLOT), Math.floorDiv(cz * SITE + 8, PLOT));
        return house == null || isTaken(house) ? null : new Spot(house.x, house.y + 1, house.z + house.d + 1);
    }

    /** Seawalkers stand where the water is shallow enough for them. */
    @Override
    List<Resident> residents(int chunkX, int chunkZ) {
        List<Resident> found = new ArrayList<>();
        int x = (chunkX << 4) + 8, z = (chunkZ << 4) + 8;
        if (of(chunkX, chunkZ, 617) % 100 < 2 && house(Math.floorDiv(x, PLOT), Math.floorDiv(z, PLOT)) == null) found.add(new Resident(ModEntities.SEAWALKER, x, seabed(x, z) + 1, z, of(x, z, 618) % 360));
        return found;
    }
}
