package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/**
 * Level 9: midnight in a suburb on gentle hills. The roads bend, no two houses have the same plan, and all of them are
 * furnished. Nobody is home.
 */
final class Suburbs extends Realm {
    private static final int ROW = 74, BLOCK = 150, LOT = 25, BASE = 30;
    private static final double ROAD = 4.0;
    /** Blocks around the Black Market in which the hills end. */
    private static final int MEET = 48;

    enum Use { HOUSE, EMPTY, PLAYGROUND, CARWASH, BUNGALOW }

    /** A house with its middle at (x, z), on ground y. The front is towards the road. */
    private record House(Use use, int x, int z, int y, int w, int d, int storeys, boolean north, int hash) {
        /** From the left, and from the front. */
        int u(int px) {
            return px - x + w / 2;
        }

        int v(int pz) {
            return north ? pz - z + d / 2 : d - (pz - z + d / 2);
        }

        Direction front() {
            return north ? Direction.NORTH : Direction.SOUTH;
        }
    }

    private final ConcurrentHashMap<Long, House> houses = new ConcurrentHashMap<>();

    Suburbs(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.LEVEL_9, seed, features, placement);
    }

    @Override
    BlockState frame() {
        return state(WHITE_SIDING);
    }

    // ------------------------------------------------------------------ the lie of the land

    private double bentX(int x, int z) {
        return x + (Noise.smooth(this, x, z, 90, 730) - 0.5) * 44.0;
    }

    private double bentZ(int x, int z) {
        return z + (Noise.smooth(this, x, z, 90, 731) - 0.5) * 44.0;
    }

    private int natural(int x, int z) {
        double y = BASE + Noise.smooth(this, x, z, 84, 732) * 15.0;
        Zone market = zoneNear(x, z, MEET);
        // The market is flat, and as high as its own streets.
        if (market != null) y = Noise.lerp(Math.clamp(-market.depth(x, z) / (double) MEET, 0.0, 1.0), ((City) market.realm).groundY() + market.lift, y);
        return (int) Math.round(y);
    }

    @Override
    void over(BlockState[] column, int x, int z, Zone zone) {
        column[column.length - 1] = BEDROCK;
        fill(column, column.length - 4, column.length - 1, state(VANTABLACK));
    }

    /** Blocks to the middle of the closest road. Rows are joined by side roads, never one behind the other. */
    private double road(double u, double v) {
        double row = Math.abs(v - Math.rint(v / ROW) * ROW);
        int between = (int) Math.floor(v / ROW);
        double shift = of(between, 3, 733) % BLOCK, along = u - shift;
        double side = Math.abs(along - Math.rint(along / BLOCK) * BLOCK);
        // Some of them end halfway, in a place to turn around.
        int which = (int) Math.rint(along / BLOCK);
        double into = v - between * ROW;
        if (of(which, between, 734) % 3 == 0) {
            if (into > ROW * 0.56) side = 99.0;
            double turn = Math.hypot(along - which * BLOCK, into - ROW * 0.5);
            side = Math.min(side, turn - 5.0);
        }
        return Math.min(row, side);
    }

    private boolean isField(int x, int z) {
        return Noise.smooth(this, x, z, 170, 737) > 0.74;
    }

    private House house(int lot, int row) {
        long key = (long) lot << 32 ^ row & 0xFFFFFFFFL;
        House known = houses.get(key);
        if (known != null) return known;
        // Even rows look at the road above them, odd ones at the road below.
        boolean north = Math.floorMod(row, 2) == 0;
        int h = of(lot, row, 735), h2 = of(lot, row, 736);
        double u = lot * LOT + 12 + h % 5 - 2, v = Math.floorDiv(row, 2) * ROW + (north ? 17.5 + h / 5 % 3 : ROW - 17.5 - h / 5 % 3);
        int x = (int) u, z = (int) v;
        for (int i = 0; i < 10; i++) {
            x += (int) Math.round(u - bentX(x, z));
            z += (int) Math.round(v - bentZ(x, z));
        }
        int w = 12 + h / 16 % 5, d = 11 + h / 128 % 4, roll = h2 % 100;
        double clear = 99.0;
        for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) clear = Math.min(clear, road(bentX(x + a * w / 2, z + b * d / 2), bentZ(x + a * w / 2, z + b * d / 2)));
        Use use = clear < ROAD + 2.5 || zoneNear(x, z, 20) != null ? Use.EMPTY : roll < 70 ? Use.HOUSE : roll < 84 ? Use.BUNGALOW : roll < 89 ? Use.PLAYGROUND : roll < 91 ? Use.CARWASH : Use.EMPTY;
        House house = new House(use, x, z, natural(x, z), w, d, use == Use.HOUSE ? 2 : 1, north, h2 / 100);
        if (houses.size() > 8192) houses.clear();
        houses.put(key, house);
        return house;
    }

    private @Nullable House nearest(int x, int z) {
        int lot = (int) Math.floor(bentX(x, z) / LOT), row = (int) Math.floor(bentZ(x, z) / (ROW / 2.0));
        House best = null;
        double score = Double.MAX_VALUE;
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                House house = house(lot + a, row + b);
                if (house.use == Use.EMPTY) continue;
                double distance = Math.max(Math.abs(x - house.x) - house.w / 2.0, Math.abs(z - house.z) - house.d / 2.0);
                if (distance >= score) continue;
                score = distance;
                best = house;
            }
        }
        return best;
    }

    private int ground(int x, int z, @Nullable House house) {
        if (house == null) return natural(x, z);
        double distance = Math.max(Math.abs(x - house.x) - house.w / 2.0, Math.abs(z - house.z) - house.d / 2.0);
        double t = Math.clamp((distance - 2.0) / 7.0, 0.0, 1.0);
        return (int) Math.round(Noise.lerp(t, house.y, natural(x, z)));
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        double u = bentX(x, z), v = bentZ(x, z), road = road(u, v);
        House house = nearest(x, z);
        boolean field = isField(x, z);
        int y = road < ROAD + 3.0 ? natural(x, z) : ground(x, z, field ? null : house);
        column[0] = BEDROCK;
        fill(column, 1, y - 2, state(Blocks.STONE));
        fill(column, y - 2, y, state(Blocks.DIRT));
        column[y] = state(Blocks.GRASS_BLOCK);
        column[column.length - 1] = BEDROCK;
        fill(column, column.length - 4, column.length - 1, state(VANTABLACK));
        if (road < ROAD) {
            column[y] = state(ModBlocks.ASPHALT);
            int roll = of(x, z, 738) % 100;
            if (roll < 5) column[y + 1] = state(ModBlocks.PUDDLE);
            else if (roll < 9 && road > 2.0) column[y + 1] = state(Blocks.LEAF_LITTER);
            return;
        }
        if (road < ROAD + 2.0) {
            column[y] = state(SIDEWALK);
            if (road > ROAD + 1.0 && of(x, z, 739) % 75 == 0 && !isDoorstep(x, z, y + 1, 4)) lamp(column, x, z, y);
            return;
        }
        if (field) {
            // Where the gardens stop, wheat begins. Level 10 is not far.
            if (of(x, z, 740) % 100 < 88 && !isDoorstep(x, z, y + 1, 4)) column[y + 1] = state(GOLDEN_WHEAT);
            return;
        }
        if (house != null && lot(column, x, z, y, house)) return;
        garden(column, x, z, y);
    }

    /** Most of them are off. */
    private void lamp(BlockState[] column, int x, int z, int y) {
        int h = of(x, z, 741) % 10;
        fill(column, y + 1, y + 5, state(Blocks.ANDESITE_WALL));
        column[y + 5] = state(h < 3 ? STREET_LAMP : DEAD_STREET_LAMP);
    }

    private void garden(BlockState[] column, int x, int z, int y) {
        if (isDoorstep(x, z, y + 1, 4)) return;
        int tx = Math.floorDiv(x, 11), tz = Math.floorDiv(z, 11), h = of(tx, tz, 742), dx = Math.floorMod(x, 11) - 5, dz = Math.floorMod(z, 11) - 5;
        if (h % 10 < 3 && Math.abs(dx) <= 2 && Math.abs(dz) <= 2 && road(bentX(x - dx, z - dz), bentZ(x - dx, z - dz)) > ROAD + 4) {
            City.tree(column, dx, dz, y, h);
            return;
        }
        int roll = of(x, z, 743) % 100;
        if (roll < 22) column[y + 1] = state(Blocks.SHORT_GRASS);
        else if (roll < 26) column[y + 1] = state(Blocks.LEAF_LITTER);
    }

    // ------------------------------------------------------------------ houses

    private static Block siding(House house) {
        return switch (house.hash % 6) {
            case 0 -> WHITE_SIDING;
            case 1 -> BLUE_SIDING;
            case 2 -> ModBlocks.STATION_BRICKS;
            case 3 -> YELLOW_SIDING;
            case 4 -> FACADE_PLASTER;
            default -> GREEN_SIDING;
        };
    }

    /** Returns whether the column belongs to the house or its drive. */
    private boolean lot(BlockState[] column, int x, int z, int y, House house) {
        int u = house.u(x), v = house.v(z), w = house.w, d = house.d;
        if (house.use == Use.PLAYGROUND) return playground(column, x - house.x, z - house.z, y, house);
        if (house.use == Use.CARWASH) return carwash(column, u, v, y, house);
        boolean inside = u >= 0 && u <= w && v >= 0 && v <= d;
        if (!inside) {
            // The path to the door, the drive, and a hedge or a fence at the back.
            int door = 2 + house.hash / 7 % (w - 4);
            if (v < 0 && v > -14 && Math.abs(u - door) < 1) {
                column[y] = state(SIDEWALK);
                return true;
            }
            if (v < 0 && v > -9 && u >= w - 1 && u <= w + 3) {
                column[y] = state(ModBlocks.CRACKED_CONCRETE);
                if (house.hash % 3 == 0) {
                    Direction front = house.front();
                    int lx = house.x - w / 2 + w + (front == Direction.NORTH ? 0 : 1), lz = front == Direction.NORTH ? house.z - d / 2 - 5 : house.z + (d - d / 2) + 5;
                    BlockState part = car(x - lx, z - lz, front, house.hash / 3, house.hash % 2 == 0);
                    if (part != null && isLevel(lx, lz, front, house)) column[y + 1] = part;
                }
                return true;
            }
            if (v == -10 && Math.abs(u - door) == 2) {
                column[y + 1] = facing(MAILBOX, house.front()).setValue(SearchableBlock.SEARCHED, house.hash % 2 == 0);
                return u > door;
            }
            if (v == d + 9 && u > -6 && u < w + 6 || (u == -6 || u == w + 6) && v > 2 && v <= d + 9) {
                column[y + 1] = house.hash % 4 == 0 ? leaves() : axis(PICKET_FENCE, v == d + 9);
                return true;
            }
            if (v > d + 2 && v < d + 7 && u > 1 && u < 6 && house.hash % 5 < 2) {
                if (u == 3 && v == d + 4) column[y + 1] = state(CAFETERIA_TABLE);
                else if (v == d + 4 && (u == 2 || u == 4)) column[y + 1] = facing(PARK_BENCH, u == 2 ? Direction.EAST : Direction.WEST);
                return true;
            }
            return false;
        }
        y = house.y;
        rooms(column, x, z, u, v, y, house);
        return true;
    }

    /** Whether all four wheels of a car would touch the ground. */
    private boolean isLevel(int lx, int lz, Direction front, House house) {
        int y = ground(lx, lz, house);
        for (int k = 0; k < 8; k++) {
            int x = k < 4 ? lx : lx + front.getClockWise().getStepX(), z = lz - front.getStepZ() * (k % 4);
            if (ground(x, z, house) != y || road(bentX(x, z), bentZ(x, z)) < ROAD + 2.0 || nearest(x, z) != house || isField(x, z)) return false;
        }
        return true;
    }

    private static BlockState leaves() {
        return Blocks.OAK_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
    }

    private static final int STOREY = 4;

    private void rooms(BlockState[] column, int x, int z, int u, int v, int y, House house) {
        int w = house.w, d = house.d, edge = Math.min(Math.min(u, w - u), Math.min(v, d - v)), n = house.storeys, door = 2 + house.hash / 7 % (w - 4);
        Block wall = siding(house);
        boolean gable = house.hash / 40 % 2 == 0;
        int roof = y + n * STOREY + 1, rise = gable ? Math.min(v, d - v) : Math.min(u, w - u);
        column[y] = state(WALNUT_FLOOR);
        fill(column, y + 1, roof + rise, AIR);
        for (int h = roof; h < roof + rise; h++) if (edge == 0) column[h] = state(wall);
        column[roof + rise] = state(house.hash / 80 % 2 == 0 ? RED_SHINGLES : GREY_SHINGLES);
        if (edge == 0) {
            int along = v == 0 || v == d ? u : v;
            boolean corner = (u == 0 || u == w) && (v == 0 || v == d);
            for (int h = y + 1; h < roof; h++) column[h] = state(corner ? Blocks.STRIPPED_BIRCH_LOG : wall);
            for (int k = 0; k < n; k++) if (!corner && along % 4 >= 2 && !(k == 0 && v == 0 && Math.abs(u - door) <= 1)) column[y + k * STOREY + 2] = column[y + k * STOREY + 3] = state(Blocks.GLASS);
            if (v == 0 && u == door || v == d && u == w / 2) fill(column, y + 1, y + 3, AIR);
            return;
        }
        if (n > 1) column[y + STOREY] = state(WALNUT_FLOOR);
        column[y + n * STOREY] = state(Blocks.BIRCH_PLANKS);
        // Steps along the left wall, from the back to the front.
        if (n > 1 && u == 1 && v >= d - 6 && v <= d - 2) {
            int step = d - 1 - v;
            if (step <= STOREY) {
                fill(column, y + 1, y + step, state(Blocks.BIRCH_PLANKS));
                column[y + STOREY] = AIR;
                column[y + step] = facing(Blocks.OAK_STAIRS, house.front());
            }
            return;
        }
        if (n > 1 && u == 2 && v >= d - 4 && v <= d - 2) column[y + STOREY + 1] = axis(BALCONY_RAILING, false);
        int split = d / 2, cut = w / 2;
        for (int k = 0; k < n; k++) {
            int floor = y + k * STOREY;
            boolean open = k == 0 && house.hash / 160 % 3 == 0;
            // One wall across, and another from it to the back.
            if (v == split && !open) {
                if (u != 3 && u != w - 3) fill(column, floor + 1, floor + STOREY, state(ModBlocks.PALE_WALL));
                else column[floor + 3] = state(ModBlocks.PALE_WALL);
                continue;
            }
            if (u == cut + 1 && (v > split || k > 0 && v < split)) {
                if (v != split + 2 && v != split - 2) fill(column, floor + 1, floor + STOREY, state(ModBlocks.PALE_WALL));
                else column[floor + 3] = state(ModBlocks.PALE_WALL);
                continue;
            }
            furniture(column, x, z, floor, u, v, k, w, d, split, cut + 1, door, house);
        }
    }

    private void furniture(BlockState[] column, int x, int z, int floor, int u, int v, int storey, int w, int d, int split, int cut, int door, House house) {
        boolean back = v > split, right = u > cut;
        int roll = of(x, z * 8 + storey, 744) % 100;
        Direction front = house.front(), left = Direction.WEST;
        if (storey == 0) {
            if (!back) {
                // The living room.
                if (v == 1 && Math.abs(u - door) <= 1) return;
                if (v == split - 1 && (u == 5 || u == 6)) column[floor + 1] = facing(SOFA, front);
                else if (v == 2 && u == (door > 6 ? 4 : w - 4)) column[floor + 1] = facing(ModBlocks.DEAD_MONITOR, front.getOpposite());
                else if (u == w - 1 && v > 1 && v < 4) column[floor + 1] = facing(DUSTY_BOOKCASE, left).setValue(SearchableBlock.SEARCHED, roll < 60);
                else if (u == 1 && v == 2) column[floor + 1] = state(ModBlocks.PLANTER);
            } else if (right) {
                // The kitchen. The fridge is not running, and nobody should open it without need.
                if (v == d - 1 && u != w / 2 && u < w) column[floor + 1] = u == w - 1 ? facing(FRIDGE, front).setValue(SearchableBlock.SEARCHED, roll < 50) : facing(KITCHEN_COUNTER, front).setValue(SearchableBlock.SEARCHED, roll < 55);
                else if (u == w - 3 && v == split + 2) column[floor + 1] = state(CAFETERIA_TABLE);
                else if (u == w - 2 && v == split + 2) column[floor + 1] = facing(DINER_SEAT, left);
            } else if (v == d - 1 && u > 3 && u < cut - 1 && u != w / 2) {
                column[floor + 1] = facing(u % 2 == 0 ? WARDROBE : ModBlocks.SUPPLY_CRATE, front).setValue(SearchableBlock.SEARCHED, roll < 60);
            }
            return;
        }
        if (!back) {
            if (v == 1 && (u == 4 || u == w - 3)) column[floor + 1] = facing(HOTEL_BED, front.getOpposite());
            else if (v == 1 && (u == 5 || u == w - 2)) column[floor + 1] = facing(NIGHTSTAND_LAMP, front.getOpposite());
            else if ((u == 1 || u == w - 1) && v == 3) column[floor + 1] = facing(WARDROBE, u == 1 ? Direction.EAST : left).setValue(SearchableBlock.SEARCHED, roll < 55);
        } else if (right) {
            if (v == d - 1 && u == w - 2) column[floor + 1] = facing(HOTEL_BED, front);
            else if (u == w - 1 && v == split + 1) column[floor + 1] = facing(DUSTY_BOOKCASE, left).setValue(SearchableBlock.SEARCHED, roll < 60);
        } else if (v == d - 1 && u == cut - 1) {
            column[floor + 1] = Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3);
        } else if (v == split + 1 && u == cut - 1) {
            column[floor + 1] = facing(ModBlocks.MEDICINE_SHELF, left);
        }
    }

    /** Swings, and a tube with a window in it that is brighter than the sky. */
    private boolean playground(BlockState[] column, int dx, int dz, int y, House house) {
        if (Math.abs(dx) > 8 || Math.abs(dz) > 7) return false;
        column[y] = state(Blocks.SAND);
        if (Math.abs(dx) == 8 || Math.abs(dz) == 7) {
            column[y] = state(SIDEWALK);
            return true;
        }
        if (dz == -3 && (dx == -6 || dx == -1)) fill(column, y + 1, y + 5, state(Blocks.STRIPPED_BIRCH_LOG));
        else if (dz == -3 && dx > -6 && dx < -1) {
            column[y + 4] = state(Blocks.STRIPPED_BIRCH_LOG);
            if (dx % 2 == 0) {
                column[y + 3] = column[y + 2] = state(Blocks.IRON_CHAIN);
                column[y + 1] = state(Blocks.BIRCH_SLAB);
            }
        } else if (dx >= 2 && dx <= 6 && dz >= -2 && dz <= 0) {
            boolean shell = dz != -1;
            column[y + 1] = state(shell ? Blocks.CONCRETE.red() : Blocks.AIR);
            column[y + 2] = state(shell ? dx == 4 ? DARK_SKYLIGHT : Blocks.CONCRETE.yellow() : Blocks.AIR);
            column[y + 3] = state(Blocks.CONCRETE.red());
        } else if (dx == 4 && dz == 4) {
            column[y + 1] = facing(ModBlocks.SUPPLY_CRATE, Direction.NORTH).setValue(SearchableBlock.SEARCHED, house.hash % 2 == 0);
        }
        return true;
    }

    /** People say that whoever walks through one comes out somewhere else. That is true for some of them. */
    private boolean carwash(BlockState[] column, int u, int v, int y, House house) {
        int w = house.w, d = house.d;
        if (u < 2 || u > w - 2 || v < 0 || v > d) return false;
        column[y] = state(ModBlocks.CRACKED_CONCRETE);
        column[y + 5] = state(WHITE_SIDING);
        if (u == 2 || u == w - 2) fill(column, y + 1, y + 5, state(v % 4 == 2 ? Blocks.GLASS : BLUE_SIDING));
        else if ((v == 3 || v == d - 3) && u % 2 == 0) column[y + 4] = column[y + 3] = state(Blocks.WOOL.cyan());
        else if (v == d / 2 && u == w / 2) column[y + 4] = axis(ModBlocks.RECESSED_LIGHT, true);
        return true;
    }

    // ------------------------------------------------------------------ doorways

    /** Beside the road, as if somebody had put a door frame out for collection. */
    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        int x = cx * SITE + 8, z = cz * SITE + 8;
        double v = bentZ(x, z), want = Math.rint(v / ROW) * ROW + (v > Math.rint(v / ROW) * ROW ? ROAD + 2.0 : -ROAD - 2.0);
        for (int i = 0; i < 12; i++) z += (int) Math.round(want - bentZ(x, z));
        Direction side = want > Math.rint(v / ROW) * ROW ? Direction.NORTH : Direction.SOUTH;
        return new Door(x, natural(x, z + side.getStepZ() * 2) + 1, z, side, exit);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        Door door = door(cx, cz, null);
        int x = door.x() + 3, z = door.z() + door.side().getStepZ() * 3;
        return road(bentX(x, z), bentZ(x, z)) < ROAD + 1.5 ? new Spot(x, natural(x, z) + 1, z) : null;
    }

    @Override
    int clearance() {
        return 32;
    }

    @Override
    public boolean isStreet(int x, int z) {
        return road(bentX(x, z), bentZ(x, z)) < ROAD + 2.0;
    }
}
