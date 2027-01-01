package io.github.backrooms.level0.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A parked car that will never start again: two by four blocks that belong together. The roof is part
 * of the blocks below it, which saves half of them. Each has a single box to collide with.
 *
 * The hood (front) and the trunk (back) can be searched once each. Breaking one part breaks the car.
 */
public class CarBlock extends SearchableBlock {
    /** across + along * 2, where the front of the car has along = 0. */
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 7);
    private static final int LENGTH = 4;

    private final VoxelShape[][] shapes = new VoxelShape[LENGTH * 2][4];

    /** The height of each of the four rows, from front to back, in pixels. */
    public CarBlock(int[] heights, Properties properties) {
        super(Shapes.block(), "car", SoundEvents.IRON_TRAPDOOR_OPEN, properties);
        for (int part = 0; part < LENGTH * 2; part++) {
            boolean left = part % 2 == 0;
            int along = part / 2;
            VoxelShape shape = box(left ? 2 : 0, 2, along == 0 ? 2 : 0, left ? 16 : 14, heights[along], along == LENGTH - 1 ? 14 : 16);
            for (var rotated : Shapes.rotateHorizontal(shape).entrySet()) shapes[part][rotated.getKey().get2DDataValue()] = rotated.getValue();
        }
        registerDefaultState(defaultBlockState().setValue(PART, 0));
    }

    public static BlockState part(Block car, Direction front, int across, int along, boolean searched) {
        return car.defaultBlockState().setValue(FACING, front).setValue(PART, across + along * 2).setValue(SEARCHED, searched);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PART);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapes[state.getValue(PART)][state.getValue(FACING).get2DDataValue()];
    }

    private static int along(BlockState state) {
        return state.getValue(PART) / 2;
    }

    @Override
    protected String table(BlockState state) {
        return along(state) == 0 ? "car_hood" : "car_trunk";
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        boolean opens = along(state) == 0 || along(state) == LENGTH - 1;
        return opens ? super.useWithoutItem(state, level, pos, player, hit) : InteractionResult.PASS;
    }

    /** The left and right halves of a hood or trunk are opened together. */
    @Override
    protected void markSearched(BlockState state, Level level, BlockPos pos) {
        super.markSearched(state, level, pos);
        BlockPos other = pos.relative(state.getValue(PART) % 2 == 0 ? right(state) : right(state).getOpposite());
        BlockState half = level.getBlockState(other);
        if (half.is(this)) super.markSearched(half, level, other);
    }

    /** Facing forward from the driver's seat, parts go from left to right. */
    private static Direction right(BlockState state) {
        return state.getValue(FACING).getClockWise();
    }

    /** The part that has to be next to this one in the given direction, or -1. */
    private static int neighbour(BlockState state, Direction direction) {
        int part = state.getValue(PART), across = part % 2, along = part / 2;
        Direction front = state.getValue(FACING);
        if (direction == front) along--;
        else if (direction == front.getOpposite()) along++;
        else if (direction == right(state)) across++;
        else if (direction == right(state).getOpposite()) across--;
        else return -1;
        return across < 0 || across > 1 || along < 0 || along >= LENGTH ? -1 : across + along * 2;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction direction, BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
        int expected = neighbour(state, direction);
        boolean broken = expected >= 0 && !(neighbour.is(this) && neighbour.getValue(PART) == expected);
        return broken ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, ticks, pos, direction, neighbourPos, neighbour, random);
    }
}
