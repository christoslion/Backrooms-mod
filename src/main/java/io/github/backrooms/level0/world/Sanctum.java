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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/**
 * The Sanctum Subterraneous: a fortress of the Eyes of Argos in a cavern without an end. A pool lies around it, a forge
 * burns in its middle with a pyre on top, and its walls hold a courtyard, an archive, a statue and a tower.
 */
final class Sanctum extends Realm {
    private static final int TILE = 224, GROUND = 30, FLAT = 58, WALL = 42, POOL = 47;
    /** Where the forge is hollow, and the height of the platform with the pyre. */
    private static final int FORGE = 11, PYRE = 12;

    private record Fort(int x, int z, boolean turned, int hash) {}

    Sanctum(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.SANCTUM, seed, features, placement);
    }

    @Override
    BlockState frame() {
        return state(SANCTUM_BRICK);
    }

    private Fort fort(int x, int z) {
        int tx = Math.floorDiv(x, TILE), tz = Math.floorDiv(z, TILE), h = of(tx, tz, 680);
        return new Fort(tx * TILE + 92 + h % 40, tz * TILE + 92 + h / 40 % 40, h / 1600 % 2 == 0, h);
    }

    /** The middle of the fort that is closest to being here. */
    int[] middle(int x, int z) {
        Fort fort = fort(x, z);
        return new int[] {fort.x, fort.z};
    }

    /** Where somebody could come in through the wall of the cavern, as floors. */
    List<Spot> openings(Zone zone) {
        List<Spot> found = new ArrayList<>();
        BlockState[] column = new BlockState[Realms.height(sublevel)];
        for (int k = 0; k < 48; k++) {
            int x = zone.x + (int) Math.round(Math.cos(k * Math.PI / 24.0) * (zone.radius - 14)), z = zone.z + (int) Math.round(Math.sin(k * Math.PI / 24.0) * (zone.radius - 14));
            java.util.Arrays.fill(column, AIR);
            paint(column, x, z);
            int y = ground(x, z);
            if (column[y].canOcclude() && column[y + 1].isAir() && column[y + 2].isAir() && column[y + 4].isAir()) found.add(new Spot(x, y, z));
        }
        return found;
    }

    private int natural(int x, int z) {
        return GROUND + (int) Math.round((Noise.rough(this, x, z, 41, 681) - 0.5) * 20.0);
    }

    private int ground(int x, int z) {
        Fort fort = fort(x, z);
        double t = Math.clamp((Math.hypot(x - fort.x, z - fort.z) - FLAT) / 16.0, 0.0, 1.0);
        return (int) Math.round(Noise.lerp(t, GROUND, natural(x, z)));
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        Fort fort = fort(x, z);
        int dx = x - fort.x, dz = z - fort.z, y = ground(x, z);
        double d = Math.hypot(dx, dz);
        cavern(column, x, z, y, d);
        if (d > FLAT) return;
        int u = fort.turned ? dz : dx, v = fort.turned ? dx : dz;
        fort(column, x, z, u, v, d, fort);
    }

    /** High, dark, and held up by pillars nobody has built. */
    private void cavern(BlockState[] column, int x, int z, int y, double d) {
        int top = column.length - 1;
        column[0] = BEDROCK;
        fill(column, 1, top, state(Blocks.DEEPSLATE));
        column[top] = BEDROCK;
        double pillar = Noise.rough(this, x, z, 23, 683), open = Math.clamp((d - FLAT) / 12.0, 0.0, 1.0);
        int roof = 64 + (int) Math.round(Noise.rough(this, x, z, 37, 684) * 34.0 + (1.0 - open) * 14.0) - (int) (open * Math.max(0.0, pillar - 0.62) * 420.0);
        if (roof <= y + 3) return;
        fill(column, y + 1, Math.min(roof, top - 2), AIR);
        int roll = of(x, z, 685) % 1000;
        column[y] = state(roll < 120 ? Blocks.GRAVEL : roll < 400 ? Blocks.TUFF : Blocks.DEEPSLATE);
        // Rivers, never deeper than a person.
        double river = Math.abs(Noise.smooth(this, x, z, 58, 686) - 0.5);
        if (d > FLAT + 4 && river < 0.035) {
            fill(column, y - (river < 0.02 ? 1 : 0), y + 1, state(Blocks.WATER));
            return;
        }
        if (d < FLAT + 2 || isDoorstep(x, z, y + 1, 4)) return;
        if (roll < 20) fill(column, y + 1, y + 2 + roll % 5, state(Blocks.DRIPSTONE_BLOCK));
        else if (roll < 32) column[y + 1] = state(GLOW_FUNGUS);
        else if (roll < 36) column[y + 1] = state(Blocks.SOUL_LANTERN);
        if (roll > 970 && roof - y > 16) fill(column, roof - roll % 9, roof, state(Blocks.DRIPSTONE_BLOCK));
    }

    private BlockState stone(int x, int y, int z) {
        int roll = of(x, z * 64 + y, 687) % 100;
        return state(roll < 78 ? SANCTUM_BRICK : roll < 90 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.POLISHED_DEEPSLATE);
    }

    private void fort(BlockState[] column, int x, int z, int u, int v, double d, Fort fort) {
        int y = GROUND;
        fill(column, y + 1, y + 34, AIR);
        boolean axis = Math.abs(u) <= 2 || Math.abs(v) <= 2;
        // The Pool of Penitent Solace, with four ways across it.
        if (d > WALL + 1.0) {
            if (d > POOL + 5.0) return;
            column[y] = axis ? state(SANCTUM_TILE) : state(Blocks.WATER);
            if (!axis) column[y - 1] = state(Math.floorMod(u + v, 9) == 0 ? Blocks.SEA_LANTERN : SANCTUM_TILE);
            else if (Math.abs(u) == 2 && Math.abs(v) == POOL || Math.abs(v) == 2 && Math.abs(u) == POOL) {
                fill(column, y + 1, y + 4, state(Blocks.DEEPSLATE_BRICK_WALL));
                column[y + 4] = state(Blocks.SOUL_LANTERN);
            }
            return;
        }
        column[y] = state(Math.floorMod(u, 6) == 0 || Math.floorMod(v, 6) == 0 ? SANCTUM_TILE : Blocks.DEEPSLATE_TILES);
        if (d > WALL - 2.2) {
            // The wall, wide enough to walk on.
            boolean gate = axis;
            for (int h = 1; h <= 12; h++) column[y + h] = stone(x, y + h, z);
            if (gate) fill(column, y + 1, y + (Math.abs(u) == 2 || Math.abs(v) == 2 ? 5 : 6), AIR);
            if (d > WALL - 0.1 && Math.floorMod(u + v, 3) != 0) column[y + 13] = stone(x, y + 13, z);
            else if (gate && Math.abs(u) + Math.abs(v) < WALL + 1) column[y + 8] = state(ARGOS_EYE);
            return;
        }
        // Steps up to the wall, in the north-east.
        if (u > 18 && u < 31 && v == -27 - (u < 24 ? 0 : 1) + 1) {
            int step = u - 18;
            fill(column, y + 1, y + step, stone(x, y, z));
            column[y + step] = facing(Blocks.DEEPSLATE_BRICK_STAIRS, towards(fort.turned ? 0 : 1, fort.turned ? 1 : 0));
            return;
        }
        if (u >= 31 && u <= 34 && v <= -25 && v >= -30) {
            fill(column, y + 1, y + 13, stone(x, y, z));
            return;
        }
        if (d < FORGE + 4.0) forge(column, x, z, u, v, d, fort);
        else if (u >= -36 && u <= -17 && Math.abs(v) <= 12 && d < WALL - 3) courtyard(column, u + 36, v + 12, fort);
        else if (u >= 18 && u <= 37 && Math.abs(v) <= 11 && d < WALL - 3) archive(column, x, z, u - 18, v + 11, fort);
        else if (v <= -20 && v >= -34 && Math.abs(u) <= 9) statue(column, x, z, u, v + 27, fort);
        else if (u >= -24 && u <= -14 && v >= 18 && v <= 28) tower(column, x, z, u + 24, v - 18, fort);
        else if (u >= 10 && u <= 26 && v >= 18 && v <= 30) barracks(column, x, z, u - 10, v - 18, fort);
        else if (Math.floorMod(u, 12) == 6 && Math.floorMod(v, 12) == 6) {
            fill(column, y + 1, y + 3, state(Blocks.DEEPSLATE_BRICK_WALL));
            column[y + 3] = state(Blocks.LANTERN);
        }
    }

    /** The Forge of the Dauntless Victor, and above it the Pyre of Ardent Fury. */
    private void forge(BlockState[] column, int x, int z, int u, int v, double d, Fort fort) {
        int y = GROUND;
        double angle = (Math.atan2(v, u) + Math.PI) / (Math.PI * 2.0);
        if (d > FORGE + 0.8) {
            // A ramp around the outside, once around to the platform.
            int h = (int) Math.floor(angle * (PYRE + 1));
            if (h > 0) {
                fill(column, y + 1, y + h, stone(x, y, z));
                column[y + h] = state(SANCTUM_BRICK);
                // The ways in go underneath.
                if (h > 3 && isForgeDoor(u, v)) fill(column, y + 1, y + 4, AIR);
            }
            return;
        }
        boolean wall = d > FORGE - 0.8;
        if (wall) {
            for (int h = 1; h < PYRE; h++) column[y + h] = stone(x, y + h, z);
            if (isForgeDoor(u, v)) fill(column, y + 1, y + 4, AIR);
        } else if (d < 4.0) {
            fill(column, y - 3, y + 1, state(Blocks.LAVA));
            column[y - 4] = state(SANCTUM_TILE);
        } else if (d < 5.0) {
            column[y + 1] = state(Blocks.IRON_BARS);
        } else if (Math.floorMod(u, 5) == 0 && Math.floorMod(v, 5) == 0) {
            column[y + 1] = state(Math.floorMod(u, 10) == 0 ? Blocks.ANVIL : Blocks.BLAST_FURNACE);
        } else if (Math.abs(u) == 7 && v == 3) {
            column[y + 1] = facing(ModBlocks.SUPPLY_CRATE, Direction.NORTH).setValue(SearchableBlock.SEARCHED, false);
        }
        column[y + PYRE] = state(d < 3.0 ? Blocks.IRON_BARS : SANCTUM_TILE);
        if (wall) column[y + PYRE + 1] = angle < 0.1 || angle > 0.9 ? AIR : state(Blocks.DEEPSLATE_BRICK_WALL);
        else if (d < 2.0) {
            column[y + PYRE] = state(Blocks.NETHERRACK);
            column[y + PYRE + 1] = state(Blocks.CAMPFIRE).setValue(BlockStateProperties.LIT, true);
        } else if (d < 3.2) {
            column[y + PYRE + 1] = state(BRONZE_RIM);
        }
    }

    private static boolean isForgeDoor(int u, int v) {
        return Math.abs(v) <= 1 && u < 0 || Math.abs(u) <= 1 && v > 0;
    }

    /** The Grounds of Obdurate Virtue. Wounds close here as fast as they are made. */
    private void courtyard(BlockState[] column, int a, int b, Fort fort) {
        int y = GROUND, edge = Math.min(Math.min(a, 19 - a), Math.min(b, 24 - b));
        if (edge == 0) {
            if (a % 4 == 0 && b % 4 == 0 || a % 4 == 0 && (b == 0 || b == 24)) {
                fill(column, y + 1, y + 5, state(SANCTUM_BRICK));
                column[y + 5] = state(SANCTUM_TILE);
            }
            return;
        }
        column[y] = state(edge == 1 ? SANCTUM_TILE : HALLOWED_SAND);
        if (edge == 3 && a % 6 == 3 && b % 6 == 3) {
            fill(column, y + 1, y + 3, state(Blocks.HAY_BLOCK));
        }
    }

    /** The Archive of Assidual Acuity, above the living quarters. */
    private void archive(BlockState[] column, int x, int z, int a, int b, Fort fort) {
        int y = GROUND, edge = Math.min(Math.min(a, 19 - a), Math.min(b, 22 - b));
        column[y + 6] = state(SANCTUM_TILE);
        column[y + 13] = state(SANCTUM_BRICK);
        if (edge == 0) {
            for (int h = 1; h < 13; h++) column[y + h] = stone(x, y + h, z);
            if (a == 0 && Math.abs(b - 11) <= 1) fill(column, y + 1, y + 4, AIR);
            else if (b % 4 == 2 || a % 4 == 2) column[y + 9] = column[y + 10] = state(Blocks.STAINED_GLASS.cyan());
            return;
        }
        // Stairs along the far wall.
        if (a == 18 && b >= 4 && b <= 10) {
            int step = b - 4;
            fill(column, y + 5, y + 7, AIR);
            if (step > 0) {
                fill(column, y + 1, y + step, state(SANCTUM_BRICK));
                column[y + step] = facing(Blocks.DEEPSLATE_BRICK_STAIRS, fort.turned ? Direction.EAST : Direction.SOUTH);
            }
            return;
        }
        if (a == 17 && b >= 4 && b <= 9) column[y + 7] = state(Blocks.DEEPSLATE_BRICK_WALL);
        Direction north = fort.turned ? Direction.WEST : Direction.NORTH;
        if (a == 9 && b != 5 && b != 17 && b != 11) fill(column, y + 1, y + 6, state(SANCTUM_BRICK));
        else if (b == 1 && a % 3 == 1) column[y + 1] = facing(HOTEL_BED, north.getOpposite());
        else if (b == 21 && a % 4 == 2) column[y + 1] = facing(WARDROBE, north).setValue(SearchableBlock.SEARCHED, percent(x, z, 688, 50));
        else if (b == 11 && a > 11 && a < 16) column[y + 1] = state(ModBlocks.LONG_TABLE);
        if (Math.floorMod(b, 4) == 2 && a > 2 && a < 15 && a != 8 && a != 9) {
            for (int h = 7; h < 10; h++) column[y + h] = facing(DUSTY_BOOKCASE, north.getOpposite()).setValue(SearchableBlock.SEARCHED, h != 8 || percent(x, z, 689, 55));
        } else if (a == 2 && b % 5 == 0) {
            column[y + 7] = state(READING_DESK);
        }
        if (a % 6 == 3 && b % 6 == 4) {
            column[y + 5] = state(Blocks.LANTERN).setValue(BlockStateProperties.HANGING, true);
            column[y + 12] = state(Blocks.SOUL_LANTERN).setValue(BlockStateProperties.HANGING, true);
        }
    }

    /** The Monument of Resolute Reverence: Argos, as tall as the cavern allows, above the tombs. */
    private void statue(BlockState[] column, int x, int z, int u, int w, Fort fort) {
        int y = GROUND, side = Math.abs(u);
        boolean base = side <= 7 && Math.abs(w) <= 6;
        if (!base) return;
        // The tombs are inside the base, with a door to the south.
        fill(column, y + 1, y + 6, stone(x, y, z));
        if (side <= 5 && Math.abs(w) <= 4) {
            fill(column, y + 1, y + 5, AIR);
            if (side >= 3 && side <= 4 && w % 3 == 0) column[y + 1] = state(GRAVESTONE);
            else if (side == 5 && w == -3) column[y + 1] = facing(ModBlocks.SUPPLY_CRATE, Direction.SOUTH).setValue(SearchableBlock.SEARCHED, false);
            else if (u == 0 && w == -4) column[y + 1] = state(Blocks.SOUL_LANTERN);
        }
        if (side <= 1 && w >= 4) fill(column, y + 1, y + 4, AIR);
        BlockState stone = state(ModBlocks.BRUTALIST_CONCRETE), cloth = state(SANCTUM_BRICK);
        int s = y + 6;
        if (side >= 1 && side <= 3 && Math.abs(w) <= 2) fill(column, s, s + 9, cloth);
        if (side <= 4 && Math.abs(w) <= 2) fill(column, s + 9, s + 20, side <= 1 && w == 2 ? state(ARGOS_EYE) : stone);
        if (side >= 5 && side <= 6 && Math.abs(w) <= 1) fill(column, s + 9, s + 20, cloth);
        if (side <= 2 && Math.abs(w) <= 2) fill(column, s + 20, s + 26, stone);
        if (w == 2 && side == 1) column[s + 23] = state(ARGOS_EYE);
        // Both hands hold a sword that stands in front of it.
        if (u == 0 && w == 4) fill(column, s, s + 15, state(BRONZE_RIM));
        if (side <= 2 && w == 4) column[s + 12] = state(BRONZE_RIM);
    }

    /** The Tower of Ceaseless Vigil. Its eyes are dark. */
    private void tower(BlockState[] column, int x, int z, int a, int b, Fort fort) {
        int y = GROUND, edge = Math.min(Math.min(a, 10 - a), Math.min(b, 10 - b)), high = 28;
        if (edge < 1) return;
        column[y + high] = state(SANCTUM_TILE);
        if (edge == 1) {
            for (int h = 1; h < high + 2; h++) column[y + h] = h > high && (a + b) % 2 == 0 ? AIR : stone(x, y + h, z);
            if (b == 1 && Math.abs(a - 5) <= 1) fill(column, y + 1, y + 4, AIR);
            for (int h = 8; h < high; h += 7) if (a == 5 || b == 5) column[y + h] = column[y + h + 1] = AIR;
            if (b == 1 && Math.abs(a - 5) == 2) column[y + 23] = column[y + 24] = state(Blocks.STAINED_GLASS.black());
            return;
        }
        for (int h = 7; h < high; h += 7) column[y + h] = state(Blocks.DARK_OAK_PLANKS);
        if (a == 2 && b == 8) {
            for (int h = 1; h <= high; h++) column[y + h] = facing(Blocks.LADDER, fort.turned ? Direction.WEST : Direction.NORTH);
        } else if (a == 8 && b == 8) {
            for (int h = 7; h < high; h += 14) column[y + h + 1] = facing(ModBlocks.SUPPLY_CRATE, Direction.NORTH).setValue(SearchableBlock.SEARCHED, h > 20);
        } else if (a == 5 && b == 5) {
            for (int h = 6; h < high; h += 7) column[y + h] = state(Blocks.LANTERN).setValue(BlockStateProperties.HANGING, true);
        }
    }

    private void barracks(BlockState[] column, int x, int z, int a, int b, Fort fort) {
        int y = GROUND, edge = Math.min(Math.min(a, 16 - a), Math.min(b, 12 - b));
        int roof = 5 + Math.min(b, 12 - b) / 2;
        column[y + roof] = state(Blocks.DEEPSLATE_TILES);
        if (edge == 0) {
            for (int h = 1; h < roof; h++) column[y + h] = stone(x, y + h, z);
            if (b == 0 && Math.abs(a - 8) <= 1) fill(column, y + 1, y + 4, AIR);
            return;
        }
        Direction north = fort.turned ? Direction.WEST : Direction.NORTH;
        if (b == 11 && a % 3 == 1) column[y + 1] = facing(ModBlocks.BUNK_BED, north);
        else if (b == 11 && a % 3 == 2) column[y + 1] = facing(ModBlocks.STEEL_LOCKER, north).setValue(SearchableBlock.SEARCHED, percent(x, z, 690, 60));
        else if (b == 5 && a > 3 && a < 13) column[y + 1] = state(ModBlocks.LONG_TABLE);
        else if (a == 8 && b == 8) column[y + 4] = state(Blocks.LANTERN).setValue(BlockStateProperties.HANGING, true);
    }

    // ------------------------------------------------------------------ doorways and guards

    @Override
    boolean isSite(int cx, int cz) {
        int x = cx * SITE + 8, z = cz * SITE + 8;
        Fort fort = fort(x, z);
        return Math.hypot(x - fort.x, z - fort.z) > FLAT + 8 && !isSolid(x, z) && !isSolid(x + 4, z) && !isSolid(x - 4, z) && !isSolid(x, z + 4) && !isSolid(x, z - 4);
    }

    /** Whether a pillar stands here. */
    private boolean isSolid(int x, int z) {
        return Noise.rough(this, x, z, 23, 683) > 0.66 || Math.abs(Noise.smooth(this, x, z, 58, 686) - 0.5) < 0.05;
    }

    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        int x = cx * SITE + 8, z = cz * SITE + 8;
        Direction side = SIDES[of(cx, cz, 691) % 4];
        return new Door(x, ground(x + side.getStepX() * 2, z + side.getStepZ() * 2) + 1, z, side, exit);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        int x = cx * SITE + 8, z = cz * SITE + 8;
        return isSite(cx, cz) ? new Spot(x, ground(x, z) + 1, z) : null;
    }

    @Override
    List<Resident> residents(int chunkX, int chunkZ) {
        List<Resident> found = new ArrayList<>();
        Fort fort = fort((chunkX << 4) + 8, (chunkZ << 4) + 8);
        int[][] posts = {{5, 38}, {-5, 38}, {5, -38}, {14, 3}, {-15, 3}, {38, 4}, {0, -18}, {-12, 24}};
        for (int[] post : posts) {
            int x = fort.x + (fort.turned ? post[1] : post[0]), z = fort.z + (fort.turned ? post[0] : post[1]);
            if (x >> 4 == chunkX && z >> 4 == chunkZ) found.add(new Resident(ModEntities.SANCTUM_GUARDIAN, x, GROUND + 1, z, 0.0F));
        }
        return found;
    }
}
