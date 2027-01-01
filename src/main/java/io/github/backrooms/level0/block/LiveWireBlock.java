package io.github.backrooms.level0.block;

import io.github.backrooms.level0.player.Journal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A torn cable that is still powered. It sparks, and brushing against it hurts. */
public class LiveWireBlock extends ShapedBlock {
    public LiveWireBlock(VoxelShape shape, Properties properties) {
        super(shape, properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) != 0) return;
        for (int i = 0; i < 4; i++) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5,
                    random.nextGaussian() * 0.15, random.nextGaussian() * 0.1, random.nextGaussian() * 0.15);
        }
        level.playLocalSound(pos, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.BLOCKS, 0.15F, 1.7F + random.nextFloat() * 0.3F, false);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
        if (level instanceof ServerLevel server && entity instanceof LivingEntity living) shock(server, living, 3.0F);
    }

    /** Damage plus a moment of numb legs. Damage cooldown keeps this from stacking. */
    public static void shock(ServerLevel level, LivingEntity victim, float damage) {
        if (!victim.hurtServer(level, level.damageSources().lightningBolt(), damage)) return;
        if (victim instanceof Player player) Journal.hazard(player, "shock");
        victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 2));
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, victim.getX(), victim.getY(0.5), victim.getZ(), 20, 0.3, 0.5, 0.3, 0.1);
        level.playSound(null, victim.blockPosition(), SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.BLOCKS, 1.0F, 1.8F);
    }
}
