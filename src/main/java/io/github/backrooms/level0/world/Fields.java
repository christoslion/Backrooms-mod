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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/**
 * Level 10, and Level 10.2 with its hay bales: farmland without a farmer. Plots of any shape with hedges between them,
 * tracks, lakes that all lie at the same height, and now and then an empty barn. The ground is not to be dug up.
 */
final class Fields extends Realm {
    /** The radius of Level 10.2 in Level 10. */
    static final int HEAVEN = 220;
    /** Blocks in which the land rises to the city, and to meet Level 10.2. */
    private static final int CITY_LIMITS = 150, MEET = 50;
    /** Blocks from the city at which the road turns from one thing into the next. */
    private static final int SKYLINE = 120, ASPHALT = 260, CRACKS = 430, GRAVEL = 620;
    private static final int PLOT = 62, FARM = 176, LAKE = 26, GROUND = 30, TRACK = 150;

    enum Crop { WHEAT, BARLEY, MEADOW, FALLOW, CANOLA }

    enum Farm { BARN, HOMESTEAD, MILL, STABLE, NONE }

    private record Yard(Farm farm, int x, int z, int y, boolean turned, int hash) {}

    private final boolean heaven;

    Fields(Sublevel sublevel, long seed, Set<Feature> features, Placement placement) {
        super(sublevel, seed, features, placement);
        heaven = sublevel == Sublevel.HAY_BALE_HEAVEN;
    }

    @Override
    BlockState frame() {
        return state(BARN_PLANKS);
    }

    private double wild(int x, int z) {
        return GROUND + (Noise.smooth(this, x, z, 96, 760) - 0.42) * 19.0 + (Noise.smooth(this, x, z, 29, 761) - 0.5) * 3.0;
    }

    private int natural(int x, int z) {
        double y = wild(x, z);
        for (Zone zone : zones()) {
            int away = -zone.depth(x, z);
            if (zone.realm instanceof City city && away < CITY_LIMITS) {
                double t = Math.clamp(away / (double) CITY_LIMITS, 0.0, 1.0);
                y = Noise.lerp(t * t * (3.0 - 2.0 * t), city.groundY(), y);
            } else if (zone.realm instanceof Fields other && away < MEET) {
                y = Noise.lerp(Math.clamp(away / (double) MEET, 0.0, 1.0), other.wild(x, z), y);
            }
        }
        return (int) Math.round(y);
    }

    // ------------------------------------------------------------------ the road to the city

    private @Nullable Zone city() {
        for (Zone zone : zones()) if (zone.realm instanceof City) return zone;
        return null;
    }

    /** Blocks from here to the gate of the city, along the road. Negative on the other side of it. */
    private static int toGate(Zone city, int x) {
        return city.gateX < city.x ? city.gateX - x : x - city.gateX;
    }

    /** The middle of the road. Straight where it is a street, and less and less so after that. */
    private double roadZ(Zone city, int x) {
        double wild = Math.clamp((toGate(city, x) - 150) / 500.0, 0.0, 1.0);
        return city.gateZ + (Noise.smooth(this, x, 0, 170, 784) - 0.5) * 170.0 * wild;
    }

    /** Blocks to the middle of the road, or a large number where there is none. */
    private double road(@Nullable Zone city, int x, int z) {
        if (city == null) return 999.0;
        int s = toGate(city, x);
        return s < 0 || s > Math.abs(city.gateX - city.x) + 3400 || Math.abs(z - city.gateZ) > 130 ? 999.0 : Math.abs(z - roadZ(city, x));
    }

    private void road(BlockState[] column, int x, int z, int y, double d, Zone city) {
        // Nothing changes along a line.
        int exact = toGate(city, x), s = Math.max(0, exact + of(x, z, 785) % 70 - 35), roll = of(x, z, 786) % 100;
        double wide = s > GRAVEL ? 2.4 : s > CRACKS ? 3.2 : 4.6;
        if (exact < 340 && exact > 3 && d >= 5.0 && d < 6.0 && Math.floorMod(x, 24) == 7) {
            // None of them works.
            if (z > roadZ(city, x) == (Math.floorMod(Math.floorDiv(x, 24), 2) == 0) || exact < SKYLINE) {
                fill(column, y + 1, y + 5, state(Blocks.ANDESITE_WALL));
                column[y + 5] = state(DEAD_STREET_LAMP);
            }
            return;
        }
        if (d > wide) {
            if (s < SKYLINE && d < 6.5) column[y] = state(SIDEWALK);
            else if (d < wide + 1.2 && roll < 45) column[y] = state(s > ASPHALT ? Blocks.COARSE_DIRT : Blocks.GRAVEL);
            return;
        }
        boolean line = d < 0.6;
        // It never changes from one step to the next: every stretch already holds some of the one that follows. Edges go first.
        int fringe = d > wide - 1.1 ? 22 : 0, patch = of(x >> 1, z >> 1, 787) % 100;
        int dice = (roll + patch) / 2 - fringe;
        if (s > GRAVEL) {
            int stones = share(s, GRAVEL + 260, GRAVEL);
            column[y] = state(d < 0.7 && dice > stones / 2 ? Blocks.GRASS_BLOCK : dice < stones * 2 / 3 ? Blocks.GRAVEL : roll < 80 ? Blocks.DIRT_PATH : Blocks.COARSE_DIRT);
        } else if (s > CRACKS) {
            int tar = share(s, CRACKS + 130, CRACKS);
            column[y] = state(dice + fringe * 2 < tar * 2 / 3 ? ModBlocks.CRACKED_ASPHALT : roll < 76 ? Blocks.GRAVEL : roll < 92 ? Blocks.COARSE_DIRT : Blocks.DIRT_PATH);
        } else if (s > ASPHALT) {
            int whole = share(s, CRACKS, ASPHALT);
            column[y] = state(dice < 8 - whole / 14 ? Blocks.GRAVEL : dice < 14 - whole / 10 ? Blocks.COARSE_DIRT : patch < whole * 3 / 4 ? ModBlocks.ASPHALT : ModBlocks.CRACKED_ASPHALT);
        } else if (s > SKYLINE) {
            column[y] = state(line && roll < 30 + share(s, ASPHALT, SKYLINE) / 2 ? ModBlocks.MARKED_ASPHALT : patch < 24 - share(s, ASPHALT, SKYLINE) / 5 ? ModBlocks.CRACKED_ASPHALT : ModBlocks.ASPHALT);
        } else {
            column[y] = state(line && Math.floorMod(x, 6) < 4 ? ModBlocks.MARKED_ASPHALT : ModBlocks.ASPHALT);
        }
    }

    /** How far along the way from one place to another, from 0 to 100. */
    private static int share(int s, int from, int to) {
        return Math.clamp((from - s) * 100L / (from - to), 0, 100);
    }

    @Override
    public @Nullable BlockPos nextExit(int x, int z) {
        Zone city = city();
        return city == null ? null : new BlockPos(city.gateX, ((City) city.realm).groundY() + 1, city.gateZ);
    }

    /** The road, for everybody who is not on it yet. And from there it is obvious. */
    @Override
    int @Nullable [] goal(int cx, int cz) {
        Zone city = city();
        int x = cx * SITE + 8, z = cz * SITE + 8;
        double d = road(city, x, z);
        return d < 7.0 || d > 130.0 ? null : new int[] {x, (int) roadZ(city, x)};
    }

    @Override
    int clearance() {
        return 60;
    }

    private Yard yard(int x, int z) {
        int tx = Math.floorDiv(x, FARM), tz = Math.floorDiv(z, FARM), h = of(tx, tz, 762);
        int yx = tx * FARM + 60 + h % 56, yz = tz * FARM + 60 + h / 56 % 56, y = natural(yx, yz), roll = h / 3136 % 100;
        Zone city = city();
        boolean taken = road(city, yx, yz) < 40.0 || zoneNear(yx, yz, 40) != null || isAtEdge(yx, yz);
        Farm farm = y <= LAKE + 1 || taken ? Farm.NONE : roll < 36 ? Farm.BARN : roll < 58 ? Farm.HOMESTEAD : roll < 74 ? Farm.MILL : roll < 92 ? Farm.STABLE : Farm.NONE;
        return new Yard(farm, yx, yz, y, h % 2 == 0, h / 7);
    }

    /** A farm that would be cut in half by the edge of Level 10.2. */
    private boolean isAtEdge(int x, int z) {
        return enclosed && depthInside(x, z) < 34;
    }

    private int ground(int x, int z) {
        Zone city = city();
        double road = road(city, x, z);
        if (road < 14.0) {
            // Across lakes on a dam.
            int level = Math.max(LAKE + 2, natural(x, (int) roadZ(city, x)));
            return (int) Math.round(Noise.lerp(Math.clamp((road - 6.0) / 8.0, 0.0, 1.0), level, natural(x, z)));
        }
        Yard yard = yard(x, z);
        int y = natural(x, z);
        if (yard.farm == Farm.NONE) return y;
        double t = Math.clamp((Math.hypot(x - yard.x, z - yard.z) - 20.0) / 12.0, 0.0, 1.0);
        return (int) Math.round(Noise.lerp(t, yard.y, y));
    }

    /** The plot somebody is in, and how far it is to its edge: {x, z, distance * 16}. */
    private int[] plot(int x, int z) {
        int px = Math.floorDiv(x, PLOT), pz = Math.floorDiv(z, PLOT), bx = 0, bz = 0;
        double first = Double.MAX_VALUE, second = Double.MAX_VALUE;
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                int h = of(px + a, pz + b, 763);
                double d = Math.hypot(x - (px + a) * PLOT - h % PLOT, z - (pz + b) * PLOT - h / PLOT % PLOT);
                if (d < first) {
                    second = first;
                    first = d;
                    bx = px + a;
                    bz = pz + b;
                } else if (d < second) {
                    second = d;
                }
            }
        }
        return new int[] {bx, bz, (int) ((second - first) * 8.0)};
    }

    /** Blocks to the middle of the closest track. */
    private double track(int x, int z) {
        if (zoneNear(x, z, 6) != null) return 99.0;
        double u = x + (Noise.smooth(this, x, z, 120, 764) - 0.5) * 90.0, v = z + (Noise.smooth(this, x, z, 120, 765) - 0.5) * 90.0;
        return Math.min(Math.abs(u - Math.rint(u / TRACK) * TRACK), Math.abs(v - Math.rint(v / TRACK) * TRACK));
    }

    private static Crop crop(int roll) {
        return roll < 36 ? Crop.WHEAT : roll < 62 ? Crop.BARLEY : roll < 82 ? Crop.MEADOW : roll < 94 ? Crop.FALLOW : Crop.CANOLA;
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        int y = ground(x, z);
        column[0] = BEDROCK;
        fill(column, 1, 6, state(Blocks.STONE));
        fill(column, 6, Math.max(6, y - 1), state(WORM_SOIL));
        fill(column, Math.max(6, y - 1), y, state(Blocks.DIRT));
        column[y] = state(Blocks.GRASS_BLOCK);
        sky(column, x, z);
        Zone city = city();
        double road = road(city, x, z);
        if (road < 6.5) {
            road(column, x, z, y, road, city);
            return;
        }
        if (y < LAKE) {
            fill(column, y + 1, LAKE + 1, state(Blocks.WATER));
            column[y] = state(of(x, z, 766) % 5 == 0 ? Blocks.CLAY : Blocks.DIRT);
            return;
        }
        Yard yard = yard(x, z);
        if (yard.farm != Farm.NONE && Math.hypot(x - yard.x, z - yard.z) < 21.0) {
            int a = yard.turned ? z - yard.z : x - yard.x, b = yard.turned ? x - yard.x : z - yard.z;
            yard(column, x, z, a, b, yard.y, yard);
            return;
        }
        double track = track(x, z);
        if (track < 2.6) {
            // Two strips of bare earth. Nothing has driven here for as long as anybody can tell.
            column[y] = state(track > 0.8 ? Blocks.DIRT_PATH : Blocks.GRASS_BLOCK);
            return;
        }
        trees(column, x, z);
        boolean free = isFree(x, z, y, track);
        int[] plot = plot(x, z);
        int edge = plot[2], roll = of(x, z, 767) % 1000, h = of(plot[0], plot[1], 768);
        if (edge < 14) {
            if (!free) border(column, x, z, y, edge, roll);
            return;
        }
        if (heaven) heaven(column, x, z, y, edge, roll, free, h);
        else field(column, x, z, y, roll, free, crop(h % 100));
    }

    private void sky(BlockState[] column, int x, int z) {
        column[column.length - 1] = BEDROCK;
        int clouds = column.length - 10;
        if (!heaven || Noise.rough(this, x, z, 38, 769) > 0.6) fill(column, clouds + (int) (Noise.rough(this, x, z, 24, 770) * 3.0), column.length - 1, state(heaven ? Blocks.WOOL.white() : ModBlocks.FOG_BANK));
        if (Math.floorMod(x, 9) == 4 && Math.floorMod(z, 9) == 4) {
            for (int h = GROUND + 9; h < Math.min(clouds - 2, 92); h += 9) column[h] = state(ModBlocks.GLOW).setValue(GlowBlock.LIGHT, 15);
        }
    }

    /** Shrubs and trees between two plots, with a way through every now and then. In Level 10.2 it is a fence. */
    private void border(BlockState[] column, int x, int z, int y, int edge, int roll) {
        if (Noise.smooth(this, x, z, 15, 771) > 0.66) return;
        if (heaven) {
            if (edge < 7) column[y + 1] = state(Blocks.IRON_BARS);
            return;
        }
        if (edge < 10 && column[y + 1].isAir()) fill(column, y + 1, y + 3, state(HEDGE));
    }

    /** Where nothing may stand in the way. */
    private boolean isFree(int x, int z, int y, double track) {
        return isDoorstep(x, z, y + 1, 4) || track < 4.0 || road(city(), x, z) < 9.0 || y <= LAKE + 1;
    }

    /** In the hedges of Level 10, and all over the meadows of 10.2. Decided where the trunk is, so that none is cut in half. */
    private void trees(BlockState[] column, int x, int z) {
        int tile = heaven ? 23 : 7, tx = Math.floorDiv(x, tile), tz = Math.floorDiv(z, tile), h = of(tx, tz, 772), dx = Math.floorMod(x, tile) - tile / 2, dz = Math.floorMod(z, tile) - tile / 2;
        if (zoneNear(x, z, 4) != null || h % 10 >= (heaven ? 2 : 3) || Math.abs(dx) > 2 || Math.abs(dz) > 2) return;
        int ax = x - dx, az = z - dz, ground = ground(ax, az), edge = plot(ax, az)[2];
        if (isFree(ax, az, ground, track(ax, az)) || (heaven ? edge < 24 || isOnBale(ax, az) : edge >= 10 || Noise.smooth(this, ax, az, 15, 771) > 0.66)) return;
        City.tree(column, dx, dz, ground, h);
    }

    private void field(BlockState[] column, int x, int z, int y, int roll, boolean free, Crop crop) {
        if (!column[y + 1].isAir()) return;
        switch (crop) {
            case WHEAT, BARLEY, CANOLA -> {
                column[y] = state(Blocks.COARSE_DIRT);
                // Trampled in places. By what is a good question.
                if (!free && roll < 940 && Noise.smooth(this, x, z, 12, 773) < 0.86) column[y + 1] = state(crop == Crop.WHEAT ? GOLDEN_WHEAT : crop == Crop.BARLEY ? BARLEY : CANOLA);
            }
            case MEADOW -> {
                if (roll < 420) column[y + 1] = state(Blocks.SHORT_GRASS);
                else if (roll < 440) column[y + 1] = state(roll % 2 == 0 ? Blocks.OXEYE_DAISY : Blocks.CORNFLOWER);
            }
            default -> {
                column[y] = state(roll < 700 ? Blocks.COARSE_DIRT : Blocks.DIRT);
                if (!free && roll < 30) column[y + 1] = state(Blocks.DEAD_BUSH);
            }
        }
    }

    /** Level 10.2. Everything is in its place, and the bales most of all. */
    private void heaven(BlockState[] column, int x, int z, int y, int edge, int roll, boolean free, int h) {
        if (!column[y + 1].isAir()) return;
        int kind = h % 4, a = Math.floorMod(x + h % 7, 11), b = Math.floorMod(z + h / 7 % 7, 13), bale = of(Math.floorDiv(x + h % 7, 11), Math.floorDiv(z + h / 7 % 7, 13), 774);
        if (!free && edge > 40 && kind < 3 && a < 2 && b < 2 && bale % 10 < 7) {
            fill(column, y + 1, y + 3, state(Blocks.HAY_BLOCK));
            if (bale % 50 == 3) fill(column, y + 3, y + 7, state(a == b ? Blocks.HAY_BLOCK : Blocks.AIR));
            return;
        }
        if (kind == 3 && !free) {
            if (roll < 900) column[y + 1] = state(GOLDEN_WHEAT);
            return;
        }
        if (roll < 190) column[y + 1] = state(Blocks.SHORT_GRASS);
        else if (!free && Noise.smooth(this, x, z, 19, 775) > 0.66 && roll < 420) column[y + 1] = state(roll % 4 == 0 ? Blocks.ALLIUM : roll % 4 == 1 ? Blocks.OXEYE_DAISY : roll % 4 == 2 ? Blocks.DANDELION : Blocks.AZURE_BLUET);
    }

    // ------------------------------------------------------------------ farms

    private void yard(BlockState[] column, int x, int z, int a, int b, int y, Yard yard) {
        column[y] = state(of(x, z, 777) % 3 == 0 ? Blocks.COARSE_DIRT : Blocks.GRASS_BLOCK);
        Direction right = yard.turned ? Direction.SOUTH : Direction.EAST, down = yard.turned ? Direction.EAST : Direction.SOUTH;
        switch (yard.farm) {
            case BARN -> barn(column, x, z, a, b, y, yard, right, down);
            case HOMESTEAD -> homestead(column, a, b, y, yard, right, down);
            case MILL -> mill(column, a, b, y, yard, down);
            case STABLE -> stable(column, x, z, a, b, y, yard, right);
            default -> {}
        }
    }

    /** Red, high, empty. There is a loft with a ladder, and hay that is still dry. */
    private void barn(BlockState[] column, int x, int z, int a, int b, int y, Yard yard, Direction right, Direction down) {
        int w = 7, d = 12, side = Math.abs(a), end = Math.abs(b);
        if (side > w || end > d) return;
        int roof = y + 7 + (w - side) * 2 / 3 + (side < 5 ? 1 : 0);
        column[y] = state(Blocks.COARSE_DIRT);
        fill(column, y + 1, roof, AIR);
        column[roof] = state(GREY_SHINGLES);
        if (side == w || end == d) {
            for (int h = y + 1; h < roof; h++) column[h] = state(side == w && end % 6 == 0 || side == w && end == d ? Blocks.STRIPPED_BIRCH_LOG : BARN_PLANKS);
            if (end == d && side <= 2) fill(column, y + 1, y + 6, AIR);
            else if (side == w && end % 6 == 3) column[y + 4] = state(Blocks.GLASS);
            return;
        }
        boolean loft = b < -3;
        if (loft && !(a == 6 && b == -4)) column[y + 5] = state(Blocks.OAK_PLANKS);
        if (a == 6 && b == -4) {
            for (int h = y + 1; h <= y + 5; h++) column[h] = facing(Blocks.LADDER, right.getOpposite());
        } else if (loft && b < -7 && of(x, z, 778) % 3 > 0) {
            fill(column, y + 6, y + 7 + of(x, z, 779) % 2, state(Blocks.HAY_BLOCK));
        } else if (side == 6 && end % 4 == 2) {
            column[y + 1] = facing(b > 0 ? ModBlocks.SUPPLY_CRATE : ModBlocks.OIL_DRUM, a > 0 ? right.getOpposite() : right);
            if (b > 0) column[y + 1] = column[y + 1].setValue(SearchableBlock.SEARCHED, of(x, z, 780) % 3 == 0);
        } else if (a == 0 && b % 8 == 0) {
            column[roof - 1] = state(Blocks.LANTERN).setValue(BlockStateProperties.HANGING, true);
        }
    }

    private void homestead(BlockState[] column, int a, int b, int y, Yard yard, Direction right, Direction down) {
        if (Math.abs(a) > 8 || Math.abs(b) > 6) {
            // A kitchen garden, still tended by nobody.
            if (a > 10 && a < 17 && Math.abs(b) < 6) {
                column[y] = state(a == 13 ? Blocks.WATER : Blocks.COARSE_DIRT);
                if (a != 13) column[y + 1] = state(b % 2 == 0 ? Blocks.SWEET_BERRY_BUSH : BARLEY);
            } else if ((Math.abs(a) == 18 || Math.abs(b) == 9) && Math.abs(a) <= 18 && Math.abs(b) <= 9 && Math.abs(a) > 2) {
                column[y + 1] = axis(PICKET_FENCE, (Math.abs(b) == 9) != yard.turned);
            }
            return;
        }
        int u = a + 8, v = b + 6, edge = Math.min(Math.min(u, 16 - u), Math.min(v, 12 - v)), roof = y + 5 + Math.min(v, 12 - v);
        column[y] = state(Blocks.OAK_PLANKS);
        fill(column, y + 1, roof, AIR);
        column[roof] = state(GREY_SHINGLES);
        if (edge == 0) {
            for (int h = y + 1; h < roof; h++) column[h] = state(WHITE_SIDING);
            if (v == 12 && u == 8 || v == 0 && u == 4) fill(column, y + 1, y + 3, AIR);
            else if (u % 4 == 2 || v == 6) column[y + 2] = column[y + 3] = state(Blocks.GLASS);
            return;
        }
        column[y + 5] = state(Blocks.OAK_PLANKS);
        if (u == 10 && v != 6 || v == 5 && u < 10 && u != 3) {
            fill(column, y + 1, y + 5, state(ModBlocks.PALE_WALL));
            return;
        }
        Direction up = down.getOpposite();
        if (v == 1 && u > 11) column[y + 1] = facing(KITCHEN_COUNTER, down).setValue(SearchableBlock.SEARCHED, yard.hash % 2 == 0);
        else if (v == 1 && u == 11) column[y + 1] = facing(FRIDGE, down).setValue(SearchableBlock.SEARCHED, false);
        else if (v == 9 && u == 13) column[y + 1] = state(CAFETERIA_TABLE);
        else if (v == 9 && (u == 12 || u == 14)) column[y + 1] = facing(DINER_SEAT, u == 12 ? right : right.getOpposite());
        else if (v == 1 && (u == 7 || u == 8)) column[y + 1] = facing(HOTEL_BED, down);
        else if (v == 1 && u == 1) column[y + 1] = facing(WARDROBE, down).setValue(SearchableBlock.SEARCHED, false);
        else if (v == 6 && u > 4 && u < 8) column[y + 1] = facing(SOFA, down);
        else if (u == 1 && v == 9) column[y + 1] = facing(DUSTY_BOOKCASE, right).setValue(SearchableBlock.SEARCHED, yard.hash % 3 == 0);
        else if (u == 5 && v == 9 || u == 13 && v == 5) column[y + 4] = state(Blocks.LANTERN).setValue(BlockStateProperties.HANGING, true);
    }

    /** A windmill. The sails have not moved since somebody first saw them. */
    private void mill(BlockState[] column, int a, int b, int y, Yard yard, Direction down) {
        double d = Math.hypot(a, b);
        int high = 19;
        if (b == 7 && Math.abs(a) <= 11) {
            // Four sails in front of it.
            for (int h = -11; h <= 11; h++) {
                boolean spar = Math.abs(Math.abs(a) - Math.abs(h)) == 0, cloth = Math.abs(a) - Math.abs(h) == 1 && a * h > 0 || Math.abs(h) - Math.abs(a) == 1 && a * h < 0;
                if (y + high - 4 + h > y + 3 && (spar || cloth)) column[y + high - 4 + h] = state(spar ? Blocks.STRIPPED_OAK_LOG : Blocks.WOOL.white());
            }
        }
        if (d > 6.4) return;
        column[y] = state(Blocks.COBBLESTONE);
        for (int h = 1; h <= high; h++) {
            double wide = 6.2 - h * 0.13;
            if (d > wide + 0.4) break;
            boolean wall = d > wide - 1.0;
            column[y + h] = wall ? state(h < 5 ? Blocks.COBBLESTONE : WHITE_SIDING) : h % 6 == 0 && h < high ? state(Blocks.OAK_PLANKS) : AIR;
            if (h == high) column[y + h] = state(RED_SHINGLES);
            if (wall && b > 0 && a == 0 && h < 4) column[y + h] = AIR;
            if (wall && h % 6 == 3 && h > 5 && (a == 0 || b == 0)) column[y + h] = state(Blocks.GLASS);
        }
        if (a == 0 && b == -3) for (int h = 1; h < high - 1; h++) column[y + h] = facing(Blocks.LADDER, down);
        if (a == 0 && b == -4) fill(column, y + 1, y + high - 1, state(Blocks.OAK_PLANKS));
        if (a == 2 && b == -1) column[y + 13] = facing(ModBlocks.SUPPLY_CRATE, down).setValue(SearchableBlock.SEARCHED, false);
        if (d < 1.0) column[y + 1] = state(Blocks.GRINDSTONE);
    }

    private void stable(BlockState[] column, int x, int z, int a, int b, int y, Yard yard, Direction right) {
        if (Math.abs(a) > 11 || Math.abs(b) > 5) return;
        int roof = y + 5 + (5 - Math.abs(b)) / 2, stall = Math.floorMod(a + 11, 5);
        column[y] = state(b > 1 ? Blocks.DIRT_PATH : Blocks.COARSE_DIRT);
        fill(column, y + 1, roof, AIR);
        column[roof] = state(GREY_SHINGLES);
        boolean wall = Math.abs(a) == 11 || b == -5;
        if (wall) for (int h = y + 1; h < roof; h++) column[h] = state(BARN_PLANKS);
        else if (b == 5) {
            if (stall == 0) fill(column, y + 1, roof, state(Blocks.STRIPPED_BIRCH_LOG));
        } else if (b < 1 && stall == 0) fill(column, y + 1, y + 3, state(BARN_PLANKS));
        else if (b == 1 && stall != 2) column[y + 1] = axis(PICKET_FENCE, !yard.turned);
        else if (b == -4 && stall == 2) column[y + 1] = of(x, z, 781) % 2 == 0 ? state(Blocks.HAY_BLOCK) : facing(ModBlocks.SUPPLY_CRATE, right).setValue(SearchableBlock.SEARCHED, false);
    }

    // ------------------------------------------------------------------ doorways and whoever lives here

    @Override
    boolean isSite(int cx, int cz) {
        int x = cx * SITE + 8, z = cz * SITE + 8;
        Yard yard = yard(x, z);
        return road(city(), x, z) > 20.0 && ground(x, z) > LAKE + 1 && (yard.farm == Farm.NONE || Math.hypot(x - yard.x, z - yard.z) > 28);
    }

    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        int x = cx * SITE + 8, z = cz * SITE + 8;
        Direction side = SIDES[of(cx, cz, 782) % 4];
        return new Door(x, ground(x + side.getStepX() * 2, z + side.getStepZ() * 2) + 1, z, side, exit);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        int x = cx * SITE + 2, z = cz * SITE + 2;
        return isSite(cx, cz) && ground(x, z) > LAKE && track(x, z) < 30.0 && plot(x, z)[2] > 16 && !isOnBale(x, z) ? new Spot(x, ground(x, z) + 1, z) : null;
    }

    private boolean isOnBale(int x, int z) {
        int[] plot = plot(x, z);
        int h = of(plot[0], plot[1], 768);
        return heaven && Math.floorMod(x + h % 7, 11) < 2 && Math.floorMod(z + h / 7 % 7, 13) < 2;
    }

    @Override
    List<Resident> residents(int chunkX, int chunkZ) {
        List<Resident> found = new ArrayList<>();
        if (!heaven) return found;
        Yard yard = yard((chunkX << 4) + 8, (chunkZ << 4) + 8);
        if (yard.farm == Farm.NONE) return found;
        // One of them for every farm, and the people who have made their peace with it.
        add(found, chunkX, chunkZ, yard.x + 24, yard.z + 6, new Resident(ModEntities.HAYRULER, 0, 0, 0, 0.0F));
        for (int k = 0; k < (yard.farm == Farm.HOMESTEAD ? 3 : 1); k++) add(found, chunkX, chunkZ, yard.x - 15 + k * 3, yard.z + 14, new Resident(ModEntities.DEALER, 0, 0, 0, 0.0F));
        return found;
    }

    private void add(List<Resident> found, int chunkX, int chunkZ, int x, int z, Resident who) {
        int y = ground(x, z);
        if (x >> 4 == chunkX && z >> 4 == chunkZ && y > LAKE) found.add(new Resident(who.type(), x, y + 1, z, of(x, z, 783) % 360));
    }
}
