package io.github.backrooms.level0.block;

import io.github.backrooms.level0.BackroomsMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;

/** A pipe or conduit: a small hub with an arm towards every neighbour that is in its tag. */
public class ConnectingPipeBlock extends PipeBlock {
    public static final TagKey<Block> PIPES = TagKey.create(Registries.BLOCK, BackroomsMod.id("pipes"));
    public static final TagKey<Block> CONDUITS = TagKey.create(Registries.BLOCK, BackroomsMod.id("conduits"));

    private final TagKey<Block> connectsTo;

    /** The width is that of the whole pipe, in pixels. */
    public ConnectingPipeBlock(float width, TagKey<Block> connectsTo, Properties properties) {
        super(width, properties);
        this.connectsTo = connectsTo;
        BlockState state = stateDefinition.any();
        for (Direction direction : Direction.values()) state = state.setValue(PROPERTY_BY_DIRECTION.get(direction), false);
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return connected(context.getLevel(), context.getClickedPos());
    }

    private BlockState connected(BlockGetter level, BlockPos pos) {
        BlockState state = defaultBlockState();
        for (Direction direction : Direction.values()) {
            state = state.setValue(PROPERTY_BY_DIRECTION.get(direction), level.getBlockState(pos.relative(direction)).is(connectsTo));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction direction, BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
        return state.setValue(PROPERTY_BY_DIRECTION.get(direction), neighbour.is(connectsTo));
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
