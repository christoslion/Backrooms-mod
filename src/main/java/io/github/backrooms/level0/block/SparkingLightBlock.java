package io.github.backrooms.level0.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** A flickering light on frayed wires. */
public class SparkingLightBlock extends FlickeringLightBlock {
    public SparkingLightBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        ParticleBlock.emit(level, pos, random, ParticleTypes.ELECTRIC_SPARK, state.getValue(LIT) ? 12 : 2);
    }
}
