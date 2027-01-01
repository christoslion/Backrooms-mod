package io.github.backrooms.level0.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A cracked pipe that vents scalding steam downwards at regular intervals. The moment is worked out
 * from the time and the position, so client and server agree without saving or sending anything.
 * {@link io.github.backrooms.level0.world.LevelHazards} does the burning.
 */
public class LeakingPipeBlock extends ConnectingPipeBlock {
    /** Shut off at a valve, until the scheduled tick. */
    public static final BooleanProperty CLOSED = BooleanProperty.create("closed");

    private static final int PERIOD = 180;
    private static final int WARNING = 30;
    private static final int BURST = 50;
    /** How many blocks below the pipe the steam still burns. */
    public static final int REACH = 3;

    public LeakingPipeBlock(float width, Properties properties) {
        super(width, PIPES, properties);
        registerDefaultState(defaultBlockState().setValue(CLOSED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CLOSED);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(CLOSED)) level.setBlock(pos, state.setValue(CLOSED, false), Block.UPDATE_CLIENTS);
    }

    private static int phase(BlockPos pos, long time) {
        return (int) Math.floorMod(time + pos.hashCode() * 31L, (long) PERIOD);
    }

    public static boolean isVenting(BlockState state, BlockPos pos, long time) {
        if (state.getValue(CLOSED)) return false;
        int phase = phase(pos, time);
        return phase >= WARNING && phase < WARNING + BURST;
    }

    /** Thin wisps and a hiss first, then the burst. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(CLOSED)) return;
        int phase = phase(pos, level.getGameTime());
        if (phase >= WARNING + BURST) return;
        boolean burst = phase >= WARNING;
        for (int i = 0; i < (burst ? 14 : 2); i++) {
            level.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5,
                    random.nextGaussian() * 0.05, burst ? -0.35 : -0.05, random.nextGaussian() * 0.05);
        }
        level.playLocalSound(pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, burst ? 0.5F : 0.12F, 0.6F + random.nextFloat() * 0.2F, false);
    }
}
