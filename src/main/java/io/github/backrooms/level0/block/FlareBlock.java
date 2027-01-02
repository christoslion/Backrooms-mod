package io.github.backrooms.level0.block;

import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A burning flare. Loses a stage every half minute, and goes out after the fourth. */
public class FlareBlock extends ShapedBlock {
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 3);
    private static final int HALF_MINUTE = 20 * 30;

    public FlareBlock(VoxelShape shape, Properties properties) {
        super(shape, properties);
        registerDefaultState(stateDefinition.any().setValue(STAGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    public static boolean light(ServerLevel level, BlockPos pos) {
        boolean placed = level.setBlock(pos, ModBlocks.FLARE.defaultBlockState(), Block.UPDATE_ALL);
        if (placed) level.scheduleTick(pos, ModBlocks.FLARE, HALF_MINUTE);
        return placed;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int stage = state.getValue(STAGE);
        if (stage == 3) {
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.4F, 1.4F);
            return;
        }
        level.setBlock(pos, state.setValue(STAGE, stage + 1), Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, this, HALF_MINUTE);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        for (int i = state.getValue(STAGE); i < 4; i++) {
            level.addParticle(random.nextBoolean() ? ParticleTypes.FLAME : ParticleTypes.SMOKE, pos.getX() + 0.7, pos.getY() + 0.15, pos.getZ() + 0.5,
                    random.nextGaussian() * 0.02, 0.03 + random.nextDouble() * 0.04, random.nextGaussian() * 0.02);
        }
        if (random.nextInt(4) == 0) level.playLocalSound(pos, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.5F, 1.6F, false);
    }
}
