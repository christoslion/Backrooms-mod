package io.github.backrooms.level0.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A tube light that never quite settles. Goes out for up to twenty seconds at a time. */
public class FlickeringFixtureBlock extends FixtureBlock {
    public FlickeringFixtureBlock(VoxelShape alongX, Properties properties) {
        super(alongX, properties);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.scheduleTick(pos, this, 1 + random.nextInt(10));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean lit = !state.getValue(LIT);
        level.setBlock(pos, state.setValue(LIT, lit), Block.UPDATE_CLIENTS);
        if (random.nextFloat() < 0.75F) level.scheduleTick(pos, this, 2 + random.nextInt(8));
        else if (!lit) level.scheduleTick(pos, this, 20 * (2 + random.nextInt(18)));
    }
}
