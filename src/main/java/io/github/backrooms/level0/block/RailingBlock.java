package io.github.backrooms.level0.block;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A railing, a low fence or a rope between posts. Reaches out to others of its kind and to walls, like a fence. With
 * nothing next to it, it is a straight piece along its axis. Those from before 0.9.3 stay that until something next to them changes.
 */
public class RailingBlock extends AxisPropBlock {
    public static final Map<Direction, BooleanProperty> SIDES = new EnumMap<>(Map.of(Direction.NORTH, BlockStateProperties.NORTH,
            Direction.EAST, BlockStateProperties.EAST, Direction.SOUTH, BlockStateProperties.SOUTH, Direction.WEST, BlockStateProperties.WEST));

    private final VoxelShape[] connected = new VoxelShape[16];

    public RailingBlock(VoxelShape alongX, Properties properties) {
        super(alongX, properties);
        // The half to the east, turned as if that were north.
        Map<Direction, VoxelShape> arms = Shapes.rotateHorizontal(Shapes.join(alongX, Block.box(6, 0, 0, 16, 24, 16), BooleanOp.AND));
        for (int mask = 0; mask < 16; mask++) {
            VoxelShape shape = Shapes.empty();
            for (Direction side : SIDES.keySet()) {
                if ((mask >> side.get2DDataValue() & 1) != 0) shape = Shapes.or(shape, arms.get(side.getCounterClockWise()));
            }
            connected[mask] = shape;
        }
        BlockState state = defaultBlockState();
        for (BooleanProperty side : SIDES.values()) state = state.setValue(side, false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        SIDES.values().forEach(builder::add);
    }

    private boolean connects(BlockState neighbour, BlockGetter level, BlockPos pos, Direction side) {
        return neighbour.is(this) || !isExceptionForConnection(neighbour) && neighbour.isFaceSturdy(level, pos, side.getOpposite());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        for (Direction side : SIDES.keySet()) {
            BlockPos next = context.getClickedPos().relative(side);
            state = state.setValue(SIDES.get(side), connects(context.getLevel().getBlockState(next), context.getLevel(), next, side));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction direction, BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
        BooleanProperty side = SIDES.get(direction);
        return side == null ? state : state.setValue(side, connects(neighbour, level, neighbourPos, direction));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        BlockState turned = super.rotate(state, rotation);
        for (Direction side : SIDES.keySet()) turned = turned.setValue(SIDES.get(rotation.rotate(side)), state.getValue(SIDES.get(side)));
        return turned;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int mask = 0;
        for (Map.Entry<Direction, BooleanProperty> side : SIDES.entrySet()) if (state.getValue(side.getValue())) mask |= 1 << side.getKey().get2DDataValue();
        return mask == 0 ? super.getShape(state, level, pos, context) : connected[mask];
    }
}
