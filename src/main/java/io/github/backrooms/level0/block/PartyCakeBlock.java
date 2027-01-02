package io.github.backrooms.level0.block;

import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.player.Sanity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Tastes wonderful. People who know what it is made of do not say, and do not eat it. */
public class PartyCakeBlock extends ShapedBlock {
    public PartyCakeBlock(VoxelShape shape, Properties properties) {
        super(shape, properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.canEat(false) && !player.isCreative()) return InteractionResult.PASS;
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        player.getFoodData().eat(8, 0.6F);
        player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 20 * 12));
        player.addEffect(new MobEffectInstance(MobEffects.POISON, 20 * 6));
        player.addEffect(new MobEffectInstance(MobEffects.SPEED, 20 * 40, 1));
        Sanity.change(player, -15.0F);
        Journal.hazard(player, "the_cake");
        server.playSound(null, pos, SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 1.0F, 0.9F);
        server.removeBlock(pos, false);
        return InteractionResult.SUCCESS_SERVER;
    }
}
