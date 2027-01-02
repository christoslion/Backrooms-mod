package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Set;

import io.github.backrooms.level0.block.GlowBlock;
import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/**
 * Level 7.6: one abandoned cruise ship on an empty sea. Its decks are gone, and somebody has built platforms of shelves
 * instead, from just above the water to right below the sky. The bottom of it has been flooded for a long time.
 */
final class Evacuation extends Sea {
    private static final int SURFACE = 20, STEP = 18, HIGHEST = 54;
    /** Platforms that are at least this high above the water have something worth climbing for. */
    private static final int DRY = 17;
    /** Half its length, half its width, and the height of what is left of the upper deck. */
    private static final int LENGTH = 168, BEAM = 40, DECK = 62;
    private final int midX, midZ;

    Evacuation(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.EVACUATION, seed, features, placement, SURFACE);
        int[] middle = placement.unique(Feature.EVACUATION.id, new int[] {Realms.farHome(placement), 0});
        midX = middle[0];
        midZ = middle[1];
        sites().pin(Math.floorDiv(midX, SITE), Math.floorDiv(midZ, SITE), Sites.Kind.RETURN, Sublevel.LEVEL_7);
        sites().onlyPins(Sites.Kind.values());
    }

    /** Half the width of the ship at some distance from its middle: blunt at the stern, pointed at the bow, and narrower below. */
    private double beam(int a, int y) {
        double along = a / (double) LENGTH, end = a > 0 ? Math.pow(Math.max(0.0, 1.0 - along * along * along), 0.8) : Math.pow(Math.max(0.0, 1.0 - Math.pow(-along, 9.0)), 0.5);
        double low = Math.clamp((SURFACE - 2 - y) / 18.0, 0.0, 1.0);
        return BEAM * end * (1.0 - low * low * 0.45) + Math.max(0, y - SURFACE) * 0.05 * end;
    }

    @Override
    BlockState frame() {
        return state(RUSTED_HULL);
    }

    @Override
    int seabed(int x, int z) {
        // Inside, whatever has come down over the years. Outside, far below.
        return isAboard(x, z, 0) ? SURFACE - 8 - (int) (Noise.smooth(this, x, z, 19, 590) * 8.0) : 2;
    }

    /** Whether somebody here is inside of the hull, and at least so far away from it. */
    private boolean isAboard(int x, int z, int margin) {
        return Math.abs(z - midZ) < beam(x - midX, SURFACE) - 1.0 - margin;
    }

    private boolean isAboard(Platform p) {
        int reach = Math.max(p.w, p.d) + 2;
        return isAboard(p.x - reach, p.z, p.d + 1) && isAboard(p.x + reach, p.z, p.d + 1);
    }

    /** The middle of a platform, how high it is, and how far it reaches. */
    private record Platform(int x, int y, int z, int w, int d) {}

    private Platform platform(int px, int pz) {
        int h = of(px, pz, 591);
        int y = SURFACE + 3 + (int) Math.round(Noise.smooth(this, px * STEP, pz * STEP, 74, 592) * (HIGHEST - SURFACE - 6) + h % 4);
        return new Platform(px * STEP + 9 + h / 4 % 5 - 2, y, pz * STEP + 9 + h / 20 % 5 - 2, 3 + h / 100 % 3, 3 + h / 300 % 3);
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        int a = x - midX, across = Math.abs(z - midZ);
        column[0] = BEDROCK;
        fill(column, 1, 3, state(Blocks.STONE));
        fill(column, 3, SURFACE + 1, WATER);
        sky(column, x, z, column.length - 8, 8);
        if (Math.floorMod(x, 9) == 4 && Math.floorMod(z, 9) == 4) {
            for (int y = SURFACE + 16; y < column.length - 12; y += 9) column[y] = state(ModBlocks.GLOW).setValue(GlowBlock.LIGHT, 9);
        }
        if (Math.abs(a) > LENGTH + 1 || across > BEAM + 4) return;
        hull(column, x, z, a, across);
        int px = Math.floorDiv(x, STEP), pz = Math.floorDiv(z, STEP);
        for (int k = -1; k <= 1; k++) {
            for (int b = -1; b <= 1; b++) platform(column, x, z, px + k, pz + b);
        }
        // The only way up to the bridge starts in the water.
        if (z == midZ && a == -85) fill(column, SURFACE - 3, DECK, state(Blocks.STRIPPED_SPRUCE_LOG));
        if (z == midZ && a == -84) for (int y = SURFACE - 3; y <= DECK; y++) column[y] = y <= SURFACE ? wet(Blocks.LADDER).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST) : facing(Blocks.LADDER, Direction.EAST);
    }

    /** Plates with cracks in them that one could drive a car through, ribs, and the rest of a deck with two funnels. */
    private void hull(BlockState[] column, int x, int z, int a, int across) {
        if (isAboard(x, z, 0)) {
            int bed = seabed(x, z);
            for (int y = 3; y <= bed; y++) if (across < beam(a, y)) column[y] = state(of(x, z * 64 + y, 596) % 5 == 0 ? ModBlocks.CORRUGATED_METAL : RUSTED_HULL);
            // Nothing can be seen down there.
            if (of(x, z, 597) % 3 == 0) fill(column, bed + 1, SURFACE - 3, state(DIM_MURK));
        }
        boolean rib = Math.floorMod(a, 14) < 2;
        for (int y = 3; y <= DECK + 2; y++) {
            double beam = beam(a, y);
            if (beam <= 0.5 || across > beam || across <= beam - (rib && y > SURFACE ? 3.2 : 1.6)) continue;
            if (isCrack(a, y, z > midZ)) {
                if (y > SURFACE) column[y] = AIR;
                continue;
            }
            boolean porthole = y > SURFACE + 12 && y % 9 == 5 && Math.floorMod(a, 7) == 3 && !rib;
            column[y] = state(porthole ? Blocks.GLASS : y == SURFACE + 2 || y == DECK - 3 ? ModBlocks.WHITE_BRICK : RUSTED_HULL);
        }
        double rim = beam(a, DECK);
        boolean bridge = a > -118 && a < -84, bow = a > LENGTH - 46;
        double funnel = Math.min(Math.hypot(a + 34, z - midZ), Math.hypot(a - 22, z - midZ));
        // What is left of the upper deck. In between is the sky.
        if (across < rim - 1.0 && (across > rim - 6.0 + Noise.rough(this, x, z, 7, 598) * 3.0 || bridge || bow || funnel < 11.0)) {
            column[DECK] = state(of(x, z, 599) % 7 == 0 ? Blocks.SPRUCE_PLANKS : WET_PLANKS);
            if (across > rim - 2.2) column[DECK + 1] = axis(BALCONY_RAILING, true);
        }
        if (funnel < 6.0) {
            for (int y = DECK + 1; y < DECK + 24; y++) column[y] = funnel > 4.6 ? state(y > DECK + 17 ? Blocks.CONCRETE.black() : y > DECK + 12 ? Blocks.CONCRETE.red() : ModBlocks.WHITE_BRICK) : AIR;
        }
        if (bridge && across < 22 && a > -114 && a < -88) {
            boolean wall = across == 21 || a == -113 || a == -89;
            for (int k = 0; k < 3; k++) {
                int y = DECK + k * 5;
                column[y] = state(WALNUT_FLOOR);
                for (int h = 1; h < 5; h++) column[y + h] = !wall ? AIR : state((h == 2 || h == 3) && Math.floorMod(across + a, 4) != 0 ? Blocks.GLASS : ModBlocks.WHITE_BRICK);
                if (wall && a == -89 && across < 2 && k == 0) fill(column, y + 1, y + 4, AIR);
                if (a == -100 && z - midZ == 3) column[y + 4] = state(Blocks.LANTERN).setValue(BlockStateProperties.HANGING, true);
                if (a == -111 && across % 4 == 1 && across < 20) column[y + 1] = facing(k == 1 ? ModBlocks.CONTROL_DESK : HOTEL_BED, Direction.EAST);
                if (a == -91 && across == 12) column[y + 1] = facing(ModBlocks.SUPPLY_CRATE, Direction.WEST).setValue(SearchableBlock.SEARCHED, k == 0);
            }
            column[DECK + 15] = state(ModBlocks.WHITE_BRICK);
            if (a == -100 && z - midZ == 0) for (int y = DECK + 1; y < DECK + 11; y++) column[y] = facing(Blocks.LADDER, Direction.EAST);
            if (a == -101 && z - midZ == 0) fill(column, DECK + 1, DECK + 11, state(WALNUT_FLOOR));
        }
    }

    /** Every now and then, from the water up. They are how people get in, and out. */
    private boolean isCrack(int a, int y, boolean south) {
        int tile = Math.floorDiv(a, 44), h = of(tile, south ? 1 : 0, 593), at = tile * 44 + 12 + h % 20;
        if (h / 20 % 10 > 6) return false;
        double wide = 3.6 - Math.abs(y - SURFACE - 1) * 0.55 + of(y, tile, 589) % 3 * 0.5;
        return Math.abs(a - at - (y - SURFACE) / 3) < wide;
    }

    private void platform(BlockState[] column, int x, int z, int px, int pz) {
        Platform p = platform(px, pz);
        int dx = x - p.x, dz = z - p.z;
        if (!isAboard(p)) return;
        Platform east = platform(px + 1, pz), south = platform(px, pz + 1);
        if (isAboard(east)) bridge(column, x, z, p, east, true);
        if (isAboard(south)) bridge(column, x, z, p, south, false);
        if (Math.abs(dx) > p.w || Math.abs(dz) > p.d) return;
        boolean edge = Math.abs(dx) == p.w || Math.abs(dz) == p.d, corner = Math.abs(dx) == p.w && Math.abs(dz) == p.d;
        column[p.y] = state((x + z) % 5 == 0 ? Blocks.SPRUCE_PLANKS : WET_PLANKS);
        if (corner) fill(column, seabed(x, z), p.y, state(RUSTED_HULL));
        // Nobody has to stay in the water: every platform has a ladder.
        if (dx == -p.w && dz == 0) {
            for (int y = seabed(x, z) + 1; y <= p.y; y++) column[y] = y <= SURFACE ? wet(Blocks.LADDER).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST) : facing(Blocks.LADDER, Direction.WEST);
        }
        if (dx == 1 - p.w && dz == 0) fill(column, seabed(x, z), p.y, state(Blocks.STRIPPED_SPRUCE_LOG));
        if (edge || isDoorstep(p.x, p.z, p.y + 1, 8) || Math.abs(dx) < 2 || Math.abs(dz) < 2) return;
        int roll = of(x, z, 594) % 100;
        boolean high = p.y > SURFACE + DRY;
        if (dx == 2 && dz == 2 && high) {
            // A reward for everybody who has come this far up. It has stayed dry.
            column[p.y + 1] = facing(ModBlocks.SUPPLY_CRATE, Direction.NORTH).setValue(SearchableBlock.SEARCHED, false);
        } else if (dx == -2 && dz == 2 && of(px, pz, 588) % 3 == 0) {
            // Somebody has given speeches here.
            column[p.y] = state(HOTEL_MARBLE);
            column[p.y + 1] = facing(Blocks.LECTERN, Direction.NORTH);
        } else if (Math.abs(dz) == p.d - 1 && roll < 75) {
            // Shelves in no order at all, most of them empty, stacked higher than is wise.
            int stack = 1 + of(px, pz, 595) % 4;
            for (int k = 0; k < stack; k++) column[p.y + 1 + k] = facing(DUSTY_BOOKCASE, dz > 0 ? Direction.NORTH : Direction.SOUTH).setValue(SearchableBlock.SEARCHED, roll % 7 != k);
        } else if (roll > 94) {
            column[p.y + 1] = facing(VELVET_ARMCHAIR, SIDES[roll % 4]);
        }
    }

    /** Stairs or planks between the edges of two platforms. */
    private void bridge(BlockState[] column, int x, int z, Platform a, Platform b, boolean alongX) {
        int from = alongX ? a.x + a.w + 1 : a.z + a.d + 1, to = alongX ? b.x - b.w - 1 : b.z - b.d - 1;
        int at = alongX ? x : z, middle = alongX ? Math.clamp(a.z, b.z - b.d + 1, b.z + b.d - 1) : Math.clamp(a.x, b.x - b.w + 1, b.x + b.w - 1);
        int off = (alongX ? z : x) - middle;
        if (at < from || at > to || Math.abs(off) > 1) return;
        int length = to - from + 1, rise = b.y - a.y;
        // Steep at the ends and flat in the middle would be a ladder. This is as even as blocks allow.
        int step = (int) Math.round((at - from + 1) * rise / (double) (length + 1)), y = a.y + step;
        int before = a.y + (int) Math.round((at - from) * rise / (double) (length + 1));
        if (y != before || at == from && rise < 0) {
            Direction up = alongX ? rise > 0 ? Direction.EAST : Direction.WEST : rise > 0 ? Direction.SOUTH : Direction.NORTH;
            column[y] = facing(Blocks.SPRUCE_STAIRS, up);
            if (rise < 0) column[y] = state(WET_PLANKS);
        } else {
            column[y] = state(WET_PLANKS);
        }
        if (Math.abs(off) == 1 && Math.floorMod(at, 4) == 0 && rise == 0) column[y + 1] = axis(BALCONY_RAILING, alongX);
    }

    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        Platform p = platform(Math.floorDiv(midX + 8, STEP), Math.floorDiv(midZ + 8, STEP));
        // At one end, looking along the platform. Nothing else stands on it then, but the bridges stay free.
        return new Door(p.x + 1, p.y + 1, p.z - p.d + 1, Direction.SOUTH, exit);
    }

    /** One of the platforms in the middle of the ship. */
    @Override
    @Nullable Spot stand(int cx, int cz) {
        Platform p = platform(Math.floorDiv(cx * SITE + 8, STEP), Math.floorDiv(cz * SITE + 8, STEP));
        return sites().at(Math.floorDiv(p.x, SITE), Math.floorDiv(p.z, SITE)) != null || !isAboard(p) ? null : new Spot(p.x, p.y + 1, p.z);
    }
}
