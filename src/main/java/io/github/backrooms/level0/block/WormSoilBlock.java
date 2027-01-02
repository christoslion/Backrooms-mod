package io.github.backrooms.level0.block;

import io.github.backrooms.level0.player.Journal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** What lies a metre below the fields of Level 10: more worm than soil. */
public class WormSoilBlock extends Block {
    public WormSoilBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel server && !player.isCreative()) {
            Journal.hazard(player, "worms");
            server.playSound(null, pos, SoundEvents.SILVERFISH_AMBIENT, SoundSource.BLOCKS, 1.0F, 0.5F);
            server.sendParticles(ParticleTypes.ITEM_SLIME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 20, 0.4, 0.4, 0.4, 0.05);
            player.hurtServer(server, server.damageSources().cactus(), 3.0F);
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1));
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 160));
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
