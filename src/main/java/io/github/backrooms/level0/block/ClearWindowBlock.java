package io.github.backrooms.level0.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A window one can see through. Ordinary glass has glare and condensation on it. If a pane has
 * neither, something is standing right behind it: see {@link io.github.backrooms.level0.entity.WindowFigure}.
 */
public class ClearWindowBlock extends AxisPropBlock {
    public static final BooleanProperty GLARE = BooleanProperty.create("glare");

    public ClearWindowBlock(VoxelShape alongX, Properties properties) {
        super(alongX, properties);
        registerDefaultState(defaultBlockState().setValue(GLARE, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(GLARE);
    }

    /** A drop of condensation now and then, on safe glass only. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(GLARE) || random.nextInt(24) != 0) return;
        level.addParticle(ParticleTypes.DRIPPING_WATER, pos.getX() + random.nextDouble(),
                pos.getY() + 0.1, pos.getZ() + random.nextDouble(), 0.0, 0.0, 0.0);
    }
}
