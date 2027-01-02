package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.List;
import java.util.Set;

import io.github.backrooms.level0.block.GreyClockBlock;
import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.block.ThresholdBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.Woods;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import org.jspecify.annotations.Nullable;

/**
 * Level 0Zero: a round piece of jungle, two hundred blocks across, with a shack in the middle and a wall of static around it. Beyond that
 * nothing is ever built. Some of the trees are not where they should be. See {@link ShadyGrey} for what happens when.
 */
final class GreyJungle extends Realm {
    static final int RADIUS = 104;
    /** How thick the wall around it is. */
    private static final int WALL = 4;
    /** Blocks that somebody has to dig before the ground ends. */
    static final int DEPTH = 10;
    private static final int WATER_Y = 38, FLOOR = 42, CELL = 6, TOP = 127;
    /** The shack reaches this far along x and z from the middle. Its door is in the south. */
    private static final int WIDE = 4, LONG = 3;
    private static final BlockPos CLOCK = new BlockPos(0, FLOOR + 3, 1 - LONG), SIGN = new BlockPos(1, FLOOR + 2, LONG + 1), HINT = new BlockPos(-2, FLOOR + 2, 1 - LONG);

    /** A lake, a pond, and the stream between them. */
    private static final int LAKE_X = 48, LAKE_Z = -34, LAKE = 17, POND_X = -52, POND_Z = 36, POND = 10;
    /** Open mud, each with room for more than one drawing. The first is in sight of the shack. */
    private static final int[][] MUD = {{15, 19, 5}, {-38, -44, 5}, {34, 56, 4}};

    GreyJungle(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.GREY_JUNGLE, seed, features, placement);
        // There are no doorways in here. There is only down.
        sites().onlyPins(Sites.Kind.values());
    }

    @Override
    BlockState frame() {
        return state(ModBlocks.STATIC);
    }

    /** Below 1 is water. */
    private double shore(int x, int z) {
        double lake = (Math.hypot(x - LAKE_X, z - LAKE_Z) + (Noise.smooth(this, x, z, 9, 1002) - 0.5) * 7.0) / LAKE;
        double pond = (Math.hypot(x - POND_X, z - POND_Z) + (Noise.smooth(this, x, z, 7, 1003) - 0.5) * 5.0) / POND;
        // The stream keeps clear of the shack.
        double t = Math.clamp((double) (x - POND_X) / (LAKE_X - POND_X), 0.0, 1.0), way = POND_Z + (LAKE_Z - POND_Z) * t - 26.0 * Math.sin(t * Math.PI) + 5.0 * Math.sin(x * 0.12);
        double stream = x < POND_X || x > LAKE_X ? 9.0 : Math.abs(z - way) / 2.6;
        return Math.min(stream, Math.min(lake, pond));
    }

    private static double mud(int x, int z) {
        double best = 9.0;
        for (int[] spot : MUD) best = Math.min(best, Math.hypot(x - spot[0], z - spot[1]) / spot[2]);
        return best;
    }

    private int ground(int x, int z) {
        double y = 42.0 + (Noise.smooth(this, x, z, 30, 1000) - 0.45) * 12.0 + (Noise.smooth(this, x, z, 11, 1001) - 0.5) * 3.0, d = Math.hypot(x, z);
        // It rises towards the edge, so that nobody sees the wall before they stand in front of it.
        double rim = Math.clamp((d - 76.0) / 28.0, 0.0, 1.0);
        y += rim * 16.0;
        y = Noise.lerp(Math.clamp((d - 7.0) / 9.0, 0.0, 1.0), FLOOR, y);
        for (int[] spot : MUD) {
            double away = Math.hypot(x - spot[0], z - spot[1]) - spot[2];
            if (away < 7.0) y = Noise.lerp(Math.clamp(away / 7.0, 0.0, 1.0), 41.0, y);
        }
        double shore = shore(x, z);
        if (shore < 2.6) y = Noise.lerp(Math.clamp((shore - 1.0) / 1.6, 0.0, 1.0), Math.min(y, WATER_Y), y);
        if (shore < 1.0) y = WATER_Y - 1.0 - (1.0 - shore) * 4.0;
        return (int) Math.round(y);
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        double d = Math.hypot(x, z);
        if (d > RADIUS + WALL) return;
        if (d > RADIUS) {
            fill(column, 0, TOP + 1, state(ModBlocks.STATIC));
            return;
        }
        int ground = ground(x, z), roll = of(x, z, 1004) % 1000;
        column[0] = BEDROCK;
        fill(column, 1, ground - DEPTH - 1, state(ModBlocks.STATIC));
        fill(column, ground - DEPTH - 1, ground - DEPTH + 1, ModBlocks.THRESHOLD.defaultBlockState().setValue(ThresholdBlock.TARGET, ThresholdBlock.Target.to(Sublevel.LEVEL_11)));
        fill(column, ground - DEPTH + 1, ground, state(Blocks.DIRT));
        double shore = shore(x, z), mud = mud(x, z);
        boolean water = shore < 1.0;
        column[ground] = state(water || shore < 1.5 || mud < 1.0 ? Blocks.MUD : mud < 1.5 && roll < 500 ? Blocks.MUD : roll < 120 ? Blocks.COARSE_DIRT : roll < 190 ? Blocks.PODZOL : Blocks.GRASS_BLOCK);
        if (water) fill(column, ground + 1, WATER_Y + 1, Blocks.WATER.defaultBlockState());
        trees(column, x, z, ground);
        if (shack(column, x, z) || water || mud < 1.25 || !column[ground + 1].isAir()) return;
        if (carcass(column, x, z, ground)) return;
        if (isPath(x, z)) {
            column[ground] = state(roll < 600 ? Blocks.DIRT_PATH : Blocks.COARSE_DIRT);
        } else if (column[ground].is(Blocks.GRASS_BLOCK)) {
            if (roll < 420) column[ground + 1] = state(Blocks.SHORT_GRASS);
            else if (roll < 560) column[ground + 1] = state(Blocks.FERN);
            else if (roll < 610) column[ground + 1] = leaves();
            else if (roll < 640) {
                column[ground + 1] = state(Blocks.LARGE_FERN);
                column[ground + 2] = state(Blocks.LARGE_FERN).setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
            } else if (roll == 700) {
                column[ground + 1] = state(ModBlocks.STATIC);
            }
        }
    }

    private static BlockState leaves() {
        return Blocks.JUNGLE_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
    }

    /** From the door to the mud. */
    private static boolean isPath(int x, int z) {
        double t = Math.clamp((x * 15.0 + (z - 5) * 14.0) / (15.0 * 15.0 + 14.0 * 14.0), 0.0, 1.0);
        return Math.hypot(x - 15.0 * t, z - 5 - 14.0 * t) < 1.2;
    }

    // ------------------------------------------------------------------ trees, more or less

    /** What is wrong with a tree. Most are fine. */
    private enum Glitch { NONE, SHEARED, HOVERING, INVERTED, SLICED, FALLEN }

    private record Tree(int x, int z, int high, double wide, Glitch glitch, boolean alongX) {}

    private @Nullable Tree tree(int cx, int cz, int salt) {
        int h = of(cx, cz, salt);
        // The second layer stands in the way of the first. That is the point of it.
        if (h % 100 >= (salt == 1010 ? 70 : 22)) return null;
        int x = cx * CELL + h / 100 % CELL, z = cz * CELL + h / 700 % CELL, kind = h / 5000 % 100;
        Glitch glitch = kind < 9 ? Glitch.SHEARED : kind < 17 ? Glitch.HOVERING : kind < 23 ? Glitch.INVERTED : kind < 31 ? Glitch.SLICED : kind < 37 ? Glitch.FALLEN : Glitch.NONE;
        Tree tree = new Tree(x, z, 10 + h / 500000 % 9, 2.6 + h / 4500 % 10 * 0.14, glitch, (h & 1) == 0);
        boolean free = Math.hypot(x, z) > 10 && Math.hypot(x, z) < RADIUS - 2 && shore(x, z) > 1.2 && mud(x, z) > 1.5 && !isPath(x, z);
        return free ? tree : null;
    }

    private void trees(BlockState[] column, int x, int z, int ground) {
        int cx = Math.floorDiv(x, CELL), cz = Math.floorDiv(z, CELL);
        for (int a = -2; a <= 2; a++) {
            for (int b = -2; b <= 2; b++) {
                for (int salt = 1010; salt <= 1011; salt++) {
                    Tree tree = tree(cx + a, cz + b, salt);
                    if (tree != null && Math.abs(tree.x - x) < 9 && Math.abs(tree.z - z) < 9) grow(column, x - tree.x, z - tree.z, tree, ground(tree.x, tree.z) + 1, ground);
                }
            }
        }
    }

    private void grow(BlockState[] column, int dx, int dz, Tree tree, int foot, int ground) {
        if (tree.glitch == Glitch.FALLEN) {
            // Lies in the air at the height of a person's head, through whatever is there.
            int along = tree.alongX ? dx : dz, across = tree.alongX ? dz : dx, y = foot + 2;
            if (across == 0 && along >= -4 && along <= 4) put(column, y, Blocks.JUNGLE_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, tree.alongX ? Direction.Axis.X : Direction.Axis.Z));
            else if (along >= 4 && along <= 6) for (int k = -2; k <= 2; k++) if (Math.abs(k) + Math.abs(across) < 4 && y + k > ground) leaf(column, y + k, dx, dz, tree);
            return;
        }
        int half = tree.high / 2;
        for (int k = 0; k <= tree.high + 1; k++) {
            int y = tree.glitch == Glitch.INVERTED ? foot + tree.high + 1 - k : foot + k;
            // The upper half has slipped two blocks to the side.
            int side = tree.glitch == Glitch.SHEARED && k >= half ? 2 : 0, px = dx - (tree.alongX ? side : 0), pz = dz - (tree.alongX ? 0 : side);
            double d = Math.hypot(px, pz);
            if (y <= ground && d > 0.5) continue;
            if (d < 0.5 && k < tree.high) {
                if (tree.glitch == Glitch.HOVERING && k >= 1 && k <= 4) continue;
                boolean broken = tree.glitch == Glitch.SLICED && (k == half || k == half + 1);
                if (y < column.length - 1) column[y] = state(broken ? ModBlocks.STATIC : Blocks.JUNGLE_LOG);
                continue;
            }
            int below = tree.high + 1 - k;
            if (below > 4) continue;
            double reach = below == 0 ? tree.wide * 0.5 : below == 4 ? tree.wide * 0.7 : tree.wide;
            if (d <= reach + 0.2) leaf(column, y, dx, dz, tree);
        }
    }

    private void leaf(BlockState[] column, int y, int dx, int dz, Tree tree) {
        if (y < 2 || y >= column.length - 1 || !column[y].isAir()) return;
        if (of(tree.x + dx, tree.z * 128 + dz + y, 1012) % 12 == 0) return;
        column[y] = tree.glitch == Glitch.SLICED && y % 4 == 0 ? state(ModBlocks.STATIC) : leaves();
    }

    /** What is left of something with too many ribs. */
    private boolean carcass(BlockState[] column, int x, int z, int ground) {
        int cx = Math.floorDiv(x, 26), cz = Math.floorDiv(z, 26), h = of(cx, cz, 1013);
        int mx = cx * 26 + 6 + h / 100 % 14, mz = cz * 26 + 6 + h / 1700 % 14, dx = x - mx, dz = z - mz;
        if (h % 100 >= 45 || Math.abs(dz) > 1 || dx < -2 || dx > 3 || Math.hypot(mx, mz) < 16) return false;
        BlockState bone = Blocks.BONE_BLOCK.defaultBlockState();
        if (dz == 0) column[ground + 1] = bone.setValue(BlockStateProperties.AXIS, Direction.Axis.X);
        if (dz == 0 && dx == 3) column[ground + 2] = bone;
        if (dz != 0 && Math.floorMod(dx, 2) == 0) column[ground + 1] = bone.setValue(BlockStateProperties.AXIS, Direction.Axis.Z);
        if (dz != 0 && dx == 0) column[ground + 2] = bone;
        return true;
    }

    // ------------------------------------------------------------------ the shack

    /** Nine by seven, rotten, and older than anything around it. */
    private boolean shack(BlockState[] column, int x, int z) {
        int ax = Math.abs(x), az = Math.abs(z), roll = of(x, z, 1014) % 100, stand = FLOOR + 1;
        if (ax > WIDE + 1 || az > LONG + 1) return false;
        fill(column, stand, stand + 9, AIR);
        boolean eaves = ax > WIDE || az > LONG;
        // A flat roof with holes, and boards that have slipped.
        if (roll >= (eaves ? 30 : 9)) column[stand + (roll % 7 == 0 ? 4 : 3)] = state(Woods.WET.slab);
        if (eaves) {
            if (x == SIGN.getX() && z == SIGN.getZ()) column[SIGN.getY()] = facing(Blocks.OAK_WALL_SIGN, Direction.SOUTH);
            return true;
        }
        column[FLOOR] = state(roll < 12 && az < LONG ? Blocks.MUD : WET_PLANKS);
        boolean corner = ax == WIDE && az == LONG;
        if (ax == WIDE || az == LONG) {
            fill(column, stand, stand + 3, state(corner ? Blocks.STRIPPED_DARK_OAK_LOG : WET_PLANKS));
            if (z == LONG && x == 0) {
                BlockState door = facing(Woods.WET.door, Direction.SOUTH);
                column[stand] = door;
                column[stand + 1] = door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
            } else if (!corner && (ax == WIDE && z == 0 || az == LONG && ax == 2 && z > 0)) {
                // The windows have been broken for a long time.
                column[stand + 1] = AIR;
            }
            return true;
        }
        if (x == CLOCK.getX() && z == CLOCK.getZ()) column[CLOCK.getY()] = ModBlocks.GREY_CLOCK.defaultBlockState().setValue(GreyClockBlock.FACING, Direction.SOUTH);
        if (x == HINT.getX() && z == HINT.getZ()) column[HINT.getY()] = facing(Blocks.OAK_WALL_SIGN, Direction.SOUTH);
        if (x == WIDE - 1 && z == 1 - LONG) column[stand] = facing(ModBlocks.SUPPLY_CRATE, Direction.SOUTH).setValue(SearchableBlock.SEARCHED, false);
        if (x == 1 - WIDE && z == 0) column[stand] = facing(ModBlocks.CAMP_COT, Direction.EAST);
        if (x == 2 && z == 1 - LONG) column[stand] = state(ModBlocks.LONG_TABLE);
        return true;
    }

    /** Called every second while somebody is there: writes the signs, and winds the clock. */
    static void tend(ServerLevel level, ServerPlayer player) {
        if (player.distanceToSqr(0.5, player.getY(), 0.5) < 400.0) {
            write(level, SIGN, "0zero", false);
            write(level, HINT, "hint", true);
            if (level.getBlockState(CLOCK).is(ModBlocks.GREY_CLOCK) && !level.getBlockTicks().hasScheduledTick(CLOCK, ModBlocks.GREY_CLOCK)) level.scheduleTick(CLOCK, ModBlocks.GREY_CLOCK, 20);
        }
    }

    /** Nobody gets past the wall. Whoever does anyway is back in the shack. */
    static void keepInside(ServerLevel level, ServerPlayer player) {
        if (Math.hypot(player.getX(), player.getZ()) < RADIUS + WALL + 2 && player.getY() > -4.0) return;
        player.teleportTo(level, 0.5, FLOOR + 1.1, 0.5, Set.<Relative>of(), player.getYRot(), player.getXRot(), true);
    }

    private static void write(ServerLevel level, BlockPos pos, String what, boolean small) {
        if (!(level.getBlockEntity(pos) instanceof SignBlockEntity sign) || sign.getText(SignTextSlot.FRONT).hasMessage(false)) return;
        String key = "sign.backrooms_level0." + what;
        List<Component> lines = small ? List.of(Component.translatable(key + ".0"), Component.translatable(key + ".1"), Component.translatable(key + ".2"), Component.translatable(key + ".3"))
                : List.of(CommonComponents.EMPTY, Component.translatable(key), CommonComponents.EMPTY, CommonComponents.EMPTY);
        sign.setText(new SignText(lines, lines, DyeColor.WHITE, false), SignTextSlot.FRONT);
        sign.setWaxed(true);
    }

    /** Somewhere in the dark around somebody, and not in the water. */
    static @Nullable BlockPos lair(ServerLevel level, ServerPlayer player, int near, int far) {
        if (!(level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator) || !(generator.realm() instanceof GreyJungle jungle)) return null;
        RandomSource random = level.getRandom();
        for (int i = 0; i < 24; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            int away = near + random.nextInt(far - near), x = player.getBlockX() + (int) (Math.cos(angle) * away), z = player.getBlockZ() + (int) (Math.sin(angle) * away);
            if (Math.hypot(x, z) > RADIUS - 3 || jungle.shore(x, z) < 1.2 || Math.hypot(x, z) < 9) continue;
            BlockPos pos = new BlockPos(x, jungle.ground(x, z) + 1, z);
            if (level.hasChunkAt(pos) && level.noCollision(io.github.backrooms.level0.registry.ModEntities.HOWLER.getSpawnAABB(x + 0.5, pos.getY(), z + 0.5))
                    && !level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty()) return pos;
        }
        return null;
    }

    // ------------------------------------------------------------------ what every level has to say

    /** Everybody wakes up in the shack. */
    @Override
    public Spot arrival(int x, int z) {
        return new Spot(0, FLOOR + 1, 0);
    }

    @Override
    boolean isSite(int cx, int cz) {
        return Math.hypot(cx * SITE + 8, cz * SITE + 8) < RADIUS - 12;
    }

    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        int x = cx * SITE + 8, z = cz * SITE + 8;
        return new Door(x, ground(x, z) + 1, z, Direction.SOUTH, exit);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        for (int i = 0; i < 25; i++) {
            int x = cx * SITE + 3 + i % 5 * 2, z = cz * SITE + 3 + i / 5 * 2;
            if (Math.hypot(x, z) > RADIUS - 8 || Math.hypot(x, z) < 8 || shore(x, z) < 1.1) continue;
            BlockState[] column = new BlockState[TOP + 1];
            java.util.Arrays.fill(column, AIR);
            paint(column, x, z);
            int y = ground(x, z) + 1;
            if (column[y].canBeReplaced() && column[y + 1].isAir() && column[y + 2].isAir()) return new Spot(x, y, z);
        }
        return null;
    }
}
