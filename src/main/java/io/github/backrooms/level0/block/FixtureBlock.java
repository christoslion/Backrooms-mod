package io.github.backrooms.level0.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A slim tube light. Random ticks make it flicker, and {@link #fail} switches it off for a while. */
public class FixtureBlock extends AxisPropBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public FixtureBlock(VoxelShape alongX, Properties properties) {
        super(alongX, properties);
        registerDefaultState(defaultBlockState().setValue(LIT, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    /** Part of a power cut. The light comes back by itself after the given time. */
    public static void fail(ServerLevel level, BlockPos pos, BlockState state, int ticks) {
        level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, state.getBlock(), ticks);
    }

    /** A tube that was generated broken stays dark: only lit ones start to flicker. */
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT) && random.nextInt(3) == 0) level.scheduleTick(pos, this, 1 + random.nextInt(10));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean lit = !state.getValue(LIT);
        level.setBlock(pos, state.setValue(LIT, lit), Block.UPDATE_CLIENTS);
        if (!lit || random.nextFloat() < 0.6F) level.scheduleTick(pos, this, 2 + random.nextInt(6));
    }
}
