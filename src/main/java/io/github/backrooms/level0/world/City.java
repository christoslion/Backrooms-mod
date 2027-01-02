package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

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
 * Level 11, and two places that look like parts of it: the Black Market (9.2) and the Refuge (11.2). Streets at uneven
 * distances, and every block between them cut into lots of its own. Towers, shops, parks, canals and a subway.
 */
final class City extends Realm {
    /** How many blocks wide the megacity in Level 10 is, and the part of it that is the Refuge. */
    static final int BLOCKS = 15, REFUGE_BLOCKS = 3;
    private static final int LINES = 80, WALK = 3, STOREY = 5, CORE = 7;

    enum Theme { METROPOLIS, MARKET, REFUGE }

    enum Use { BUILDING, SEALED, PLAZA, PARK, PARKING, SITE, DECK, BANNER }

    /** One piece of a block. The front is the side with a street in front of it, or null in the middle of a block. */
    private record Lot(int x0, int z0, int x1, int z1, Use use, int storeys, Direction front, int hash) {
        int width() {
            return front.getAxis() == Direction.Axis.Z ? x1 - x0 + 1 : z1 - z0 + 1;
        }

        int depth() {
            return front.getAxis() == Direction.Axis.Z ? z1 - z0 + 1 : x1 - x0 + 1;
        }

        /** Along the front, and away from it. */
        int u(int x, int z) {
            return front.getAxis() == Direction.Axis.Z ? x - x0 : z - z0;
        }

        int v(int x, int z) {
            return switch (front) {
                case NORTH -> z - z0;
                case SOUTH -> z1 - z;
                case WEST -> x - x0;
                default -> x1 - x;
            };
        }

        Direction back() {
            return front.getOpposite();
        }
    }

    private record Quarter(int x0, int z0, int x1, int z1, List<Lot> lots) {}

    private final Theme theme;
    /** The street. */
    private final int ground;
    /** Whose streets these are. The Refuge in Level 11 shares those of the city around it. */
    private City plan = this;
    private final ConcurrentHashMap<Long, Quarter> quarters = new ConcurrentHashMap<>();

    City(Sublevel sublevel, long seed, Set<Feature> features, Placement placement) {
        super(sublevel, seed, features, placement);
        theme = sublevel == Sublevel.LEVEL_11 ? Theme.METROPOLIS : sublevel == Sublevel.BLACK_MARKET ? Theme.MARKET : Theme.REFUGE;
        ground = theme == Theme.METROPOLIS ? 40 : 24;
    }

    @Override
    BlockState frame() {
        return state(theme == Theme.REFUGE ? ORANGE_PANEL : ModBlocks.BRUTALIST_CONCRETE);
    }

    // ------------------------------------------------------------------ streets

    private int line(boolean alongZ, int k) {
        return k * LINES + plan.of(k, alongZ ? 1 : 2, 700) % 26;
    }

    private int wide(boolean alongZ, int k) {
        return plan.of(k, alongZ ? 1 : 2, 701) % 3 == 0 ? 15 : 9;
    }

    private int index(boolean alongZ, int at) {
        int k = Math.floorDiv(at, LINES);
        return at < line(alongZ, k) ? k - 1 : k;
    }

    // ------------------------------------------------------------------ as a part of another level

    /** So many blocks of this city, with a street all around. */
    Zone zone(int x, int z, int blocks, int lift, int top) {
        int i = index(true, x) - blocks / 2, j = index(false, z) - blocks / 2;
        while (isCanal(i) || isCanal(i + blocks)) i++;
        return Zone.square(this, line(true, i), line(false, j), line(true, i + blocks) + wide(true, i + blocks) - 1, line(false, j + blocks) + wide(false, j + blocks) - 1, lift, top);
    }

    /** The middle of the street from west to east that is closest to z. */
    int streetNear(int z) {
        int j = index(false, z);
        return line(false, j) + wide(false, j) / 2;
    }

    int groundY() {
        return ground;
    }

    /** A few blocks somewhere in this city, where it is winter. The streets around them still belong to the city. */
    Zone refuge(City refuge, Zone city) {
        refuge.plan = this;
        int i = index(true, city.x) + (city.gateX < city.x ? 2 : -4), j = index(false, city.z) + (of(7, 7, 727) % 2 == 0 ? 2 : -4);
        while (isCanal(i) || isCanal(i + 1) || isCanal(i + 2) || isCanal(i + 3)) i++;
        Zone zone = Zone.square(refuge, line(true, i) + wide(true, i), line(false, j) + wide(false, j), line(true, i + REFUGE_BLOCKS) - 1, line(false, j + REFUGE_BLOCKS) - 1,
                ground - refuge.ground, 100);
        // Away from the edge, where there is something to stand on.
        zone.gateX = zone.x;
        zone.gateZ = zone.z;
        return zone;
    }

    @Override
    void over(BlockState[] column, int x, int z, Zone zone) {
        column[column.length - 1] = BEDROCK;
        fill(column, column.length - 12 + (int) (Noise.rough(this, x, z, 24, 702) * 3.0), column.length - 1, state(ModBlocks.FOG_BANK));
    }

    private boolean isCanal(int i) {
        return theme == Theme.METROPOLIS && Math.floorMod(i, 5) == 2;
    }

    private boolean isSubway(int i) {
        return theme == Theme.METROPOLIS && Math.floorMod(i, 3) == 0 && !isCanal(i);
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        int i = index(true, x), j = index(false, z), dx = x - line(true, i), dz = z - line(false, j), wx = wide(true, i), wz = wide(false, j);
        column[0] = BEDROCK;
        fill(column, 1, ground - 2, state(theme == Theme.METROPOLIS ? ModBlocks.BRUTALIST_CONCRETE : Blocks.STONE));
        fill(column, ground - 2, ground, state(ModBlocks.BRUTALIST_CONCRETE));
        sky(column, x, z);
        boolean northSouth = dx < wx, eastWest = dz < wz;
        if (isSubway(i) && northSouth) subway(column, x, dx, wx, z, dz, j);
        if (northSouth && isCanal(i) && !eastWest) canal(column, dx, wx, z);
        else if (northSouth || eastWest) street(column, x, z, dx, dz, wx, wz, northSouth, eastWest, isCanal(i));
        else {
            Quarter quarter = quarter(i, j);
            int edge = Math.min(Math.min(x - quarter.x0, quarter.x1 - x), Math.min(z - quarter.z0, quarter.z1 - z));
            if (edge < WALK) {
                sidewalk(column, x, z, edge, quarter);
                if (isSubway(i) && x - quarter.x0 < 2) entrance(column, x - quarter.x0, dz - wz);
            } else {
                for (Lot lot : quarter.lots) {
                    if (x >= lot.x0 && x <= lot.x1 && z >= lot.z0 && z <= lot.z1) {
                        lot(column, x, z, lot);
                        break;
                    }
                }
            }
        }
        if (theme == Theme.REFUGE && !column[ground].isAir()) snow(column, x, z);
    }

    private void sky(BlockState[] column, int x, int z) {
        column[column.length - 1] = BEDROCK;
        if (theme == Theme.METROPOLIS) fill(column, column.length - 12 + (int) (Noise.rough(this, x, z, 24, 702) * 3.0), column.length - 1, state(ModBlocks.FOG_BANK));
        else fill(column, column.length - 4, column.length - 1, state(VANTABLACK));
        if (theme == Theme.METROPOLIS && Math.floorMod(x, 9) == 4 && Math.floorMod(z, 9) == 4) {
            for (int y = ground + 7; y < column.length - 14; y += 10) column[y] = state(ModBlocks.GLOW).setValue(GlowBlock.LIGHT, 12);
        }
    }

    private void street(BlockState[] column, int x, int z, int dx, int dz, int wx, int wz, boolean ns, boolean ew, boolean bridge) {
        int across = ns ? dx : dz, wide = ns ? wx : wz, along = ns ? z : x;
        column[ground] = state(ModBlocks.ASPHALT);
        if (bridge && ns) {
            // Bridges over the canal have railings, and something to hold them up.
            if (dz == 0 || dz == wz - 1) column[ground + 1] = axis(BALCONY_RAILING, true);
            fill(column, ground - 8, ground - 2, state(Blocks.WATER));
            column[ground - 2] = AIR;
            return;
        }
        if (ns && ew) return;
        if (across == wide / 2 && Math.floorMod(along, 6) < 3) column[ground] = state(ModBlocks.MARKED_ASPHALT);
        if (wide > 9 && (across == wide / 2 - 1 || across == wide / 2 + 1)) column[ground] = state(Blocks.GRASS_BLOCK);
        int roll = of(x, z, 703) % 1000;
        if (roll < 6) column[ground + 1] = state(ModBlocks.PUDDLE);
        // Cars, parked along both kerbs. None of them will ever start.
        int slot = Math.floorDiv(along, 9), h = of(slot, (ns ? index(true, x) : index(false, z)) * 2 + (ns ? 1 : 0), 704 + (across < wide / 2 ? 0 : 1));
        if (h % 100 > (theme == Theme.REFUGE ? 12 : 34)) return;
        boolean low = across < wide / 2;
        int from = slot * 9 + 2, kerb = low ? 0 : wide - 2;
        if (!ns && !low) {
            // Nobody parks in front of a doorway.
            for (Door door : doorsAround(Math.floorDiv(from + 2, SITE), Math.floorDiv(z, SITE))) if (Math.abs(door.x() - from - 2) < 6) return;
        }
        int a = across - kerb, b = along - from;
        Direction front = ns ? low ? Direction.SOUTH : Direction.NORTH : low ? Direction.WEST : Direction.EAST;
        // The left headlight, counted from the corner of the two by four blocks.
        int lx = ns ? front == Direction.SOUTH ? 1 : 0 : front == Direction.EAST ? 3 : 0, lz = ns ? front == Direction.SOUTH ? 3 : 0 : front == Direction.EAST ? 0 : 1;
        BlockState part = ns ? car(a - lx, b - lz, front, h / 100, h % 7 < 4) : car(b - lx, a - lz, front, h / 100, h % 7 < 4);
        if (part != null && !isStreet(!ns, from) && !isStreet(!ns, from + 3)) column[ground + 1] = part;
    }

    private boolean isStreet(boolean alongZ, int at) {
        int k = index(alongZ, at);
        return at - line(alongZ, k) < wide(alongZ, k);
    }

    private void sidewalk(BlockState[] column, int x, int z, int edge, Quarter quarter) {
        column[ground] = state(SIDEWALK);
        boolean onX = Math.min(x - quarter.x0, quarter.x1 - x) == edge;
        int along = onX ? z : x;
        int k = Math.floorMod(along, 18), h = of(x, z, 705);
        if (onX && Math.abs(k - 14) <= 1 && theme != Theme.REFUGE && of(Math.floorDiv(along, 18), quarter.x0 * 3 + quarter.z0 + (onX ? 1 : 0), 726) % 3 == 0) {
            if (!isDoorstep(x, z, ground + 1, 5) && !(isSubway(index(true, x)) && x - quarter.x0 < 3)) tree(column, edge - 1, k - 14, ground, 1);
            return;
        }
        if (edge != 0) return;
        if (k == 9 && !isDoorstep(x, z, ground + 1, 3)) {
            boolean works = theme != Theme.METROPOLIS || h % 5 > 0;
            fill(column, ground + 1, ground + 5, state(Blocks.ANDESITE_WALL));
            column[ground + 5] = state(works ? STREET_LAMP : DEAD_STREET_LAMP);
        } else if (k == 3 && h % 3 == 0 && !isDoorstep(x, z, ground + 1, 3)) {
            column[ground + 1] = facing(MAILBOX, onX ? x == quarter.x0 ? Direction.WEST : Direction.EAST : z == quarter.z0 ? Direction.NORTH : Direction.SOUTH).setValue(SearchableBlock.SEARCHED, h % 2 == 0);
        }
    }

    private static BlockState leaves(Block block) {
        return block.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
    }

    private void canal(BlockState[] column, int dx, int wx, int z) {
        fill(column, ground - 9, ground + 1, state(CANAL_BRICK));
        if (dx == 0 || dx == wx - 1) {
            if (Math.floorMod(z, 24) == 11) column[ground + 1] = AIR;
            else column[ground + 1] = state(Blocks.STONE_BRICK_WALL);
            return;
        }
        fill(column, ground - 8, ground - 2, state(Blocks.WATER));
        fill(column, ground - 2, ground + 1, AIR);
        // A ladder every now and then.
        if (dx == 1 && Math.floorMod(z, 24) == 11) {
            for (int y = ground - 5; y <= ground; y++) column[y] = y < ground - 2 ? facing(Blocks.LADDER, Direction.EAST).setValue(BlockStateProperties.WATERLOGGED, true) : facing(Blocks.LADDER, Direction.EAST);
        }
    }

    // ------------------------------------------------------------------ below the streets

    private static final int DEEP = 12;

    private void subway(BlockState[] column, int x, int dx, int wx, int z, int dz, int j) {
        int y = ground - DEEP;
        boolean wall = dx == 0 || dx == wx - 1, station = dz > wide(false, j) - 2 && dz < 44;
        fill(column, y - 1, y + 8, state(SUBWAY_TILE));
        if (wall) {
            // The stairs come out here.
            if (dx == wx - 1 && dz - wide(false, j) >= 17 && dz - wide(false, j) <= 19) fill(column, y + 2, y + 5, AIR);
            return;
        }
        fill(column, y + 1, y + 7, AIR);
        boolean track = Math.abs(dx - 3) <= 1 || wx > 9 && Math.abs(dx - 7) <= 1;
        if (!track && station || dx > (wx > 9 ? 8 : 4) && !track) column[y + 1] = state(dx == (wx > 9 ? 9 : 5) ? ModBlocks.HAZARD_CONCRETE : SIDEWALK);
        else column[y] = state(Blocks.GRAVEL);
        if (dx == 3 || wx > 9 && dx == 7) column[y + 1] = state(Blocks.RAIL);
        if (Math.floorMod(z, 11) == 5 && dx == wx - 3) column[y + 6] = axis(station ? ModBlocks.RECESSED_LIGHT : ModBlocks.RECESSED_LIGHT, false);
        if (station && dx == wx - 3 && Math.floorMod(z, 9) == 1) column[y + 2] = facing(PARK_BENCH, Direction.WEST);
        if (station && dx == wx - 2 && Math.floorMod(z, 14) == 3) column[y + 2] = facing(SNACK_MACHINE, Direction.WEST);
    }

    /** Steps from the pavement, down along the street. a: 0 or 1, from the kerb. b: from the corner. */
    private void entrance(BlockState[] column, int a, int b) {
        int steps = DEEP - 1, from = 6;
        if (b < from - 1 || b > from + steps + 2) return;
        int down = b - from;
        if (down < 0) return;
        if (down > steps) {
            // The bottom, and the way to the platform.
            fill(column, ground - DEEP + 2, ground - DEEP + 5, AIR);
            column[ground - DEEP + 1] = state(SIDEWALK);
            return;
        }
        int y = ground - down;
        fill(column, y + 1, Math.min(ground + 1, y + 5), AIR);
        if (down < 5) fill(column, y, ground + 1, AIR);
        column[y] = facing(Blocks.STONE_BRICK_STAIRS, Direction.NORTH);
        fill(column, y - 1, y, state(SUBWAY_TILE));
        if (down >= 5) column[ground] = state(SIDEWALK);
    }

    // ------------------------------------------------------------------ lots

    private Quarter quarter(int i, int j) {
        long key = (long) i << 32 ^ j & 0xFFFFFFFFL;
        Quarter known = quarters.get(key);
        if (known != null) return known;
        int x0 = line(true, i) + wide(true, i), z0 = line(false, j) + wide(false, j), x1 = line(true, i + 1) - 1, z1 = line(false, j + 1) - 1;
        List<Lot> lots = new ArrayList<>();
        split(lots, i, j, x0 + WALK, z0 + WALK, x1 - WALK, z1 - WALK, x0 + WALK, z0 + WALK, x1 - WALK, z1 - WALK, 1);
        Quarter quarter = new Quarter(x0, z0, x1, z1, lots);
        if (quarters.size() > 1024) quarters.clear();
        quarters.put(key, quarter);
        return quarter;
    }

    private void split(List<Lot> lots, int i, int j, int x0, int z0, int x1, int z1, int bx0, int bz0, int bx1, int bz1, int path) {
        int w = x1 - x0 + 1, d = z1 - z0 + 1, h = of(i * 64 + path, j, 706), most = theme == Theme.METROPOLIS ? 30 : 24;
        boolean canX = w >= 30, canZ = d >= 30;
        if ((canX || canZ) && (Math.max(w, d) > most + 14 || h % 100 < 74)) {
            boolean alongX = canX && (!canZ || w > d || w == d && h % 2 == 0);
            int length = alongX ? w : d, cut = 14 + h / 128 % (length - 27), alley = h / 8192 % 3 == 0 ? 2 : 0;
            if (length - cut - alley < 13) alley = 0;
            if (alongX) {
                split(lots, i, j, x0, z0, x0 + cut - 1, z1, bx0, bz0, bx1, bz1, path * 2);
                split(lots, i, j, x0 + cut + alley, z0, x1, z1, bx0, bz0, bx1, bz1, path * 2 + 1);
            } else {
                split(lots, i, j, x0, z0, x1, z0 + cut - 1, bx0, bz0, bx1, bz1, path * 2);
                split(lots, i, j, x0, z0 + cut + alley, x1, z1, bx0, bz0, bx1, bz1, path * 2 + 1);
            }
            return;
        }
        Direction front = null;
        for (int k = 0; k < 4; k++) {
            Direction side = SIDES[(h / 16 + k) % 4];
            boolean street = switch (side) {
                case NORTH -> z0 == bz0;
                case SOUTH -> z1 == bz1;
                case WEST -> x0 == bx0;
                default -> x1 == bx1;
            };
            if (street) front = side;
        }
        int roll = of(i * 64 + path, j, 707) % 100, h2 = of(i * 64 + path, j, 708);
        double dense = Noise.smooth(this, x0, z0, 230, 709);
        Use use;
        int storeys = 1;
        if (front == null) use = roll < 50 ? Use.PARKING : Use.PARK;
        else {
            switch (theme) {
                case METROPOLIS -> {
                    use = roll < 42 ? Use.BUILDING : roll < 70 ? Use.SEALED : roll < 78 ? Use.PLAZA : roll < 88 ? Use.PARK : roll < 94 ? Use.PARKING : Use.SITE;
                    storeys = 2 + (int) (dense * dense * 19.0) + h2 % 4;
                    if (use == Use.BUILDING) storeys = Math.min(storeys, 14);
                }
                case MARKET -> {
                    use = roll < 62 ? Use.BUILDING : roll < 76 ? Use.DECK : roll < 86 ? Use.PARK : Use.PARKING;
                    storeys = use == Use.DECK ? 3 : 1 + (int) (dense * 4.0) + h2 % 2;
                }
                default -> {
                    use = roll < 4 ? Use.BANNER : roll < 46 ? Use.BUILDING : roll < 84 ? Use.SEALED : Use.PARK;
                    storeys = use == Use.BANNER ? 7 : 4 + h2 % 3;
                }
            }
            if ((use == Use.BUILDING || use == Use.DECK) && Math.min(w, d) < 12) use = Use.PARKING;
        }
        lots.add(new Lot(x0, z0, x1, z1, use, storeys, front == null ? Direction.NORTH : front, h2));
    }

    private void lot(BlockState[] column, int x, int z, Lot lot) {
        int u = lot.u(x, z), v = lot.v(x, z), w = lot.width() - 1, d = lot.depth() - 1;
        switch (lot.use) {
            case BUILDING -> building(column, x, z, u, v, w, d, lot);
            case SEALED -> sealed(column, x, z, u, v, w, d, lot);
            case BANNER -> banner(column, x, z, u, v, w, d, lot);
            case DECK -> deck(column, x, z, u, v, w, d, lot);
            case PLAZA -> plaza(column, x, z, u - w / 2, v - d / 2, Math.min(w, d) / 2, lot);
            case PARK -> park(column, x, z, u, v, w, d, lot);
            case PARKING -> parking(column, x, z, lot);
            case SITE -> site(column, x, z, u, v, w, d, lot);
        }
    }

    /** What a building is made of: walls, and what is between the windows. */
    private Block[] look(Lot lot) {
        if (theme == Theme.REFUGE) return new Block[] {WHITE_PANEL, ORANGE_PANEL};
        return switch (lot.hash / 8 % (theme == Theme.MARKET ? 4 : 7)) {
            case 0 -> new Block[] {SOOTY_BRICK, ModBlocks.STATION_BRICKS};
            case 1 -> new Block[] {FACADE_PLASTER, Blocks.STONE_BRICKS};
            case 2 -> new Block[] {ModBlocks.WHITE_BRICK, SOOTY_BRICK};
            case 3 -> new Block[] {ModBlocks.BRUTALIST_CONCRETE, COLD_CONCRETE};
            case 4 -> new Block[] {ModBlocks.CHALKY_CONCRETE, ModBlocks.BRUTALIST_CONCRETE};
            case 5 -> new Block[] {LIBRARY_MARBLE, ModBlocks.BRUTALIST_CONCRETE};
            default -> new Block[] {COLD_CONCRETE, ModBlocks.CORRUGATED_METAL};
        };
    }

    // ------------------------------------------------------------------ buildings with a way in

    private void building(BlockState[] column, int x, int z, int u, int v, int w, int d, Lot lot) {
        int n = lot.storeys, edge = Math.min(Math.min(u, w - u), Math.min(v, d - v));
        Block[] look = look(lot);
        int top = ground + n * STOREY;
        for (int k = 0; k <= n; k++) column[ground + k * STOREY] = state(k == 0 ? SIDEWALK : k == n ? ModBlocks.BRUTALIST_CONCRETE : floorOf(lot, k));
        if (edge == 0) {
            facade(column, x, z, u, v, w, d, lot, look, n);
            column[top + 1] = state(look[1]);
            return;
        }
        if (stairs(column, u, v, d, n, lot, true)) return;
        for (int k = 0; k < n; k++) {
            int y = ground + k * STOREY;
            if (k == 0 && lot.hash / 64 % 3 != 0) shop(column, y, u, v, w, d, edge, lot, x, z);
            else rooms(column, y, u, v, w, d, edge, lot, k, x, z);
        }
        if (u == w / 2 && v == d / 2) column[top + 1] = state(ModBlocks.VENT_GRATE);
        else if (of(x, z, 710) % 90 == 0) fill(column, top + 1, top + 3, state(ModBlocks.CORRUGATED_METAL));
    }

    private Block floorOf(Lot lot, int k) {
        return switch (of(lot.hash, k, 711) % 5) {
            case 0 -> ModBlocks.OFFICE_CARPET;
            case 1 -> WALNUT_FLOOR;
            case 2 -> SNACK_TILE;
            case 3 -> Blocks.OAK_PLANKS;
            default -> ModBlocks.BRUTALIST_CONCRETE;
        };
    }

    private void facade(BlockState[] column, int x, int z, int u, int v, int w, int d, Lot lot, Block[] look, int storeys) {
        boolean front = v == 0, corner = (u == 0 || u == w) && (v == 0 || v == d);
        int along = v == 0 || v == d ? u : v, rhythm = 3 + lot.hash / 4 % 3;
        for (int k = 0; k < storeys; k++) {
            int y = ground + k * STOREY;
            boolean window = !corner && Math.floorMod(along, rhythm) != 0;
            for (int h = 0; h < STOREY; h++) column[y + h] = state(h == 0 || h == 4 ? look[1] : look[0]);
            if (k == 0 && front) {
                if (!corner && Math.abs(u - w / 2) > 1) fill(column, y + 1, y + 4, window ? state(Blocks.GLASS) : state(look[0]));
                if (u == w / 2) fill(column, y + 1, y + 4, AIR);
            } else if (window && (k > 0 || v != d)) {
                boolean barred = theme == Theme.REFUGE && of(x, z * 16 + k, 712) % 3 != 0;
                fill(column, y + 2, y + 4, barred ? state(BARRED_WINDOW) : state(Blocks.GLASS));
            }
        }
    }

    /** Two lanes of steps at the back of the building, which take turns. Goes up to the roof. */
    private boolean stairs(BlockState[] column, int u, int v, int d, int storeys, Lot lot, boolean roof) {
        int from = d - CORE - 1, s = v - from;
        if (u < 1 || u > 5 || s < 0 || s > CORE) return false;
        if (u == 5) {
            // Something to hold on to, with a gap at both landings.
            if (s >= 2 && s <= 5) for (int k = 1; k <= storeys; k++) column[ground + k * STOREY + 1] = axis(BALCONY_RAILING, lot.front.getAxis() == Direction.Axis.X);
            return true;
        }
        for (int k = 0; k < (roof ? storeys : storeys - 1); k++) {
            int y = ground + k * STOREY;
            boolean even = k % 2 == 0;
            if (u <= 2 != even) continue;
            int step = even ? s : 6 - s;
            if (step < 1 || step > STOREY) continue;
            fill(column, y + 1, y + step, state(ModBlocks.BRUTALIST_CONCRETE));
            fill(column, y + step + 1, Math.min(column.length - 2, y + STOREY + 4), AIR);
            if (step < STOREY) column[y + STOREY] = AIR;
            column[y + step] = facing(Blocks.POLISHED_ANDESITE_STAIRS, even ? lot.back() : lot.front);
        }
        if ((u == 2 || u == 3) && s == 0) for (int k = 0; k < storeys; k++) column[ground + k * STOREY + 4] = axis(ModBlocks.RECESSED_LIGHT, true);
        return true;
    }

    private void shop(BlockState[] column, int y, int u, int v, int w, int d, int edge, Lot lot, int x, int z) {
        boolean works = lot.hash / 256 % 4 > 0;
        if (Math.floorMod(u, 6) == 3 && Math.floorMod(v, 6) == 3) column[y + 4] = axis(works ? ModBlocks.RECESSED_LIGHT : ModBlocks.FLICKERING_RECESSED_LIGHT, true);
        if (Math.abs(u - w / 2) <= 1 || edge == 0 || v > d - CORE - 3 && u < 8) return;
        int kind = lot.hash / 1024 % 4, roll = of(x, z, 713) % 100;
        boolean aisle = Math.floorMod(u, 4) == 2 && v > 3 && v < d - 2;
        switch (kind) {
            case 0 -> {
                if (aisle) for (int h = 1; h < 3; h++) column[y + h] = facing(PANTRY_SHELF, u % 8 < 4 ? lot.front.getClockWise() : lot.front.getCounterClockWise()).setValue(SearchableBlock.SEARCHED, (roll + h * 31) % 100 < 72);
                else if (v == d - 1 && u > 8) column[y + 1] = facing(FRIDGE, lot.front).setValue(SearchableBlock.SEARCHED, roll < 65);
            }
            case 1 -> {
                if (v > 2 && Math.floorMod(v, 4) == 1 && Math.floorMod(u, 4) == 1) column[y + 1] = state(CAFETERIA_TABLE);
                else if (v > 2 && Math.floorMod(v, 4) == 1 && Math.floorMod(u, 4) == 0) column[y + 1] = facing(DINER_SEAT, lot.front.getClockWise());
                else if (v == d - 4 && u > 7) column[y + 1] = state(ModBlocks.TRADE_COUNTER);
                else if (v == d - 1 && u > 8 && u % 3 == 0) column[y + 1] = facing(SNACK_MACHINE, lot.front).setValue(io.github.backrooms.level0.block.SnackMachineBlock.STOCK, roll % 5);
            }
            case 2 -> {
                if (aisle && v % 5 < 3) column[y + 1] = facing(roll < 50 ? WARDROBE : ModBlocks.FILING_CABINET, lot.front).setValue(SearchableBlock.SEARCHED, roll % 10 < 7);
            }
            default -> {
                if (v == 4 && u > 3 && u < w - 2) column[y + 1] = state(ModBlocks.TRADE_COUNTER);
                else if (v == d - 1 && u > 8) column[y + 1] = facing(ModBlocks.STEEL_LOCKER, lot.front).setValue(SearchableBlock.SEARCHED, roll < 60);
                else if (edge == 1 && v > 6 && roll < 30) column[y + 1] = facing(VELVET_ARMCHAIR, lot.front.getClockWise());
            }
        }
    }

    /** Offices or flats. Every storey has its own walls. */
    private void rooms(BlockState[] column, int y, int u, int v, int w, int d, int edge, Lot lot, int storey, int x, int z) {
        int h = of(lot.hash, storey, 714), kind = h % 10;
        int hallway = Math.clamp(d / 2 - 1 + h / 10 % 3, 4, d - 5), span = 5 + h / 64 % 3;
        boolean core = u < 8 && v > d - CORE - 3;
        if (kind < 2) {
            // Nothing but pillars.
            if (!core && u % 7 == 3 && v % 7 == 3) fill(column, y + 1, y + STOREY, state(ModBlocks.BRUTALIST_CONCRETE));
            return;
        }
        boolean passage = v == hallway || v == hallway + 1;
        int cut = Math.floorMod(u - 1, span + 1), room = Math.floorDiv(u - 1, span + 1), roll = of(x, z * 32 + storey, 715) % 100;
        if (!passage && !core) {
            boolean along = v == hallway - 1 || v == hallway + 2;
            if (along && cut != 1 && cut != 2 || !along && cut == span && u < w - 1) {
                fill(column, y + 1, y + STOREY, state(ModBlocks.OFFICE_WALL));
                return;
            }
            if (along) {
                column[y + 4] = column[y + 3] = state(ModBlocks.OFFICE_WALL);
                return;
            }
        }
        boolean works = of(lot.hash + room, storey * 2 + (v < hallway ? 0 : 1), 716) % 100 < 46;
        if (passage) {
            if (Math.floorMod(u, 7) == 3 && v == hallway) column[y + 4] = axis(works ? ModBlocks.RECESSED_LIGHT : ModBlocks.DARK_FIXTURE, true);
            return;
        }
        if (core) return;
        boolean upper = v < hallway;
        int depth = upper ? v : d - v;
        if (cut == span / 2 && depth == 2 && works) column[y + 4] = axis(ModBlocks.RECESSED_LIGHT, true);
        Direction in = upper ? lot.back() : lot.front;
        if (kind < 6) {
            if (depth == 2 && cut == 1) column[y + 1] = facing(ModBlocks.OFFICE_DESK, in);
            else if (depth == 1 && cut == 3) column[y + 1] = facing(ModBlocks.FILING_CABINET, in).setValue(SearchableBlock.SEARCHED, roll < 72);
            else if (depth == 1 && cut == 0) column[y + 1] = state(ModBlocks.PLANTER);
            return;
        }
        int use = of(lot.hash + room, storey * 2 + (upper ? 0 : 1), 717) % 3;
        if (depth == 1) {
            if (use == 0 && cut == 1) column[y + 1] = facing(HOTEL_BED, in);
            else if (use == 0 && cut == 3) column[y + 1] = facing(WARDROBE, in).setValue(SearchableBlock.SEARCHED, roll < 62);
            else if (use == 1 && cut < 3) column[y + 1] = facing(KITCHEN_COUNTER, in).setValue(SearchableBlock.SEARCHED, roll < 60);
            else if (use == 1 && cut == 3) column[y + 1] = facing(FRIDGE, in).setValue(SearchableBlock.SEARCHED, roll < 55);
            else if (use == 2 && cut > 0 && cut < 3) column[y + 1] = facing(SOFA, in);
            else if (use == 2 && cut == 4) column[y + 1] = facing(DUSTY_BOOKCASE, in).setValue(SearchableBlock.SEARCHED, roll < 60);
        } else if (depth == 3 && use == 2 && cut == 1) {
            column[y + 1] = facing(ModBlocks.DEAD_MONITOR, in.getOpposite());
        }
    }

    // ------------------------------------------------------------------ and everything else

    /** One in three has no door, and windows that only show the street. */
    private void sealed(BlockState[] column, int x, int z, int u, int v, int w, int d, Lot lot) {
        int n = lot.storeys + (theme == Theme.METROPOLIS ? 2 : 0), edge = Math.min(Math.min(u, w - u), Math.min(v, d - v));
        Block[] look = look(lot);
        boolean glass = theme == Theme.METROPOLIS && lot.hash / 2 % 3 > 0;
        for (int k = 0; k < n; k++) {
            int inset = theme != Theme.METROPOLIS ? 0 : k > 16 ? 5 : k > 9 ? 3 : 0, y = ground + k * STOREY;
            if (y + STOREY > column.length - 14) break;
            if (edge < inset) break;
            boolean face = edge == inset;
            for (int h = 0; h < STOREY; h++) {
                int along = v == inset || v == d - inset ? u : v;
                boolean rib = Math.floorMod(along, 5) == 0;
                Block block = !face ? ModBlocks.BRUTALIST_CONCRETE : glass ? rib && lot.hash % 2 == 0 ? look[1] : MIRROR_GLASS : h >= 2 && h < 4 && !rib ? theme == Theme.REFUGE ? BARRED_WINDOW : MIRROR_GLASS : look[h == 4 || h == 0 ? 1 : 0];
                column[y + h + 1] = state(block);
            }
        }
        column[ground] = state(SIDEWALK);
    }

    /** The one building in the Refuge that is not orange and white. Somebody runs past its windows. Nobody can get in. */
    private void banner(BlockState[] column, int x, int z, int u, int v, int w, int d, Lot lot) {
        int edge = Math.min(Math.min(u, w - u), Math.min(v, d - v)), top = ground + lot.storeys * STOREY;
        column[ground] = state(HOTEL_MARBLE);
        if (edge == 0) {
            int along = v == 0 || v == d ? u : v;
            for (int y = ground + 1; y <= top; y++) {
                int h = y - ground, pattern = Math.floorMod(along / 3 + h / 3, 5);
                column[y] = h % STOREY >= 2 && h % STOREY <= 3 && along % 4 != 0 ? state(MIRROR_GLASS) : state(switch (pattern) {
                    case 0 -> Blocks.CONCRETE.red();
                    case 1 -> Blocks.CONCRETE.yellow();
                    case 2 -> Blocks.CONCRETE.cyan();
                    case 3 -> Blocks.CONCRETE.magenta();
                    default -> Blocks.CONCRETE.lime();
                });
            }
            return;
        }
        for (int y = ground + STOREY; y <= top; y += STOREY) column[y] = state(HOTEL_MARBLE);
        if (u % 5 == 2 && v % 5 == 2) for (int k = 0; k < lot.storeys; k++) column[ground + k * STOREY + 4] = axis(ModBlocks.RECESSED_LIGHT, true);
    }

    /** A parking deck where nobody parks any more. This is where 9.2 does its business. */
    private void deck(BlockState[] column, int x, int z, int u, int v, int w, int d, Lot lot) {
        int n = lot.storeys, edge = Math.min(Math.min(u, w - u), Math.min(v, d - v));
        for (int k = 0; k <= n; k++) column[ground + k * STOREY] = state(ModBlocks.BRUTALIST_CONCRETE);
        boolean pillar = (u % 7 == 0 || u == w) && (v % 7 == 0 || v == d);
        if (pillar) {
            fill(column, ground + 1, ground + n * STOREY, state(ModBlocks.BRUTALIST_CONCRETE));
            return;
        }
        if (edge == 0) {
            for (int k = 1; k <= n; k++) column[ground + k * STOREY + 1] = state(ModBlocks.BRUTALIST_CONCRETE);
            return;
        }
        if (stairs(column, u, v, d, n, lot, true)) return;
        for (int k = 0; k < n; k++) {
            int y = ground + k * STOREY, a = Math.floorMod(u, 7), b = Math.floorMod(v, 7);
            if (a == 3 && b == 3) column[y + 4] = axis(ModBlocks.RECESSED_LIGHT, true);
            if (u < 8 && v > d - CORE - 3) continue;
            // Stalls with an awning, and goods behind them.
            int stall = of(u / 7 + lot.hash, v / 7 * 8 + k, 718) % 10;
            if (stall > 5) continue;
            if (b == 2 && a >= 2 && a <= 5) {
                column[y + 1] = state(ModBlocks.TRADE_COUNTER);
                column[y + 3] = state(stall % 2 == 0 ? ModBlocks.STALL_AWNING : ModBlocks.BLUE_STALL_AWNING);
            } else if (b == 5 && a >= 2 && a <= 5) {
                column[y + 1] = a % 2 == 0 ? facing(ModBlocks.SUPPLY_CRATE, lot.front).setValue(SearchableBlock.SEARCHED, of(x, z, 719) % 4 > 0) : facing(ModBlocks.OIL_DRUM, lot.front);
            }
        }
    }

    private void plaza(BlockState[] column, int x, int z, int a, int b, int reach, Lot lot) {
        double d = Math.hypot(a, b);
        column[ground] = state(Math.floorMod((int) d, 4) == 0 ? SIDEWALK : LIBRARY_MARBLE);
        if (isDoorstep(x, z, ground + 1, 4)) return;
        if (d < 4.6) {
            column[ground] = state(Blocks.WATER);
            column[ground - 1] = state(LIBRARY_MARBLE);
            if (d >= 3.6) column[ground] = state(LIBRARY_MARBLE);
            if (d >= 3.6) column[ground + 1] = state(Blocks.SMOOTH_STONE_SLAB);
            if (d < 1.2) fill(column, ground, ground + 5 + lot.hash % 6, state(lot.hash % 2 == 0 ? LIBRARY_MARBLE : Blocks.COPPER_BLOCK.waxed().oxidized()));
        } else if (d > 7 && d < 8.5 && (Math.abs(a) < 2 || Math.abs(b) < 2)) {
            column[ground + 1] = facing(PARK_BENCH, towards(-a, -b));
        } else if (Math.floorMod(a, 9) == 4 && Math.floorMod(b, 9) == 4) {
            tree(column, 0, 0, ground, lot.hash);
        } else if (Math.abs(Math.floorMod(a, 9) - 4) <= 2 && Math.abs(Math.floorMod(b, 9) - 4) <= 2) {
            tree(column, Math.floorMod(a, 9) - 4, Math.floorMod(b, 9) - 4, ground, lot.hash);
        }
    }

    static void tree(BlockState[] column, int dx, int dz, int y, int hash) {
        int tall = 4 + hash % 3;
        double d = Math.hypot(dx, dz);
        if (d == 0.0) {
            column[y] = state(Blocks.DIRT);
            fill(column, y + 1, y + tall + 1, state(Blocks.OAK_LOG));
        }
        if (d > 2.9) return;
        for (int h = tall - 1 + (int) d; h <= tall + 3 - (int) d; h++) if (column[y + h].isAir() || column[y + h].is(ModBlocks.GLOW)) column[y + h] = leaves(Blocks.OAK_LEAVES);
    }

    private void park(BlockState[] column, int x, int z, int u, int v, int w, int d, Lot lot) {
        column[ground] = state(theme == Theme.REFUGE ? Blocks.DIRT : Blocks.GRASS_BLOCK);
        double bend = d / 2.0 + Math.sin(u / 5.0 + lot.hash) * 3.0;
        if (Math.abs(v - bend) < 1.3 || Math.abs(u - w / 2) < 1) {
            column[ground] = state(Blocks.GRAVEL);
            return;
        }
        if (isDoorstep(x, z, ground + 1, 4)) return;
        double pond = Math.hypot(u - w * 0.72, v - d * 0.25);
        if (theme == Theme.METROPOLIS && pond < 4.0) {
            column[ground] = state(Blocks.WATER);
            return;
        }
        int a = Math.floorMod(u, 7), b = Math.floorMod(v, 7), h = of(Math.floorDiv(u, 7) + lot.hash, Math.floorDiv(v, 7), 720);
        if (h % 10 < 6 && Math.abs(a - 3) <= 2 && Math.abs(b - 3) <= 2) tree(column, a - 3, b - 3, ground, h);
        else if (of(x, z, 721) % 5 == 0 && column[ground + 1].isAir() && theme != Theme.REFUGE) column[ground + 1] = state(Blocks.SHORT_GRASS);
    }

    private void parking(BlockState[] column, int x, int z, Lot lot) {
        int a = x - lot.x0, b = z - lot.z0;
        column[ground] = state(ModBlocks.ASPHALT);
        if (isDoorstep(x, z, ground + 1, 5)) return;
        int row = Math.floorMod(b, 11), slot = Math.floorDiv(a, 3), h = of(lot.hash + slot, Math.floorDiv(b, 11), 722);
        if (row < 5 && Math.floorMod(a, 3) == 2) column[ground] = state(ModBlocks.MARKED_ASPHALT);
        if (h % 100 < 38 && lot.x1 - x > 1 && lot.z1 - z > 3) {
            BlockState part = car(Math.floorMod(a, 3), row, Direction.NORTH, h / 100, h % 5 < 3);
            if (part != null && Math.floorMod(a, 3) < 2) column[ground + 1] = part;
        }
    }

    /** A tower that is never finished. Ladders, planks, and no walls. */
    private void site(BlockState[] column, int x, int z, int u, int v, int w, int d, Lot lot) {
        int edge = Math.min(Math.min(u, w - u), Math.min(v, d - v)), n = 3 + lot.hash % 6;
        column[ground] = state(Blocks.COARSE_DIRT);
        if (edge == 0) {
            if (Math.abs(u - w / 2) > 2) fill(column, ground + 1, ground + 4, state(ModBlocks.CORRUGATED_METAL));
            return;
        }
        if (edge < 3) return;
        int a = u - 3, b = v - 3;
        boolean post = a % 6 == 0 && b % 6 == 0;
        for (int k = 1; k <= n; k++) {
            int y = ground + k * STOREY;
            boolean beam = a % 6 == 0 || b % 6 == 0;
            if (beam) column[y] = state(RUSTED_HULL);
            else if (k < n && Noise.smooth(this, x, z + k * 50, 6, 723) < 0.7) column[y] = state(k % 2 == 0 ? Blocks.OAK_PLANKS : ModBlocks.BRUTALIST_CONCRETE);
        }
        if (post) fill(column, ground + 1, ground + n * STOREY, state(RUSTED_HULL));
        if (a == 1 && b == 6) {
            for (int y = ground + 1; y <= ground + (n - 1) * STOREY; y++) column[y] = facing(Blocks.LADDER, lot.back());
        }
        if (a == 1 && b == 5) fill(column, ground + 1, ground + (n - 1) * STOREY, state(Blocks.OAK_PLANKS));
        if (a == 3 && b == 3) column[ground + STOREY + 1] = facing(ModBlocks.SUPPLY_CRATE, lot.front).setValue(SearchableBlock.SEARCHED, false);
    }

    private void snow(BlockState[] column, int x, int z) {
        for (int y = column.length - 6; y >= ground; y--) {
            if (column[y].isAir()) continue;
            if (!column[y].canOcclude() || column[y].is(ModBlocks.ASPHALT) && of(x, z, 724) % 3 > 0 || isDoorstep(x, z, y + 1, 3)) return;
            int deep = 1 + (int) (Noise.smooth(this, x, z, 9, 725) * 4.0);
            column[y + 1] = Blocks.SNOW.defaultBlockState().setValue(BlockStateProperties.LAYERS, deep);
            return;
        }
    }

    // ------------------------------------------------------------------ doorways and people

    /** On the pavement south of a street, with its back to the houses. */
    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        int x = cx * SITE + 8, z = cz * SITE + 8, j = index(false, z);
        // The closer of the two streets.
        if (line(false, j + 1) + wide(false, j + 1) - z < z - line(false, j)) j++;
        int i = index(true, x), dx = x - line(true, i);
        if (dx < wide(true, i) + 9) x += wide(true, i) + 9 - dx;
        else if (line(true, i + 1) - x < 9) x -= 9 - (line(true, i + 1) - x);
        return new Door(x, ground + 1, line(false, j) + wide(false, j) + WALK - 1, Direction.NORTH, exit);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        Door door = door(cx, cz, null);
        return new Spot(door.x() + 2, ground + 1, door.z() - 1);
    }

    @Override
    List<Resident> residents(int chunkX, int chunkZ) {
        List<Resident> found = new ArrayList<>();
        int x = (chunkX << 4) + 8, z = (chunkZ << 4) + 8;
        Quarter quarter = quarter(index(true, x), index(false, z));
        for (Lot lot : quarter.lots) {
            if (lot.use == Use.DECK) {
                // Whoever has a stall stands behind it.
                int w = lot.width() - 1, d = lot.depth() - 1;
                for (int a = 0; a * 7 + 3 < w - 1; a++) {
                    for (int b = 0; b * 7 + 4 < d - 1; b++) {
                        int u = a * 7 + 3, v = b * 7 + 4;
                        if (u < 8 && v > d - CORE - 3 || of(a + lot.hash, b * 8, 718) % 10 > 5) continue;
                        int sx = lot.front.getAxis() == Direction.Axis.Z ? lot.x0 + u : lot.front == Direction.WEST ? lot.x0 + v : lot.x1 - v;
                        int sz = lot.front.getAxis() == Direction.Axis.X ? lot.z0 + u : lot.front == Direction.NORTH ? lot.z0 + v : lot.z1 - v;
                        if (sx >> 4 == chunkX && sz >> 4 == chunkZ) found.add(new Resident(ModEntities.DEALER, sx, ground + 1, sz, 0.0F));
                    }
                }
            } else if (theme == Theme.METROPOLIS && lot.use == Use.PLAZA && lot.hash % 2 == 0) {
                int sx = (lot.x0 + lot.x1) / 2 + 6, sz = (lot.z0 + lot.z1) / 2;
                if (sx >> 4 == chunkX && sz >> 4 == chunkZ) {
                    found.add(new Resident(ModEntities.DEALER, sx, ground + 1, sz, 0.0F));
                    found.add(new Resident(ModEntities.FACELING, sx - 2, ground + 1, sz + 2, 90.0F));
                    found.add(new Resident(ModEntities.LUCKY_CRANE, sx, ground + 4, sz + 2, 0.0F));
                }
            }
        }
        return found;
    }
}
