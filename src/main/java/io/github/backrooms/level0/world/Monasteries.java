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

/**
 * Level 5.5, The Ruined Monasteries: a plain under a low sky, and what is left of one abbey after another. Each has a
 * church, a tower, a cloister and a crypt, but none was built or fell down the same way.
 */
final class Monasteries extends Realm {
    private static final int TILE = 128, GROUND = 34, SKY = 92;
    /** No doorway this close to the middle of an abbey. */
    private static final int ABBEY = 44;

    private enum Kind { ABBEY, STONES, FARM, HAMLET }

    /** What was once built here. The church runs along u, and the cloister lies towards positive v. */
    private record Site(Kind kind, int x, int z, int y, boolean turned, boolean mirrored, int nave, int half, int cloister, int decay, int hash) {}

    Monasteries(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.MONASTERIES, seed, features, placement);
    }

    @Override
    BlockState frame() {
        return state(Blocks.STONE_BRICKS);
    }

    private Site site(int x, int z) {
        int tx = Math.floorDiv(x, TILE), tz = Math.floorDiv(z, TILE), h = of(tx, tz, 440);
        int sx = tx * TILE + 52 + h % 24, sz = tz * TILE + 52 + h / 24 % 24, roll = of(tx, tz, 441) % 100;
        Kind kind = roll < 58 ? Kind.ABBEY : roll < 72 ? Kind.STONES : roll < 86 ? Kind.FARM : Kind.HAMLET;
        int h2 = of(tx, tz, 442);
        return new Site(kind, sx, sz, natural(sx, sz), h2 % 2 == 0, h2 / 2 % 2 == 0, 22 + h2 / 4 % 12, 7 + h2 / 64 % 3, 18 + h2 / 256 % 8, 25 + h2 / 4096 % 50, h2);
    }

    private int natural(int x, int z) {
        return GROUND + (int) Math.round((Noise.smooth(this, x, z, 56, 443) - 0.5) * 14.0 + (Noise.smooth(this, x, z, 17, 444) - 0.5) * 2.4);
    }

    /** Hills, but flat where people have built. */
    private int ground(int x, int z, Site site) {
        double distance = Math.hypot(x - site.x, z - site.z), flat = site.kind == Kind.STONES ? 14.0 : 40.0;
        if (distance >= flat + 14.0) return natural(x, z);
        double t = Math.clamp((distance - flat) / 14.0, 0.0, 1.0);
        return (int) Math.round(Noise.lerp(t, site.y, natural(x, z)));
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        Site site = site(x, z);
        int y = ground(x, z, site);
        column[0] = BEDROCK;
        fill(column, 1, y - 3, state(Blocks.STONE));
        fill(column, y - 3, y, state(Blocks.DIRT));
        column[y] = state(Blocks.GRASS_BLOCK);
        sky(column, x, z);
        switch (site.kind) {
            case ABBEY -> abbey(column, x, z, y, site);
            case STONES -> stones(column, x, z, y, site);
            case FARM -> farm(column, x, z, y, site);
            case HAMLET -> hamlet(column, x, z, y, site);
        }
        if (column[y].is(Blocks.GRASS_BLOCK) && column[y + 1].isAir()) plants(column, x, z, y);
    }

    /** Clouds that never move, and daylight without a sun. */
    private void sky(BlockState[] column, int x, int z) {
        column[column.length - 1] = BEDROCK;
        fill(column, SKY + (int) (Noise.rough(this, x, z, 24, 445) * 2.0), column.length - 1, state(ModBlocks.FOG_BANK));
        if (Math.floorMod(x, 9) == 4 && Math.floorMod(z, 9) == 4) {
            for (int y = GROUND + 8; y < SKY - 2; y += 9) column[y] = state(ModBlocks.GLOW).setValue(GlowBlock.LIGHT, 15);
        }
    }

    private void plants(BlockState[] column, int x, int z, int y) {
        int roll = of(x, z, 446) % 1000;
        double wild = Noise.smooth(this, x, z, 21, 447);
        if (roll < 160 + wild * 240) column[y + 1] = state(Blocks.SHORT_GRASS);
        else if (roll > 985) column[y + 1] = state(roll % 3 == 0 ? Blocks.OXEYE_DAISY : roll % 3 == 1 ? Blocks.CORNFLOWER : Blocks.POPPY);
        else if (wild > 0.72 && roll > 940) column[y + 1] = state(Blocks.FERN);
    }

    // ------------------------------------------------------------------ an abbey

    private Block stone(int x, int y, int z) {
        int roll = of(x, z * 64 + y, 448) % 100;
        return roll < 50 ? Blocks.STONE_BRICKS : roll < 68 ? Blocks.MOSSY_STONE_BRICKS : roll < 84 ? Blocks.CRACKED_STONE_BRICKS : roll < 93 ? Blocks.COBBLESTONE : Blocks.MOSSY_COBBLESTONE;
    }

    /** A wall up to a height, as far as it still stands. */
    private void wall(BlockState[] column, int x, int z, int y, int high, Site site) {
        double left = Math.clamp(1.25 - site.decay / 75.0 + (Noise.rough(this, x, z, 13, 449) - 0.5) * 1.5, 0.08, 1.0);
        int top = Math.max(1, (int) Math.round(high * left));
        for (int h = 1; h <= top; h++) column[y + h] = state(stone(x, y + h, z));
    }

    private void abbey(BlockState[] column, int x, int z, int y, Site site) {
        int a = x - site.x, b = z - site.z, u = site.turned ? b : a, v = site.turned ? a : b;
        if (site.mirrored) v = -v;
        int west = -site.nave, half = site.half, east = 6;
        if (Math.abs(u) > 44 || Math.abs(v) > 44) return;
        boolean inChurch = u >= west && u <= east && Math.abs(v) <= half;
        boolean inTransept = u >= -3 && u <= 6 && Math.abs(v) <= half + 7;
        double apse = Math.hypot(u - east, v);
        boolean inApse = u > east && apse <= half;
        if (u < west && u >= west - 8 && Math.abs(v) <= 4) {
            tower(column, x, z, y, u - (west - 8), v + 4, site);
        } else if (inChurch || inTransept || inApse) {
            church(column, x, z, y, u, v, apse, inChurch, inTransept, inApse, site);
        } else if (v > half && cloister(column, x, z, y, u, v, site)) {
            return;
        } else if (v < -half - 9 && v > -half - 26 && u > west && u < 4) {
            // The graveyard, with its rows as straight as anything here.
            if (Math.floorMod(u, 4) == 1 && Math.floorMod(v, 5) == 2 && percent(x, z, 450, 62)) column[y + 1] = facing(GRAVESTONE, site.turned ? Direction.EAST : Direction.SOUTH);
        } else if (percent(x, z, 451, 3) && Math.hypot(u, v) < 38) {
            column[y + 1] = state(stone(x, y, z));
        }
    }

    private void church(BlockState[] column, int x, int z, int y, int u, int v, double apse, boolean nave, boolean transept, boolean round, Site site) {
        int west = -site.nave, half = site.half, side = Math.abs(v);
        boolean crossing = u >= -3 && u <= 6;
        column[y] = state(percent(x, z, 452, 22) ? Blocks.GRASS_BLOCK : (u + v) % 2 == 0 ? Blocks.POLISHED_ANDESITE : Blocks.STONE_BRICKS);
        boolean edge = round ? apse > half - 1.0 : nave && !crossing ? side == half || u == west : side == half + 7 || (u == -3 || u == 6) && side > half;
        if (edge) {
            boolean door = !round && (u == west && side <= 1 || side == half && v > 0 && (u == west + 4 || u == west + 5) || side == half + 7 && (u == 1 || u == 2));
            wall(column, x, z, y, 15, site);
            int run = round ? Math.floorMod((int) (Math.atan2(v, u - 6) * half), 5) : side == half || side == half + 7 ? Math.floorMod(u, 6) : Math.floorMod(v, 5);
            if (door) {
                fill(column, y + 1, y + 5, AIR);
            } else if (run == 2 || run == 3) {
                // Tall windows. Hardly any have kept their glass.
                for (int h = 4; h <= 10; h++) {
                    if (!column[y + h].isAir()) column[y + h] = percent(x, z * 32 + h, 453, 30) ? glass(u + h, site) : AIR;
                }
            }
            return;
        }
        // Pillars between the nave and its aisles, and the arches they used to carry.
        if (nave && !crossing && side == half - 3) {
            int k = Math.floorMod(u - west, 5);
            if (k == 2) wall(column, x, z, y, 12, site);
            else if (site.decay < 55 && percent(Math.floorDiv(u - west, 5), site.hash + v, 454, 60)) column[y + (k == 1 || k == 3 ? 7 : 8)] = state(stone(x, y, z));
            return;
        }
        if (crossing && nave && u >= 3 && u <= 6 && side <= 1) {
            crypt(column, x, z, y, u, v);
            return;
        }
        if (round && u == 9 && side <= 1) column[y + 1] = state(Blocks.CHISELED_STONE_BRICKS);
        else if (round && u == 9 && side == 2) column[y + 1] = Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, true).setValue(BlockStateProperties.CANDLES, 3);
        else if (nave && !crossing && side >= 1 && side <= half - 4 && Math.floorMod(u, 3) == 0 && percent(x, z, 455, 55)) column[y + 1] = facing(Blocks.SPRUCE_STAIRS, along(site, false));
        else if (percent(x, z, 456, 5)) column[y + 1] = state(percent(x, z, 457, 50) ? stone(x, y, z) : Blocks.MOSS_CARPET);
        // Under everything: the room below the church.
        vault(column, x, z, y, u, v);
    }

    private BlockState glass(int roll, Site site) {
        return state(switch (Math.floorMod(roll + site.hash, 4)) {
            case 0 -> Blocks.STAINED_GLASS.red();
            case 1 -> Blocks.STAINED_GLASS.blue();
            case 2 -> Blocks.STAINED_GLASS.yellow();
            default -> Blocks.STAINED_GLASS.green();
        });
    }

    /** The direction of +u, or the other one. */
    private static Direction along(Site site, boolean forwards) {
        return site.turned ? forwards ? Direction.SOUTH : Direction.NORTH : forwards ? Direction.EAST : Direction.WEST;
    }

    private static final int CRYPT = 8;

    /** Steps down from the crossing, westwards. */
    private void crypt(BlockState[] column, int x, int z, int y, int u, int v) {
        // u = 6 is level with the floor, and each step west is one lower. The rest of the way is inside the vault.
        int down = 6 - u;
        fill(column, y - down + 1, y + 3, AIR);
        column[y - down] = facing(Blocks.STONE_BRICK_STAIRS, along(site(x, z), true));
    }

    private void vault(BlockState[] column, int x, int z, int y, int u, int v) {
        int bottom = y - CRYPT;
        boolean stair = u <= 2 && u >= -2 && Math.abs(v) <= 1;
        boolean room = u >= -18 && u <= -2 && Math.abs(v) <= 5;
        if (!stair && !room) return;
        Site site = site(x, z);
        if (stair && !(u == -2)) {
            int down = 6 - u;
            fill(column, y - down + 1, y - down + 4, AIR);
            column[y - down] = facing(Blocks.STONE_BRICK_STAIRS, along(site, true));
            if (down < 5) fill(column, y - down + 1, y + 1, AIR);
            return;
        }
        boolean wall = Math.abs(v) == 5 || u == -18 || u == -2 && Math.abs(v) > 1;
        fill(column, bottom, bottom + 6, state(stone(x, bottom, z)));
        if (wall) return;
        fill(column, bottom + 1, bottom + 5, AIR);
        if (Math.abs(v) == 2 && Math.floorMod(u, 5) == 0) fill(column, bottom + 1, bottom + 5, state(Blocks.STONE_BRICK_WALL));
        else if (Math.abs(v) >= 3 && Math.floorMod(u, 5) == 2) column[bottom + 1] = state(Math.abs(v) == 4 ? Blocks.CHISELED_STONE_BRICKS : Blocks.SMOOTH_STONE_SLAB);
        else if (Math.abs(v) == 4 && Math.floorMod(u, 5) == 4) column[bottom + 1] = facing(ModBlocks.SUPPLY_CRATE, Direction.NORTH).setValue(SearchableBlock.SEARCHED, percent(x, z, 458, 30));
        else if (v == 0 && u == -17) column[bottom + 1] = Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, true).setValue(BlockStateProperties.CANDLES, 4);
        else if (Math.abs(v) == 4 && Math.floorMod(u, 5) == 0) column[bottom + 3] = state(Blocks.SOUL_LANTERN).setValue(BlockStateProperties.HANGING, false);
    }

    /** Nine by nine, with a ladder inside and landings that have mostly held. */
    private void tower(BlockState[] column, int x, int z, int y, int u, int v, Site site) {
        int edge = Math.min(Math.min(u, 7 - u), Math.min(v, 8 - v)), high = 26 + site.hash / 8192 % 10;
        column[y] = state(Blocks.STONE_BRICKS);
        if (edge == 0) {
            for (int h = 1; h <= high; h++) {
                boolean slit = h % 7 == 4 && (v == 4 || u == 4), crown = h > high - 2 && (u + v) % 2 == 0;
                column[y + h] = slit || crown ? AIR : state(stone(x, y + h, z));
            }
            if (u == 7 && Math.abs(v - 4) <= 1) fill(column, y + 1, y + 4, AIR);
            return;
        }
        boolean shaft = u == 1 && v == 1;
        for (int h = 7; h < high; h += 7) column[y + h] = shaft || percent(x, z * 8 + h, 459, 8) ? AIR : state(Blocks.SPRUCE_PLANKS);
        if (shaft) {
            Direction facing = site.turned ? Direction.SOUTH : Direction.EAST;
            for (int h = 1; h < high - 4; h++) column[y + h] = facing(Blocks.LADDER, facing);
        } else if (u == 5 && v == 6) {
            column[y + 15] = facing(ModBlocks.SUPPLY_CRATE, Direction.NORTH).setValue(SearchableBlock.SEARCHED, false);
        }
    }

    /** A covered walk around a garden, and two storeys of cells behind it. */
    private boolean cloister(BlockState[] column, int x, int z, int y, int u, int v, Site site) {
        int size = site.cloister, u0 = -size + 1 - 5, v0 = site.half + 1;
        int du = u - u0, dv = v - v0;
        if (du >= 0 && du <= size && dv >= 0 && dv <= size) {
            int edge = Math.min(Math.min(du, size - du), Math.min(dv, size - dv));
            if (edge == 0) {
                wall(column, x, z, y, 5, site);
                if (Math.abs(du - size / 2) <= 1 || Math.abs(dv - size / 2) <= 1) fill(column, y + 1, y + 4, AIR);
            } else if (edge <= 3) {
                column[y] = state(stone(x, y, z));
                boolean roof = Noise.smooth(this, x, z, 9, 460) * 100.0 > site.decay;
                int k = du == 3 || du == size - 3 ? dv : du;
                if (edge == 3) {
                    if (k % 3 == 0) fill(column, y + 1, y + (roof ? 5 : 3), state(Blocks.STONE_BRICK_WALL));
                    else if (roof) column[y + 4] = state(Blocks.STONE_BRICKS);
                }
                if (roof) column[y + 5] = state(Blocks.STONE_BRICK_SLAB);
            } else if (du == size / 2 && dv == size / 2) {
                column[y] = state(Blocks.WATER);
            } else if (Math.abs(du - size / 2) <= 1 && Math.abs(dv - size / 2) <= 1) {
                column[y + 1] = state(Blocks.MOSSY_COBBLESTONE_WALL);
            } else if (percent(x, z, 461, 20)) {
                column[y + 1] = state(percent(x, z, 462, 50) ? Blocks.FERN : Blocks.AZALEA);
            }
            return true;
        }
        int w = du - size - 1, depth = 9 + site.hash / 512 % 5;
        if (w < 0 || w > depth || dv < 2 || dv > size + 6) return false;
        // The dormitory. Steps lead up along its far wall.
        int edge = Math.min(Math.min(w, depth - w), Math.min(dv - 2, size + 6 - dv));
        column[y] = state(Blocks.COBBLESTONE);
        if (edge == 0) {
            wall(column, x, z, y, 10, site);
            if (w == 0 && Math.abs(dv - size / 2) <= 1) fill(column, y + 1, y + 4, AIR);
            else if (dv % 4 == 0 || w % 4 == 2) column[y + 7] = AIR;
            return true;
        }
        int step = dv - 4;
        if (w == depth - 1 && step >= 1 && step <= 5) {
            fill(column, y + 1, y + step, state(Blocks.COBBLESTONE));
            column[y + step] = facing(Blocks.COBBLESTONE_STAIRS, side(site));
            return true;
        }
        boolean floor = Noise.smooth(this, x, z, 8, 463) * 100.0 > site.decay - 12.0 || w == depth - 2;
        if (floor && !(w == depth - 1 && step < 5)) column[y + 5] = state(Blocks.SPRUCE_PLANKS);
        if (w % 4 == 1 && dv % 3 == 0) column[y + 1] = facing(ModBlocks.CAMP_COT, Direction.NORTH);
        else if (w == 1 && dv % 7 == 4) column[y + 1] = facing(DUSTY_BOOKCASE, Direction.SOUTH).setValue(SearchableBlock.SEARCHED, percent(x, z, 464, 50));
        return true;
    }

    /** The direction of +v. */
    private static Direction side(Site site) {
        return site.turned ? site.mirrored ? Direction.WEST : Direction.EAST : site.mirrored ? Direction.NORTH : Direction.SOUTH;
    }

    // ------------------------------------------------------------------ and between them

    /** An old yew in a circle of older stones. */
    private void stones(BlockState[] column, int x, int z, int y, Site site) {
        int dx = x - site.x, dz = z - site.z;
        double d = Math.hypot(dx, dz);
        double angle = Math.atan2(dz, dx) / (Math.PI * 2.0) * 11.0;
        if (d > 9.0 && d < 11.2 && Math.abs(angle - Math.round(angle)) < 0.16) {
            int high = 3 + of((int) Math.round(angle), site.hash, 465) % 4;
            fill(column, y + 1, y + 1 + high, state(percent(x, z, 466, 40) ? Blocks.MOSSY_COBBLESTONE : Blocks.ANDESITE));
            return;
        }
        int trunk = 7 + site.hash % 4;
        if (d < 2.3) {
            fill(column, y + 1, y + 1 + trunk - (int) d, state(Blocks.SPRUCE_LOG));
        }
        double crown = 6.5 + Noise.smooth(this, x, z, 4, 467) * 3.0;
        if (d < crown) {
            int thick = (int) Math.round((crown - d) * 0.8) + 1;
            for (int h = trunk - thick / 2; h <= trunk + thick; h++) {
                if (column[y + h].isAir()) column[y + h] = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
            }
        }
    }

    private void farm(BlockState[] column, int x, int z, int y, Site site) {
        int dx = x - site.x, dz = z - site.z;
        if (Math.abs(dx) > 30 || Math.abs(dz) > 24) return;
        // Strips of land, each left at another time.
        int field = Math.floorDiv(dx + 30, 12), across = Math.floorMod(dx + 30, 12);
        int kind = of(field, site.hash, 468) % 4;
        if (across == 0 || Math.abs(dz) == 24) {
            if (Math.abs(dz) % 9 != 4) column[y + 1] = state(Blocks.MOSSY_COBBLESTONE_WALL);
            return;
        }
        if (kind == 3 && dz > -8 && dz < 6) {
            barn(column, x, z, y, across, dz + 8, site);
            return;
        }
        if (kind == 3 || Math.abs(dz) > 21) return;
        if (across == 6) {
            column[y] = state(Blocks.WATER);
            return;
        }
        if (percent(x, z, 469, 12)) return;
        column[y] = Blocks.FARMLAND.defaultBlockState().setValue(BlockStateProperties.MOISTURE, 7);
        if (percent(x, z, 470, 66)) column[y + 1] = (kind == 0 ? Blocks.WHEAT : kind == 1 ? Blocks.POTATOES : Blocks.CARROTS).defaultBlockState().setValue(BlockStateProperties.AGE_7, 3 + of(x, z, 471) % 5);
    }

    private void barn(BlockState[] column, int x, int z, int y, int a, int b, Site site) {
        int edge = Math.min(Math.min(a - 1, 11 - a), Math.min(b - 1, 13 - b));
        if (edge < 0) return;
        column[y] = state(Blocks.COARSE_DIRT);
        int roof = 5 + Math.min(a - 1, 11 - a) / 2;
        boolean holds = Noise.smooth(this, x, z, 6, 472) * 100.0 > site.decay - 15.0;
        if (holds) column[y + roof] = state(Blocks.SPRUCE_PLANKS);
        if (edge == 0) {
            boolean post = a % 4 == 1 || b % 4 == 1;
            for (int h = 1; h < (holds ? roof : 3); h++) column[y + h] = state(post ? Blocks.STRIPPED_SPRUCE_LOG : FACADE_PLASTER);
            if (b == 13 && Math.abs(a - 6) <= 1 || b == 1 && a == 6) fill(column, y + 1, y + 4, AIR);
        } else if (a == 2 && b % 3 == 0) {
            column[y + 1] = state(Blocks.HAY_BLOCK);
        } else if (a == 10 && b == 4) {
            column[y + 1] = facing(ModBlocks.SUPPLY_CRATE, Direction.WEST).setValue(SearchableBlock.SEARCHED, false);
        }
    }

    /** Houses from five centuries, pushed together until nothing fits between them. People could live here. */
    private void hamlet(BlockState[] column, int x, int z, int y, Site site) {
        int dx = x - site.x + 33, dz = z - site.z;
        if (dx < 0 || dx > 66 || Math.abs(dz) > 20) return;
        // One crooked street with a row of houses on either side.
        int bend = (int) Math.round(Math.sin(dx / 11.0 + site.hash) * 3.0), street = dz - bend;
        if (Math.abs(street) <= 2) {
            column[y] = state(percent(x, z, 473, 70) ? Blocks.COBBLESTONE : Blocks.GRAVEL);
            if (street == 2 && dx % 13 == 5) fill(column, y + 1, y + 4, state(Blocks.SPRUCE_FENCE));
            if (street == 2 && dx % 13 == 5) column[y + 4] = state(Blocks.LANTERN);
            return;
        }
        boolean south = street > 0;
        int house = -1, from = 0;
        while (from <= dx) {
            house++;
            int width = 6 + of(house, site.hash + (south ? 1 : 0), 474) % 5;
            if (from + width > dx) break;
            from += width;
        }
        int width = 6 + of(house, site.hash + (south ? 1 : 0), 474) % 5, look = of(house, site.hash + (south ? 1 : 0), 475);
        int a = dx - from, depth = 10 + look % 5, b = (south ? dz : -dz) - (south ? 1 : -1) * (int) Math.round(Math.sin((from + 1) / 11.0 + site.hash) * 3.0) - 3;
        // The fronts follow the street in steps, so a house can begin behind the kerb.
        if (b < 0 || b > depth || from + width > 66) return;
        int floors = 2 + look / 8 % 2, high = floors * 4;
        Block wall = switch (look / 32 % 4) {
            case 0 -> FACADE_PLASTER;
            case 1 -> ModBlocks.STATION_BRICKS;
            case 2 -> Blocks.SPRUCE_PLANKS;
            default -> ModBlocks.WHITE_BRICK;
        };
        int edge = Math.min(Math.min(a, width - 1 - a), Math.min(b, depth - b));
        int roof = high + 1 + Math.min(a, width - 1 - a);
        column[y] = state(Blocks.SPRUCE_PLANKS);
        for (int h = high + 1; h < roof; h++) column[y + h] = state(a == 0 || a == width - 1 || b == 0 || b == depth ? wall : Blocks.AIR);
        column[y + roof] = state(Blocks.DARK_OAK_PLANKS);
        if (edge == 0) {
            boolean beam = a == 0 || a == width - 1 || b % 4 == 0;
            for (int h = 1; h <= high; h++) column[y + h] = state(beam && look / 32 % 4 == 0 || h % 4 == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : wall);
            if (b == 0 && a == width / 2) fill(column, y + 1, y + 3, AIR);
            else if (b == 0 && a % 2 == 1 || b == depth && a == width / 2) {
                for (int h = 2; h < high; h += 4) column[y + h] = state(Blocks.GLASS);
            }
            return;
        }
        // A ladder in the corner, and something to sleep on upstairs.
        for (int h = 4; h <= high; h += 4) column[y + h] = state(Blocks.SPRUCE_PLANKS);
        Direction into = south ? Direction.NORTH : Direction.SOUTH;
        if (a == 1 && b == depth - 1) {
            for (int h = 1; h < high; h++) column[y + h] = facing(Blocks.LADDER, into);
        } else if (a == width - 2 && b == depth - 1) {
            column[y + 1] = facing(ModBlocks.SUPPLY_CRATE, into).setValue(SearchableBlock.SEARCHED, look % 3 == 0);
            column[y + 5] = facing(HOTEL_BED, into);
        } else if (a == width - 2 && b == 2) {
            column[y + 1] = state(Blocks.CRAFTING_TABLE);
            column[y + 5] = facing(WARDROBE, Direction.WEST).setValue(SearchableBlock.SEARCHED, look % 5 < 2);
        } else if (a == width / 2 && b == depth / 2) {
            column[y + 3] = state(Blocks.LANTERN).setValue(BlockStateProperties.HANGING, true);
        }
    }

    // ------------------------------------------------------------------ doorways and people

    @Override
    boolean isSite(int cx, int cz) {
        int x = cx * SITE + SITE / 2, z = cz * SITE + SITE / 2;
        Site site = site(x, z);
        return Math.hypot(x - site.x, z - site.z) > (site.kind == Kind.STONES ? 20 : ABBEY);
    }

    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        int x = cx * SITE + SITE / 2, z = cz * SITE + SITE / 2;
        Direction side = SIDES[of(cx, cz, 476) % 4];
        int fx = x + side.getStepX() * 3, fz = z + side.getStepZ() * 3;
        return new Door(x, ground(fx, fz, site(fx, fz)) + 1, z, side, exit);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        if (!isSite(cx, cz)) return null;
        int x = cx * SITE + 3, z = cz * SITE + 3;
        return new Spot(x, ground(x, z, site(x, z)) + 1, z);
    }

    /** The Eyes of Argos keep watch over every church that still has an altar. */
    @Override
    List<Resident> residents(int chunkX, int chunkZ) {
        List<Resident> found = new ArrayList<>();
        Site site = site((chunkX << 4) + 8, (chunkZ << 4) + 8);
        if (site.kind != Kind.ABBEY) return found;
        for (int i = 0; i < 3; i++) {
            int u = new int[] {-site.nave + 3, 3, -8}[i], v = new int[] {0, site.half + 3, site.half + 12}[i];
            if (site.mirrored) v = -v;
            int x = site.x + (site.turned ? v : u), z = site.z + (site.turned ? u : v);
            if (x >> 4 == chunkX && z >> 4 == chunkZ) found.add(new Resident(ModEntities.ARGOS_SENTINEL, x, site.y + 1, z, 0.0F));
        }
        return found;
    }
}
