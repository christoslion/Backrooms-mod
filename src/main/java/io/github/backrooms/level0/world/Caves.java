package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.ArrayList;
import java.util.List;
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
 * Level 8 and Level 8.1: halls at uneven distances and heights, and tunnels that bend from one to the next. There are two
 * systems on top of each other, with long ramps between them. Nothing in here is straight, and no floor is level.
 */
final class Caves extends Realm {
    /**
     * @param cell   blocks between halls
     * @param high   lowest floor and range of the upper system
     * @param low    the same for the lower one
     * @param tube   how wide tunnels are
     * @param hall   the smallest hall, and how much larger others are
     */
    private record Style(int cell, int[] high, int[] low, double tube, int[] hall, int bend) {}

    private static final Style GREAT = new Style(48, new int[] {62, 30}, new int[] {12, 28}, 4.3, new int[] {8, 11}, 9);
    private static final Style NARROW = new Style(26, new int[] {42, 12}, new int[] {14, 12}, 2.7, new int[] {4, 2}, 6);

    enum Kind { PLAIN, FUNGAL, CRYSTAL, LAKE, TAR_PIT, CAMP, RUIN, NEST, COLLAPSED }

    private record Hall(int layer, int i, int j, int x, int y, int z, int radius, Kind kind, int hash) {}

    /** A tunnel. Level inside the halls at its ends, and an even slope between them. */
    private record Tube(Hall a, Hall b, double length, double radius) {}

    private final Style style;
    private final boolean dead;
    private final ConcurrentHashMap<Long, List<Tube>> tubes = new ConcurrentHashMap<>();

    /** A tunnel between a hall of this level and the level inside it. Both ends are floors. */
    private record Link(int ax, int ay, int az, int bx, int by, int bz) {
        double length() {
            return Math.hypot(bx - ax, bz - az);
        }
    }

    private volatile @Nullable List<Link> links;

    Caves(Sublevel sublevel, long seed, Set<Feature> features, Placement placement) {
        super(sublevel, seed, features, placement);
        dead = sublevel == Sublevel.DEAD_CAVERNS;
        style = dead ? NARROW : GREAT;
    }

    @Override
    BlockState frame() {
        return state(dead ? DEAD_BEDROCK : Blocks.POLISHED_DEEPSLATE);
    }

    @Override
    int biome(int x, int y, int z) {
        return y < style.high[0] - 8 ? 1 : 0;
    }

    // ------------------------------------------------------------------ where everything is

    private Hall hall(int layer, int i, int j) {
        int h = of(i * 2 + layer, j, 650), c = style.cell, off = layer * c / 2, jitter = c / 2;
        int x = i * c + off + c / 4 + h % jitter, z = j * c + off + c / 4 + h / 64 % jitter;
        int[] range = layer == 0 ? style.high : style.low;
        // High and low regions instead of chance alone, so that no tunnel has to be a cliff.
        int y = range[0] + (int) (Noise.smooth(this, x, z, style.cell * 5 / 2, 670 + layer) * (range[1] - 5)) + h / 4096 % 6, roll = of(i * 2 + layer, j, 651) % 100;
        boolean door = sites().at(Math.floorDiv(x, SITE), Math.floorDiv(z, SITE)) != null;
        int radius = door ? Math.max(6, style.hall[0]) : style.hall[0] + h / 262144 % style.hall[1];
        Kind kind;
        if (door) kind = Kind.PLAIN;
        else if (dead) kind = roll < 30 ? Kind.COLLAPSED : roll < 44 ? Kind.NEST : roll < 50 ? Kind.RUIN : Kind.PLAIN;
        else kind = roll < 22 ? Kind.PLAIN : roll < 42 ? Kind.FUNGAL : roll < 54 ? Kind.CRYSTAL : roll < 68 ? Kind.LAKE : roll < 76 ? Kind.TAR_PIT : roll < 84 ? Kind.CAMP : roll < 92 ? Kind.RUIN : Kind.NEST;
        // Now and then one is as large as a stadium.
        if (kind == Kind.FUNGAL && roll % 4 == 0) radius += 11;
        return new Hall(layer, i, j, x, y, z, radius, kind, h);
    }

    /** Everything that could reach into a square of 16 by 16, widest first. */
    private List<Tube> around(int sx, int sz) {
        long key = (long) sx << 32 ^ sz & 0xFFFFFFFFL;
        List<Tube> known = tubes.get(key);
        if (known != null) return known;
        List<Tube> found = new ArrayList<>();
        int mx = sx * 16 + 8, mz = sz * 16 + 8;
        for (int layer = 0; layer < 2; layer++) {
            int ci = Math.floorDiv(mx - layer * style.cell / 2, style.cell), cj = Math.floorDiv(mz - layer * style.cell / 2, style.cell);
            for (int i = ci - 2; i <= ci + 2; i++) {
                for (int j = cj - 2; j <= cj + 2; j++) {
                    Hall a = hall(layer, i, j);
                    // South always, east often: that connects everything.
                    tube(found, a, hall(layer, i, j + 1), mx, mz);
                    if (of(i * 2 + layer, j, 652) % 100 < (dead ? 72 : 58)) tube(found, a, hall(layer, i + 1, j), mx, mz);
                    if (layer == 0 && of(i, j, 653) % 100 < 24) tube(found, a, hall(1, i + 2, j), mx, mz);
                }
            }
        }
        if (tubes.size() > 4096) tubes.clear();
        tubes.put(key, found);
        return found;
    }

    private void tube(List<Tube> found, Hall a, Hall b, int mx, int mz) {
        double length = Math.max(1.0, Math.hypot(b.x - a.x, b.z - a.z)), wide = Math.max(a.radius, b.radius) + style.bend + 14.0;
        double t = Math.clamp(((mx - a.x) * (b.x - a.x) + (mz - a.z) * (b.z - a.z)) / (length * length), 0.0, 1.0);
        if (Math.hypot(mx - a.x - t * (b.x - a.x), mz - a.z - t * (b.z - a.z)) > wide) return;
        found.add(new Tube(a, b, length, style.tube * (0.8 + of(a.hash, b.hash, 654) % 100 / 160.0)));
    }

    // ------------------------------------------------------------------ ways into the levels inside this one

    /** The floors of all halls of this level in some distance from the edge of a zone: negative outside. */
    private List<Spot> halls(Zone zone, int from, int to) {
        List<Spot> found = new ArrayList<>();
        int reach = (zone.radius + 90) / style.cell + 1;
        for (int layer = 0; layer < 2; layer++) {
            int ci = Math.floorDiv(zone.x, style.cell), cj = Math.floorDiv(zone.z, style.cell);
            for (int i = ci - reach; i <= ci + reach; i++) {
                for (int j = cj - reach; j <= cj + reach; j++) {
                    Hall hall = hall(layer, i, j);
                    int depth = zone.depth(hall.x, hall.z);
                    if (depth >= from && depth <= to && hall.kind != Kind.LAKE) found.add(new Spot(hall.x, hall.y, hall.z));
                }
            }
        }
        return found;
    }

    /** Eight for each zone, one in every direction. None of them is steeper than a flight of stairs. */
    private List<Link> links() {
        List<Link> known = links;
        if (known != null) return known;
        List<Link> found = new ArrayList<>();
        for (Zone zone : zones()) {
            List<Spot> outside = halls(zone, -75, -14);
            List<Spot> inside = zone.realm instanceof Caves other ? other.halls(zone, 24, 70) : ((Sanctum) zone.realm).openings(zone);
            for (int k = 0; k < 8; k++) {
                Link best = null;
                double score = Double.MAX_VALUE;
                for (Spot a : outside) {
                    double angle = (Math.atan2(a.z() - zone.z, a.x() - zone.x) + Math.PI) / (Math.PI * 2.0) * 8.0;
                    if ((int) Math.min(7.0, angle) != k) continue;
                    for (Spot b : inside) {
                        double flat = Math.hypot(a.x() - b.x(), a.z() - b.z()), rise = Math.abs(b.y() + zone.lift - a.y());
                        if (flat > 125.0 || rise > flat * 0.62 || flat + rise * 2.0 >= score) continue;
                        score = flat + rise * 2.0;
                        best = new Link(a.x(), a.y(), a.z(), b.x(), b.y() + zone.lift, b.z());
                    }
                }
                if (best != null) found.add(best);
            }
        }
        links = found;
        return found;
    }

    /** Returns whether somebody will want to walk here. */
    private boolean link(BlockState[] column, int x, int z) {
        boolean clear = false;
        for (Link link : links()) {
            double length = link.length(), t = Math.clamp(((x - link.ax) * (double) (link.bx - link.ax) + (z - link.az) * (double) (link.bz - link.az)) / (length * length), 0.0, 1.0);
            double d = Math.hypot(x - link.ax - t * (link.bx - link.ax), z - link.az - t * (link.bz - link.az));
            if (d > 2.6 + Noise.smooth(this, x, z, 5, 660)) continue;
            int floor = (int) Math.round(link.ay + (link.by - link.ay) * t);
            fill(column, floor + 1, Math.min(column.length - 3, floor + 5 + (d < 1.5 ? 1 : 0)), AIR);
            if (d < 2.0 && !column[floor].canOcclude()) column[floor] = rock(x, floor, z);
            // Somebody has marked these, too.
            if (d >= 1.5 && d < 2.3 && Math.floorMod((int) (t * length), 13) == 6) column[floor + 1] = state(ROAD_MARKER);
            clear |= d < 1.6;
        }
        return clear;
    }

    @Override
    void over(BlockState[] column, int x, int z, Zone zone) {
        for (int y = Realms.height(zone.realm.sublevel) - 1 + zone.lift; y < column.length - 1; y++) column[y] = rock(x, y, z);
        column[column.length - 1] = BEDROCK;
        link(column, x, z);
    }

    /** What one column of the level consists of. */
    private final class Cut {
        final BlockState[] column;
        final int x, z;
        /** Nothing may stand here. */
        boolean clear;
        @Nullable Hall hall;
        double inHall = 9.0;

        Cut(BlockState[] column, int x, int z) {
            this.column = column;
            this.x = x;
            this.z = z;
        }

        void carve(int floor, int ceiling) {
            fill(column, Math.max(3, floor + 1), Math.min(column.length - 3, ceiling), AIR);
        }
    }

    // ------------------------------------------------------------------ carving

    private BlockState rock(int x, int y, int z) {
        if (dead) return state(of(x, z * 90 + y, 655) % 100 < 4 ? WEEPING_STONE : DEAD_BEDROCK);
        // Layers of rock, tilted like everything else.
        double tilt = y + Noise.smooth(this, x, z, 60, 656) * 18.0;
        int band = Math.floorMod((int) tilt, 23);
        return state(tilt < 26 ? band < 4 ? Blocks.TUFF : Blocks.DEEPSLATE : band < 9 ? CAVE_LIMESTONE : band < 13 ? Blocks.DRIPSTONE_BLOCK : band < 15 ? Blocks.CALCITE : band < 20 ? CAVE_LIMESTONE : Blocks.STONE);
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        column[0] = BEDROCK;
        for (int y = 1; y < column.length - 1; y++) column[y] = rock(x, y, z);
        column[column.length - 1] = BEDROCK;
        // Everything is laid out straight, and then the whole level is bent.
        int wx = x + (int) Math.round((Noise.smooth(this, x, z, 19, 657) - 0.5) * style.bend), wz = z + (int) Math.round((Noise.smooth(this, x, z, 19, 658) - 0.5) * style.bend);
        boolean atDoor = false;
        for (Door door : doorsAround(Math.floorDiv(x, SITE), Math.floorDiv(z, SITE))) {
            if (Math.abs(x - door.x()) < 5 && Math.abs(z - door.z()) < 5) atDoor = true;
        }
        if (atDoor) {
            wx = x;
            wz = z;
        }
        Cut cut = new Cut(column, x, z);
        for (Tube tube : around(Math.floorDiv(x, 16), Math.floorDiv(z, 16))) {
            tube(cut, tube, wx, wz);
            hall(cut, tube.a, wx, wz);
            hall(cut, tube.b, wx, wz);
        }
        if (!zones().isEmpty() && zoneNear(x, z, 130) != null && link(column, x, z)) cut.clear = true;
        surface(cut);
    }

    private void tube(Cut cut, Tube tube, int x, int z) {
        Hall a = tube.a, b = tube.b;
        double t = Math.clamp(((x - a.x) * (b.x - a.x) + (z - a.z) * (b.z - a.z)) / (tube.length * tube.length), 0.0, 1.0);
        double d = Math.hypot(x - a.x - t * (b.x - a.x), z - a.z - t * (b.z - a.z));
        double radius = tube.radius * (0.82 + Noise.smooth(this, x, z, 9, 659) * 0.5);
        if (d > radius) return;
        double along = t * tube.length, from = Math.min(a.radius * 0.8, tube.length * 0.3), to = tube.length - Math.min(b.radius * 0.8, tube.length * 0.3);
        double s = to <= from ? t : Math.clamp((along - from) / (to - from), 0.0, 1.0);
        double middle = a.y + (b.y - a.y) * s;
        double round = Math.sqrt(1.0 - d / radius * (d / radius));
        int floor = (int) Math.round(middle), high = (int) Math.round(2.4 + round * tube.radius * 0.9 + Noise.smooth(this, x, z, 5, 660) * 2.0);
        cut.carve(floor, floor + 1 + Math.max(high, 3));
        if (d < 1.6) cut.clear = true;
        // The 9th Road: lamps in the floor of every tunnel that leads towards the way on.
        if (!dead && d < 2.4 && d >= 1.6 && isRoad(a, b) && Math.floorMod((int) along, 15) == 7 && along > from && along < to) cut.column[floor + 1] = state(ROAD_MARKER);
    }

    /** Whether somebody who wants to leave would take this tunnel. */
    private boolean isRoad(Hall a, Hall b) {
        int[] main = mainNear(Math.floorDiv(a.x, SITE), Math.floorDiv(a.z, SITE));
        if (main == null) return false;
        int mx = main[0] * SITE + 8, mz = main[1] * SITE + 8;
        double da = Math.hypot(a.x - mx, a.z - mz), db = Math.hypot(b.x - mx, b.z - mz);
        return Math.min(da, db) < 330.0 && Math.abs(da - db) > Math.hypot(a.x - b.x, a.z - b.z) * 0.72;
    }

    private void hall(Cut cut, Hall hall, int x, int z) {
        double d = Math.hypot(x - hall.x, z - hall.z), wide = hall.radius * (0.86 + Noise.smooth(this, x, z, 11, 661) * 0.3);
        if (d > wide) return;
        double round = Math.sqrt(1.0 - d / wide * (d / wide));
        // Towards the walls the floor climbs a little.
        int floor = hall.y + (d / wide > 0.86 ? 1 : 0), high = (int) Math.round(3.0 + round * hall.radius * (dead ? 0.7 : 1.05));
        cut.carve(floor, floor + 1 + high);
        if (d / wide < cut.inHall) {
            cut.inHall = d / wide;
            cut.hall = hall;
        }
    }

    // ------------------------------------------------------------------ what grows, drips and lies around

    private void surface(Cut cut) {
        BlockState[] column = cut.column;
        for (int y = 3; y < column.length - 3; y++) {
            boolean open = column[y].isAir();
            if (open && !column[y - 1].isAir() && column[y - 1].canOcclude()) ground(cut, y);
            else if (!open && column[y - 1].isAir()) ceiling(cut, y - 1);
        }
    }

    private void ground(Cut cut, int y) {
        int x = cut.x, z = cut.z, roll = of(x, z * 90 + y, 662) % 1000, high = 0;
        BlockState[] column = cut.column;
        while (high < 24 && y + high < column.length - 1 && column[y + high].isAir()) high++;
        boolean clear = cut.clear || isDoorstep(x, z, y, 4);
        Hall hall = cut.hall != null && Math.abs(cut.hall.y + 1 - y) < 3 ? cut.hall : null;
        if (hall != null && Math.abs(x - hall.x) <= 1 && Math.abs(z - hall.z) <= 1) clear = true;
        if (hall != null && hall(cut, hall, y, high, roll, clear)) return;
        if (dead) {
            if (!clear && roll < 24) column[y] = state(ModBlocks.PUDDLE);
            else if (!clear && roll > 992) column[y] = facing(ModBlocks.SUPPLY_CRATE, SIDES[roll % 4]).setValue(SearchableBlock.SEARCHED, roll % 2 == 0);
            return;
        }
        if (Noise.smooth(this, x, z, 14, 663) > 0.62) column[y - 1] = state(roll % 3 == 0 ? Blocks.GRAVEL : Blocks.MOSS_BLOCK);
        if (clear) return;
        if (roll < 34 && high > 4) spike(column, y, 1 + roll % Math.min(4, high - 3), true);
        else if (roll < 60) column[y] = state(GLOW_FUNGUS);
        else if (roll < 74) column[y] = state(Blocks.MOSS_CARPET);
        else if (roll == 999) column[y] = facing(ModBlocks.SUPPLY_CRATE, SIDES[x & 3]).setValue(SearchableBlock.SEARCHED, false);
    }

    /** A stone that grows up or down and ends in a point. */
    private static void spike(BlockState[] column, int y, int length, boolean up) {
        int step = up ? 1 : -1;
        for (int k = 0; k < length; k++) column[y + step * k] = state(Blocks.DRIPSTONE_BLOCK);
        column[y + step * length] = Blocks.POINTED_DRIPSTONE.defaultBlockState().setValue(BlockStateProperties.VERTICAL_DIRECTION, up ? Direction.UP : Direction.DOWN);
    }

    private void ceiling(Cut cut, int y) {
        int roll = of(cut.x, cut.z * 90 + y, 664) % 1000, high = 0;
        BlockState[] column = cut.column;
        while (high < 24 && column[y - high].isAir()) high++;
        if (high < 6) return;
        if (dead) {
            if (roll < 40) spike(column, y, roll % 2, false);
            return;
        }
        if (roll < 50) spike(column, y, roll % Math.min(6, high - 4), false);
        else if (roll < 58) column[y] = state(Blocks.SPORE_BLOSSOM);
        else if (roll < 70) column[y] = state(Blocks.COBWEB);
    }

    /** What makes one hall different from the next. Returns whether this column is done. */
    private boolean hall(Cut cut, Hall hall, int y, int high, int roll, boolean clear) {
        BlockState[] column = cut.column;
        int x = cut.x, z = cut.z, dx = x - hall.x, dz = z - hall.z;
        double d = Math.hypot(dx, dz);
        switch (hall.kind) {
            case FUNGAL -> {
                column[y - 1] = state(Blocks.MYCELIUM);
                if (!clear && mushroom(cut, hall, y, high)) return true;
                if (!clear && roll < 260) column[y] = state(roll < 120 ? GLOW_FUNGUS : roll < 170 ? Blocks.BROWN_MUSHROOM : Blocks.MOSS_CARPET);
                return true;
            }
            case CRYSTAL -> {
                double vein = Noise.rough(this, x, z, 6, 665);
                if (vein > 0.6) column[y - 1] = state(Blocks.AMETHYST_BLOCK);
                if (!clear && vein > 0.66 && roll < 420) {
                    fill(column, y, y + Math.min(high - 3, roll % 5), state(Blocks.AMETHYST_BLOCK));
                    for (int k = y; k < y + 6; k++) {
                        if (column[k].isAir()) {
                            column[k] = state(Blocks.AMETHYST_CLUSTER);
                            break;
                        }
                    }
                }
                return !clear;
            }
            case LAKE -> {
                double wide = hall.radius * 0.72;
                if (d > wide) return false;
                int deep = d > wide - 2.0 ? 1 : d > wide - 5.0 ? 2 : 4;
                fill(column, y - deep, y, state(Blocks.WATER));
                column[y - deep - 1] = state(roll % 4 == 0 ? Blocks.CLAY : Blocks.GRAVEL);
                if (deep == 4 && roll < 25) column[y - deep] = Blocks.SEA_PICKLE.defaultBlockState().setValue(BlockStateProperties.PICKLES, 4).setValue(BlockStateProperties.WATERLOGGED, true);
                return true;
            }
            case TAR_PIT -> {
                if (clear || d > hall.radius * 0.7 || Noise.smooth(this, x, z, 7, 666) < 0.4) return false;
                column[y - 1] = state(roll < 90 ? Blocks.MAGMA_BLOCK : TAR);
                return true;
            }
            case CAMP -> {
                camp(column, dx, dz, y, hall.hash);
                return Math.abs(dx) < 6 && Math.abs(dz) < 6;
            }
            case RUIN -> {
                // Houses of somebody who was not human, and much smaller than people.
                int a = Math.floorMod(dx, 7), b = Math.floorMod(dz, 7), house = of(Math.floorDiv(dx, 7), Math.floorDiv(dz, 7), hall.hash % 999 + 1000) % 10;
                if (house < 5 && a < 5 && b < 5 && d < hall.radius - 2) {
                    boolean edge = a == 0 || a == 4 || b == 0 || b == 4;
                    column[y - 1] = state(Blocks.MUD_BRICKS);
                    if (edge && !(a == 2 && b == 4) && !clear) fill(column, y, y + 1 + of(x, z, 667) % Math.min(4, Math.max(1, high - 2)), state(Blocks.MUD_BRICKS));
                    else if (a == 1 && b == 1 && !clear) column[y] = facing(ModBlocks.SUPPLY_CRATE, Direction.SOUTH).setValue(SearchableBlock.SEARCHED, house > 1);
                }
                return true;
            }
            case NEST -> {
                if (!clear && roll < 130) fill(column, y, y + 1 + roll % Math.max(1, Math.min(4, high - 1)), state(Blocks.COBWEB));
                else if (!clear && roll < 175) column[y] = state(EGG_SAC);
                else if (!clear && roll < 210) column[y] = state(Blocks.BONE_BLOCK);
                return true;
            }
            case COLLAPSED -> {
                if (!clear && Noise.smooth(this, x, z, 4, 668) > 0.55) fill(column, y, y + Math.min(high, 1 + roll % 4), state(roll % 3 == 0 ? Blocks.COBBLED_DEEPSLATE : DEAD_BEDROCK));
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    /** Mushrooms the size of trees. At most one for every eight by eight blocks. */
    private boolean mushroom(Cut cut, Hall hall, int y, int high) {
        int x = cut.x, z = cut.z;
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                int tx = Math.floorDiv(x, 9) + a, tz = Math.floorDiv(z, 9) + b, h = of(tx, tz, 669);
                if (h % 100 > 46) continue;
                int mx = tx * 9 + 2 + h / 100 % 5, mz = tz * 9 + 2 + h / 500 % 5, tall = 4 + h / 2500 % 6;
                double d = Math.hypot(x - mx, z - mz), wide = 2.4 + h / 15000 % 3;
                if (Math.hypot(mx - hall.x, mz - hall.z) > hall.radius * 0.72 || d > wide || tall + 3 > high) continue;
                if (x == mx && z == mz) {
                    if (cut.clear) return false;
                    fill(cut.column, y, y + tall, state(Blocks.MUSHROOM_STEM));
                }
                boolean rim = d > wide - 1.1;
                cut.column[y + tall - (rim ? 1 : 0)] = state(h % 3 == 0 ? Blocks.SHROOMLIGHT : h % 3 == 1 ? Blocks.BROWN_MUSHROOM_BLOCK : Blocks.RED_MUSHROOM_BLOCK);
                return x == mx && z == mz;
            }
        }
        return false;
    }

    /** Cavers have been here, and will be back. */
    private static void camp(BlockState[] column, int dx, int dz, int y, int hash) {
        if (Math.abs(dx) >= 6 || Math.abs(dz) >= 6) return;
        if (dx == 0 && dz == 2) column[y] = state(ModBlocks.FIRE_BARREL);
        else if (Math.abs(dx) == 4 && dz % 3 == 0) column[y] = facing(ModBlocks.CAMP_COT, dx > 0 ? Direction.WEST : Direction.EAST);
        else if (dx == -2 && dz == -4) column[y] = facing(ModBlocks.SUPPLY_CRATE, Direction.SOUTH).setValue(SearchableBlock.SEARCHED, hash % 3 == 0);
        else if (dx == 2 && dz == -4) column[y] = state(ModBlocks.LONG_TABLE);
        else if (dx == 3 && dz == -4) column[y] = state(Blocks.LANTERN);
    }

    // ------------------------------------------------------------------ doorways

    private @Nullable Hall hallIn(int cx, int cz) {
        int x = cx * SITE, z = cz * SITE;
        for (int layer = 0; layer < 2; layer++) {
            for (int k = 0; k < 4; k++) {
                int i = Math.floorDiv(x + k % 2 * 15 - layer * style.cell / 2, style.cell), j = Math.floorDiv(z + k / 2 * 15 - layer * style.cell / 2, style.cell);
                int h = of(i * 2 + layer, j, 650), off = layer * style.cell / 2, jitter = style.cell / 2;
                int hx = i * style.cell + off + style.cell / 4 + h % jitter, hz = j * style.cell + off + style.cell / 4 + h / 64 % jitter;
                if (Math.floorDiv(hx, SITE) == cx && Math.floorDiv(hz, SITE) == cz) return hall(layer, i, j);
            }
        }
        return null;
    }

    @Override
    boolean isSite(int cx, int cz) {
        int x = cx * SITE, z = cz * SITE;
        for (int layer = 0; layer < 2; layer++) {
            for (int k = 0; k < 4; k++) {
                int off = layer * style.cell / 2, i = Math.floorDiv(x + k % 2 * 15 - off, style.cell), j = Math.floorDiv(z + k / 2 * 15 - off, style.cell), h = of(i * 2 + layer, j, 650);
                if (Math.floorDiv(i * style.cell + off + style.cell / 4 + h % (style.cell / 2), SITE) == cx && Math.floorDiv(j * style.cell + off + style.cell / 4 + h / 64 % (style.cell / 2), SITE) == cz) return true;
            }
        }
        return false;
    }

    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        Hall hall = hallIn(cx, cz);
        if (hall == null) throw new IllegalStateException("No hall at " + cx + " " + cz);
        Direction side = SIDES[hall.hash % 4];
        return new Door(hall.x - side.getStepX() * 3, hall.y + 1, hall.z - side.getStepZ() * 3, side, exit);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        Hall hall = hallIn(cx, cz);
        return hall == null || hall.kind == Kind.LAKE || hall.kind == Kind.CAMP ? null : new Spot(hall.x, hall.y + 1, hall.z);
    }
}
