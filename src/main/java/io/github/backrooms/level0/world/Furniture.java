package io.github.backrooms.level0.world;

import java.util.Arrays;

import io.github.backrooms.level0.block.ThresholdBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Turns a {@link Tile} into blocks. A column is an array of block states indexed by y. */
final class Furniture {
    static final int FLOOR_Y = BackroomsChunkGenerator.FLOOR_Y;
    static final int STAND = FLOOR_Y + 1;
    static final BlockState AIR = Blocks.AIR.defaultBlockState();
    static final BlockState BEDROCK = Blocks.BEDROCK.defaultBlockState();

    static BlockState state(Block block) {
        return block.defaultBlockState();
    }

    /** Fills y = from (inclusive) to y = to (exclusive). */
    static void fill(BlockState[] column, int from, int to, BlockState state) {
        Arrays.fill(column, from, to, state);
    }

    static void box(BlockState[] column, BlockState floor, int ceilingY, BlockState ceiling) {
        column[FLOOR_Y - 1] = BEDROCK;
        column[FLOOR_Y] = floor;
        column[ceilingY] = ceiling;
        column[ceilingY + 1] = BEDROCK;
    }

    static void threshold(BlockState[] column, ThresholdBlock.Target target, BlockState frame) {
        BlockState threshold = ModBlocks.THRESHOLD.defaultBlockState().setValue(ThresholdBlock.TARGET, target);
        column[STAND] = threshold;
        column[STAND + 1] = threshold;
        column[STAND + 2] = frame;
        column[STAND + 3] = frame;
    }

    static BlockState barrel() {
        return Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP);
    }

    private static BlockState door(Direction facing, DoubleBlockHalf half) {
        return Blocks.IRON_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing)
                .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, half);
    }

    private static BlockState bed(boolean hospital, Direction facing, BedPart part) {
        return (hospital ? Blocks.BED.white() : Blocks.BED.lightBlue()).defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, facing).setValue(BlockStateProperties.BED_PART, part);
    }

    /** Everything that looks the same wherever it turns up. Return doorways are framed like Level 0. */
    static void furnish(BlockState[] column, Tile tile, boolean hospital,
            int ceiling, BlockState wall, BlockState counter) {
        switch (tile) {
            case WALL, WINDOW, BROKEN_WALL -> fill(column, STAND, ceiling, wall);
            case FRAME -> fill(column, STAND, FLOOR_Y + 5, state(ModBlocks.YELLOW_WALLPAPER));
            case THRESHOLD -> threshold(column, ThresholdBlock.Target.LEVEL_0, state(ModBlocks.YELLOW_WALLPAPER));
            case DOOR_NORTH_SOUTH, DOOR_EAST_WEST -> {
                Direction facing = tile == Tile.DOOR_NORTH_SOUTH ? Direction.NORTH : Direction.EAST;
                column[STAND] = door(facing, DoubleBlockHalf.LOWER);
                column[STAND + 1] = door(facing, DoubleBlockHalf.UPPER);
                fill(column, STAND + 2, ceiling, wall);
            }
            case PLATE -> column[STAND] = state(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
            case BARREL -> column[STAND] = barrel();
            case BED_FOOT_WEST -> column[STAND] = bed(hospital, Direction.WEST, BedPart.FOOT);
            case BED_HEAD_WEST -> column[STAND] = bed(hospital, Direction.WEST, BedPart.HEAD);
            case BED_FOOT_EAST -> column[STAND] = bed(hospital, Direction.EAST, BedPart.FOOT);
            case BED_HEAD_EAST -> column[STAND] = bed(hospital, Direction.EAST, BedPart.HEAD);
            case COUNTER, RUBBLE -> column[STAND] = counter;
            case STOVE -> column[STAND] = Blocks.SMOKER.defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
            case SINK -> column[STAND] = Blocks.WATER_CAULDRON.defaultBlockState()
                    .setValue(BlockStateProperties.LEVEL_CAULDRON, 3);
            case TOILET -> column[STAND] = Blocks.QUARTZ_STAIRS.defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
            case BARS -> {
                column[STAND] = state(Blocks.IRON_BARS);
                column[STAND + 1] = state(Blocks.IRON_BARS);
            }
            case HAY -> column[STAND] = state(Blocks.CARPET.blue());
            case COBWEB -> column[ceiling - 1] = state(Blocks.COBWEB);
            default -> { }
        }
    }

    private Furniture() {}
}
