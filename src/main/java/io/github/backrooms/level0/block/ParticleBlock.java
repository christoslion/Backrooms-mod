package io.github.backrooms.level0.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** A plain block that now and then lets something fall out of it: sparks, or freezing mist. */
public class ParticleBlock extends Block {
    private final SimpleParticleType particle;
    private final int rarity;

    public ParticleBlock(Properties properties, SimpleParticleType particle, int rarity) {
        super(properties);
        this.particle = particle;
        this.rarity = rarity;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        emit(level, pos, random, particle, rarity);
    }

    /** Spawns particles just outside a random face, so they are never hidden inside the block. */
    static void emit(Level level, BlockPos pos, RandomSource random, SimpleParticleType particle, int rarity) {
        if (random.nextInt(rarity) != 0) return;
        double x = random.nextDouble(), y = -0.05, z = random.nextDouble();
        if (random.nextBoolean()) {
            y = random.nextDouble();
            if (random.nextBoolean()) {
                x = random.nextBoolean() ? -0.05 : 1.05;
            } else {
                z = random.nextBoolean() ? -0.05 : 1.05;
            }
        }
        level.addParticle(particle, pos.getX() + x, pos.getY() + y, pos.getZ() + z, 0.0, -0.03, 0.0);
    }
}
