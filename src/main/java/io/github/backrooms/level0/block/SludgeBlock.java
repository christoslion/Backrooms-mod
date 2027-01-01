package io.github.backrooms.level0.block;

import io.github.backrooms.level0.player.Journal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** What leaks out of Level 3's pipes: thick, toxic and close to boiling. */
public class SludgeBlock extends ShapedBlock {
    public SludgeBlock(VoxelShape shape, Properties properties) {
        super(shape, properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(12) == 0) {
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + random.nextDouble(), pos.getY() + 0.1, pos.getZ() + random.nextDouble(), 0.0, 0.02, 0.0);
        }
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
        entity.makeStuckInBlock(state, new Vec3(0.6, 0.8, 0.6));
        if (!(level instanceof ServerLevel server) || !(entity instanceof LivingEntity living) || entity.tickCount % 20 != 0) return;
        if (!living.hurtServer(server, server.damageSources().hotFloor(), 2.0F)) return;
        living.addEffect(new MobEffectInstance(MobEffects.POISON, 60));
        if (living instanceof Player player) Journal.hazard(player, "sludge");
    }
}
