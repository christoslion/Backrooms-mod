package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import io.github.backrooms.level0.block.GlowBlock;
import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.entity.Survivor;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/**
 * The Crimson Forest: two hundred and fifty blocks of red woods in cold fog, with the cabins of Rosewood around Bigrock
 * Lake. The land is folded. High up there is the same forest again, upside down, and beyond {@link #TURN} that is the
 * way people fall. {@link Fold} sees to that.
 */
final class CrimsonForest extends Realm {
    static final int RADIUS = 125;
    /** The height at which up and down change places. */
    static final int TURN = 104;
    private static final int LAKE_Y = 37, LAKE_X = 14, LAKE_Z = -10, LAKE = 30, CELL = 7, SKY = 158;
    /** The middle of each cabin of Rosewood, and which way its door looks. */
    private record Cabin(int x, int z, Direction side, int kind) {}

    private static final List<Cabin> ROSEWOOD = List.of(
            new Cabin(-32, -8, Direction.EAST, 0), new Cabin(-27, 16, Direction.EAST, 1), new Cabin(-8, 35, Direction.NORTH, 2), new Cabin(18, 38, Direction.NORTH, 3),
            new Cabin(46, 24, Direction.WEST, 1), new Cabin(61, -4, Direction.WEST, 2), new Cabin(-20, -38, Direction.SOUTH, 1), new Cabin(-52, 30, Direction.EAST, 4));
    /** The old tree everybody climbs once. */
    private static final int TREE_X = -62, TREE_Z = -30;

    CrimsonForest(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.CRIMSON_FOREST, seed, features, placement);
        sites().pin(0, 5, Sites.Kind.RETURN, Sublevel.LEVEL_10);
        sites().pin(-6, 0, Sites.Kind.RETURN, Sublevel.LEVEL_5);
        sites().onlyPins(Sites.Kind.values());
    }

    @Override
    BlockState frame() {
        return state(ROSEWOOD_PLANKS);
    }

    private double lake(int x, int z) {
        double angle = Math.atan2(z - LAKE_Z, x - LAKE_X);
        return Math.hypot(x - LAKE_X, (z - LAKE_Z) * 1.15) / (LAKE + 5.0 * Math.sin(angle * 3.0) + 3.0 * Math.cos(angle * 5.0 + 1.0));
    }

    private int ground(int x, int z) {
        double d = Math.hypot(x, z), y = 41.0 + (Noise.smooth(this, x, z, 44, 850) - 0.4) * 20.0 + (Noise.smooth(this, x, z, 15, 851) - 0.5) * 5.0;
        // The edge of it all folds up.
        double rim = Math.clamp((d - 86.0) / 39.0, 0.0, 1.0);
        y += rim * rim * (46.0 + Noise.rough(this, x, z, 21, 852) * 34.0);
        double shore = lake(x, z);
        if (shore < 1.75) y = Noise.lerp(Math.clamp((shore - 0.9) / 0.85, 0.0, 1.0), LAKE_Y + 1.0, y);
        if (shore < 0.95) y = LAKE_Y - 1.0 - (0.95 - shore) * 15.0;
        for (Cabin cabin : ROSEWOOD) {
            double away = Math.max(Math.abs(x - cabin.x), Math.abs(z - cabin.z));
            if (away < 12) y = Noise.lerp(Math.clamp((away - 6.0) / 6.0, 0.0, 1.0), level(cabin), y);
        }
        return (int) Math.round(y);
    }

    /** What a cabin stands on. Above the water, and not too steep. */
    private static int level(Cabin cabin) {
        return LAKE_Y + 2 + (cabin.kind == 4 ? 7 : cabin.kind == 0 ? 2 : 0);
    }

    /** The same land again, hanging. */
    private int fold(int x, int z) {
        return SKY - (int) Math.round((Noise.smooth(this, x, z, 38, 853) - 0.3) * 20.0);
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        double d = Math.hypot(x, z);
        column[0] = column[column.length - 1] = BEDROCK;
        if (d > RADIUS) {
            fill(column, 1, column.length - 1, state(CRIMSON_SOIL));
            return;
        }
        int ground = ground(x, z), fold = Math.max(ground + 30, fold(x, z)), roll = of(x, z, 854) % 100;
        fill(column, 1, ground - 4, state(d > 95 && roll < 50 ? Blocks.GRANITE : Blocks.DEEPSLATE));
        fill(column, Math.max(1, ground - 4), ground, state(CRIMSON_SOIL));
        double shore = lake(x, z);
        boolean water = ground < LAKE_Y && shore < 1.0;
        column[ground] = state(water || shore < 1.06 ? roll < 60 ? Blocks.GRAVEL : CRIMSON_SOIL : ground > 84 && roll < 60 ? Blocks.GRANITE : CRIMSON_TURF);
        if (water) fill(column, ground + 1, LAKE_Y + 1, Blocks.WATER.defaultBlockState());
        // The fold: soil, turf on the underside, and whatever grows there grows down.
        fill(column, fold + 1, column.length - 1, state(CRIMSON_SOIL));
        column[fold] = state(CRIMSON_TURF);
        if (Math.floorMod(x, 8) == 3 && Math.floorMod(z, 8) == 3) for (int y = ground + 8; y < fold - 2; y += 9) if (column[y].isAir()) column[y] = ModBlocks.GLOW.defaultBlockState().setValue(GlowBlock.LIGHT, 8);

        bigrock(column, x, z);
        if (d < RADIUS - 3) trees(column, x, z, ground, fold, water);
        boolean home = false;
        for (Cabin cabin : ROSEWOOD) home |= cabin(column, x, z, cabin);
        oldTree(column, x, z);
        dock(column, x, z);
        if (home || water || !column[ground + 1].isAir() || ground > 86) return;
        if (isPath(x, z)) {
            column[ground] = state(roll < 70 ? Blocks.DIRT_PATH : Blocks.COARSE_DIRT);
            if (of(x, z, 855) % 90 == 0) {
                column[ground + 1] = axis(PICKET_FENCE, true);
                column[ground + 2] = state(Blocks.LANTERN);
            }
        } else if (roll < 9) {
            column[ground + 1] = state(Blocks.DEAD_BUSH);
        } else if (roll < 13) {
            column[ground + 1] = state(Blocks.RED_MUSHROOM);
        } else if (roll < 17) {
            column[ground + 1] = state(Blocks.POPPY);
        } else if (roll == 20 && of(x, z, 856) % 3 == 0) {
            column[ground + 1] = Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(BlockStateProperties.AGE_3, 3);
        }
    }

    /** A boulder the size of a church, in the middle of the lake. It has given it its name. */
    private void bigrock(BlockState[] column, int x, int z) {
        double d = Math.hypot((x - LAKE_X - 3) / 1.25, z - LAKE_Z + 2) + Noise.rough(this, x, z, 6, 857) * 2.6;
        if (d > 10.0) return;
        int top = LAKE_Y + 2 + (int) (Math.sqrt(100.0 - d * d) * 1.25);
        fill(column, 12, top, state(of(x, z, 858) % 5 == 0 ? Blocks.MOSSY_COBBLESTONE : Blocks.GRANITE));
        column[top] = state(d < 7.0 ? CRIMSON_TURF : Blocks.GRANITE);
    }

    private record Tree(int x, int z, int high, double wide, boolean round) {}

    private @Nullable Tree tree(int cx, int cz, int salt) {
        int h = of(cx, cz, salt);
        if (h % 100 > 74) return null;
        int x = cx * CELL + h / 100 % (CELL - 1), z = cz * CELL + h / 700 % (CELL - 1);
        return new Tree(x, z, 9 + h / 5000 % 9, 2.4 + h / 50000 % 10 * 0.13, h / 500000 % 4 == 0);
    }

    private boolean isFree(int x, int z) {
        if (lake(x, z) < 1.16 || isPath(x, z) || Math.hypot(x - TREE_X, z - TREE_Z) < 9) return false;
        for (Cabin cabin : ROSEWOOD) if (Math.max(Math.abs(x - cabin.x), Math.abs(z - cabin.z)) < 9) return false;
        for (Door door : doorsAround(Math.floorDiv(x, SITE), Math.floorDiv(z, SITE))) if (Math.hypot(door.x() - x, door.z() - z) < 7) return false;
        return true;
    }

    private void trees(BlockState[] column, int x, int z, int ground, int fold, boolean water) {
        int cx = Math.floorDiv(x, CELL), cz = Math.floorDiv(z, CELL);
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                Tree tree = tree(cx + a, cz + b, 860);
                if (tree != null && Math.hypot(tree.x, tree.z) < 112 && isFree(tree.x, tree.z)) grow(column, x, z, tree, ground(tree.x, tree.z) + 1, 1);
                Tree other = tree(cx + a, cz + b, 861);
                if (other != null && Math.hypot(other.x, other.z) < 108) grow(column, x, z, other, fold(other.x, other.z) - 1, -1);
            }
        }
        int roll = of(x, z, 862) % 1000;
        // Left behind by those who have been up there. Or down there.
        if (roll == 7 && Math.hypot(x, z) < 90 && column[fold - 1].isAir()) column[fold - 1] = facing(ModBlocks.SUPPLY_CRATE, SIDES[of(x, z, 863) % 4]).setValue(SearchableBlock.SEARCHED, false);
    }

    private void grow(BlockState[] column, int x, int z, Tree tree, int foot, int up) {
        double d = Math.hypot(x - tree.x, z - tree.z);
        if (d > tree.wide + 0.6) return;
        int bare = tree.round ? tree.high - 5 : tree.high / 3;
        for (int k = bare; k <= tree.high + 1; k++) {
            double t = (k - bare) / (double) (tree.high + 1 - bare);
            double reach = tree.round ? tree.wide * Math.sin(Math.PI * Math.min(1.0, t * 0.9 + 0.1)) : tree.wide * (1.05 - t) * (k % 2 == 0 ? 1.0 : 0.72);
            int y = foot + k * up;
            if (d <= reach + 0.25 && y > 2 && y < column.length - 2 && column[y].isAir()) column[y] = state(CRIMSON_FOLIAGE);
        }
        if (d < 0.5) for (int k = 0; k < tree.high; k++) if (foot + k * up > 2 && foot + k * up < column.length - 2) column[foot + k * up] = state(ROSEWOOD_LOG);
    }

    /** Three blocks thick, with a ladder around which the branches have grown, and a lookout where the fog ends. */
    private void oldTree(BlockState[] column, int x, int z) {
        int dx = x - TREE_X, dz = z - TREE_Z, foot = ground(TREE_X, TREE_Z), top = TURN - 2;
        double d = Math.hypot(dx, dz);
        if (d > 9) return;
        for (int y = foot + 22; y < top + 6; y++) {
            double reach = 6.5 * Math.abs(Math.sin(y * 0.33)) * (1.0 - (y - foot) / 130.0);
            if (d <= reach && d > 2.3 && column[y].isAir()) column[y] = state(CRIMSON_FOLIAGE);
        }
        if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) fill(column, foot - 3, top, state(ROSEWOOD_LOG));
        if (d < 5.2) {
            column[top] = state(ROSEWOOD_PLANKS);
            fill(column, top + 1, top + 5, AIR);
            if (d > 4.2) column[top + 1] = axis(PICKET_FENCE, Math.abs(dz) > Math.abs(dx));
            if (dx == -2 && dz == 2) column[top + 1] = state(Blocks.LANTERN);
        }
        if (dx == 2 && dz == 0) for (int y = foot + 1; y <= top; y++) column[y] = facing(Blocks.LADDER, Direction.EAST);
        if (dx == 3 && dz == 0) fill(column, Math.max(foot, ground(x, z)) + 1, top, AIR);
    }

    /** From the lake to every door, and on to the tree and the doorways. */
    private boolean isPath(int x, int z) {
        if (Math.abs(lake(x, z) - 1.3) < 0.055) return true;
        for (Cabin cabin : ROSEWOOD) {
            int dx = cabin.x + cabin.side.getStepX() * 6, dz = cabin.z + cabin.side.getStepZ() * 6;
            if (line(x, z, dx, dz, LAKE_X, LAKE_Z) < 1.1 && lake(x, z) > 1.28) return true;
        }
        return line(x, z, TREE_X + 5, TREE_Z, -32, -2) < 1.0 || line(x, z, 8, 86, 18, 48) < 1.2 && lake(x, z) > 1.3 || line(x, z, -86, 8, -58, 26) < 1.0;
    }

    private static double line(int x, int z, int x0, int z0, int x1, int z1) {
        double dx = x1 - x0, dz = z1 - z0, t = Math.clamp(((x - x0) * dx + (z - z0) * dz) / (dx * dx + dz * dz), 0.0, 1.0);
        return Math.hypot(x - x0 - dx * t, z - z0 - dz * t);
    }

    private void dock(BlockState[] column, int x, int z) {
        // A jetty with a bench at the end of it.
        if (z < 20 || z > 31 || Math.abs(x - 12) > 1) return;
        if (!column[LAKE_Y + 1].isAir() && !column[LAKE_Y + 1].is(CRIMSON_FOLIAGE)) return;
        column[LAKE_Y + 1] = state(ROSEWOOD_PLANKS);
        if (z == 20 && x == 12) column[LAKE_Y + 2] = facing(PARK_BENCH, Direction.SOUTH);
        if (z % 5 == 0 && x != 12) column[LAKE_Y + 2] = state(Blocks.LANTERN);
    }

    /** Eleven by nine, with a steep roof. Returns whether this column belongs to it. */
    private boolean cabin(BlockState[] column, int x, int z, Cabin cabin) {
        boolean turned = cabin.side.getAxis() == Direction.Axis.X;
        int dx = x - cabin.x, dz = z - cabin.z;
        // p: along the front, q: towards the door.
        int p = turned ? dz : dx, q = turned ? dx * cabin.side.getStepX() : dz * cabin.side.getStepZ();
        int halfP = cabin.kind == 0 ? 7 : 5, halfQ = 4, floor = level(cabin), ap = Math.abs(p), aq = Math.abs(q);
        if (ap > halfP + 1 || aq > halfQ + 1) return false;
        int stand = floor + 1, ridge = stand + 4 + halfQ + 1 - aq;
        fill(column, stand, stand + 12, AIR);
        fill(column, floor - 3, floor, state(Blocks.COBBLESTONE));
        column[floor] = state(ROSEWOOD_PLANKS);
        column[ridge] = state(GREY_SHINGLES);
        if (ap > halfP || aq > halfQ) {
            if (q > halfQ && ap < 2) column[floor] = state(Blocks.COBBLESTONE);
            return true;
        }
        boolean corner = ap == halfP && aq == halfQ, wall = ap == halfP || aq == halfQ;
        if (wall) {
            fill(column, stand, ridge, state(corner || ap == halfP && aq == 0 ? ROSEWOOD_LOG : ROSEWOOD_PLANKS));
            if (q == halfQ && ap == 0) fill(column, stand, stand + 3, AIR);
            else if (!corner && (aq == halfQ ? ap == 3 : aq == 2)) fill(column, stand + 1, stand + 3, state(Blocks.GLASS));
            return true;
        }
        Direction front = cabin.side, back = front.getOpposite();
        if (p == 0 && q == 0) column[ridge - 1] = state(Blocks.LANTERN).setValue(BlockStateProperties.HANGING, true);
        // Every cabin has a stove. It is never warm outside.
        if (p == halfP - 1 && q == 0) column[stand] = state(ModBlocks.FIRE_BARREL);
        if (q == 1 - halfQ) {
            switch (Math.floorMod(p + cabin.kind, 4)) {
                case 0 -> column[stand] = facing(KITCHEN_COUNTER, front).setValue(SearchableBlock.SEARCHED, p % 2 == 0);
                case 1 -> column[stand] = facing(HOTEL_BED, front);
                case 2 -> fill(column, stand, stand + 2, facing(DUSTY_BOOKCASE, front).setValue(SearchableBlock.SEARCHED, of(x, z, 865) % 3 != 0));
                default -> {}
            }
        } else if (cabin.kind == 0 && q == 1 && ap < 6 && p != 0) {
            column[stand] = state(ModBlocks.TRADE_COUNTER);
        } else if (cabin.kind != 0 && q == 1 && p == -3) {
            column[stand] = state(ModBlocks.LONG_TABLE);
            column[stand + 1] = facing(cabin.kind == 2 ? BOOMBOX : WARM_DESK_LAMP, back);
        } else if (cabin.kind != 0 && q == 1 && p == -2) {
            column[stand] = facing(SOFA, turned ? Direction.NORTH : Direction.WEST);
        } else if (p == 2 - halfP && q == -1) {
            column[stand] = facing(ModBlocks.SUPPLY_CRATE, front).setValue(SearchableBlock.SEARCHED, cabin.kind % 2 == 0);
        }
        return true;
    }

    /** They stand in the woods, where the path ends. */
    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        boolean south = cz > 2;
        int x = south ? 8 : -88, z = south ? 88 : 8;
        return new Door(x, ground(x, z) + 1, z, south ? Direction.NORTH : Direction.EAST, exit);
    }

    @Override
    int reach() {
        return 9;
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        int x = cx * SITE + 8, z = cz * SITE + 8;
        if (Math.hypot(x, z) > 84 || lake(x, z) < 1.1) return null;
        for (int i = 0; i < 9; i++) {
            int px = x + i % 3 * 2, pz = z + i / 3 * 2;
            if (isFree(px, pz) && isOpen(px, pz)) return new Spot(px, ground(px, pz) + 1, pz);
        }
        return null;
    }

    private boolean isOpen(int x, int z) {
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                Tree tree = tree(Math.floorDiv(x, CELL) + a, Math.floorDiv(z, CELL) + b, 860);
                if (tree != null && Math.hypot(tree.x - x, tree.z - z) < 1.9) return false;
            }
        }
        return true;
    }

    @Override
    List<Resident> residents(int chunkX, int chunkZ) {
        List<Resident> all = new ArrayList<>();
        for (Cabin cabin : ROSEWOOD) {
            int y = level(cabin) + 1, yaw = (int) cabin.side.toYRot();
            if (cabin.kind == 0) {
                boolean turned = cabin.side.getAxis() == Direction.Axis.X;
                for (int p : new int[] {-3, 3}) all.add(new Resident(ModEntities.SURVIVOR, turned ? cabin.x : cabin.x + p, y, turned ? cabin.z + p : cabin.z, yaw, Survivor.Role.TRADER));
            } else {
                all.add(new Resident(ModEntities.SURVIVOR, cabin.x, y, cabin.z, yaw, cabin.kind == 1 ? Survivor.Role.SHOPPER : Survivor.Role.RESIDENT));
            }
        }
        // They hang in the air over the treetops, one for each part of the woods.
        int[][] posts = {{-45, -60}, {50, -55}, {62, 40}, {-20, 66}, {-70, 20}, {14, -12}};
        for (int[] post : posts) all.add(new Resident(ModEntities.PERFECTED, post[0], Math.max(LAKE_Y, ground(post[0], post[1])) + 24, post[1], 0.0F));
        return all.stream().filter(one -> one.x() >> 4 == chunkX && one.z() >> 4 == chunkZ).toList();
    }
}
