package io.github.backrooms.level0.block;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A mark of sticky tape on one face of the block behind it: a cross, or an arrow. */
public class TapeBlock extends Block {
    /** Arrow directions are as seen by someone looking at the face. */
    public enum Mark implements StringRepresentable {
        CROSS("cross"), UP("up"), DOWN("down"), LEFT("left"), RIGHT("right");

        private final String name;

        Mark(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    /** Points away from the block the tape sticks to. */
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    public static final EnumProperty<Mark> MARK = EnumProperty.create("mark", Mark.class);
    /** Clicking this close to the middle of a face makes a cross. */
    private static final double CROSS_SIZE = 0.2;

    private static final Map<Direction, VoxelShape> SHAPES = Map.of(
            Direction.NORTH, Block.box(0, 0, 15, 16, 16, 16), Direction.SOUTH, Block.box(0, 0, 0, 16, 16, 1),
            Direction.WEST, Block.box(15, 0, 0, 16, 16, 16), Direction.EAST, Block.box(0, 0, 0, 1, 16, 16),
            Direction.UP, Block.box(0, 0, 0, 16, 1, 16), Direction.DOWN, Block.box(0, 15, 0, 16, 16, 16));

    public TapeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(MARK, Mark.CROSS));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, MARK);
    }

    /** Which way the top of the texture points once the model has been turned to face that way. */
    private static Direction top(Direction face) {
        return face == Direction.UP ? Direction.SOUTH : face == Direction.DOWN ? Direction.NORTH : Direction.UP;
    }

    private static Direction right(Direction face) {
        return face.getAxis().isVertical() ? Direction.WEST : face.getCounterClockWise();
    }

    /** An arrow towards the edge that was clicked, or a cross in the middle. */
    public static Mark markAt(Direction face, BlockPos clicked, Vec3 hit) {
        Vec3 fromCentre = hit.subtract(Vec3.atCenterOf(clicked));
        double up = fromCentre.dot(top(face).getUnitVec3()), right = fromCentre.dot(right(face).getUnitVec3());
        if (Math.max(Math.abs(up), Math.abs(right)) < CROSS_SIZE) return Mark.CROSS;
        if (Math.abs(up) > Math.abs(right)) return up > 0 ? Mark.UP : Mark.DOWN;
        return right > 0 ? Mark.RIGHT : Mark.LEFT;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos support = pos.relative(facing.getOpposite());
        return level.getBlockState(support).isFaceSturdy(level, support, facing);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction direction, BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
        return direction == state.getValue(FACING).getOpposite() && !canSurvive(state, level, pos)
                ? Blocks.AIR.defaultBlockState() : state;
    }
}
