package io.github.backrooms.level0.item;

import java.util.function.BiConsumer;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

/** Takes a moment of standing still to apply. Letting go early wastes nothing. */
public class MedicalItem extends Item {
    private final int duration;
    private final BiConsumer<ServerLevel, LivingEntity> treatment;

    public MedicalItem(Properties properties, int duration, BiConsumer<ServerLevel, LivingEntity> treatment) {
        super(properties);
        this.duration = duration;
        this.treatment = treatment;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return duration;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BRUSH;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (!level.isClientSide() && remaining % 10 == 5) {
            level.playSound(null, user.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.5F, 1.3F);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
        if (level instanceof ServerLevel server) treatment.accept(server, user);
        if (!(user instanceof Player player) || !player.hasInfiniteMaterials()) stack.shrink(1);
        if (user instanceof Player player) player.getCooldowns().addCooldown(stack, 20);
        return stack;
    }
}
