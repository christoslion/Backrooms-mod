package io.github.backrooms.level0.item;

import io.github.backrooms.level0.block.GlowBlock;
import io.github.backrooms.level0.registry.ModComponents;
import io.github.backrooms.level0.registry.ModItems;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.world.ShadyGrey;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A light to carry. Its charge is its durability, which runs down while it is on and never breaks it.
 * The Flashlight reaches further and is refilled with redstone; the Hand-Crank Torch is weak, but all
 * it needs is somebody crouching still to wind it, which is not quiet.
 */
public class TorchItem extends Item {
    private static final int CRANK_TICKS = 8;
    private static final int CRANK_CHARGE = 12;

    private final boolean crank;
    private final double reach;
    private final int light;

    public TorchItem(Properties properties, boolean crank, double reach, int light) {
        super(properties);
        this.crank = crank;
        this.reach = reach;
        this.light = light;
    }

    public static boolean isOn(ItemStack stack) {
        return stack.has(ModComponents.LIT);
    }

    private static boolean isEmpty(ItemStack stack) {
        return stack.getDamageValue() >= stack.getMaxDamage() - 1;
    }

    /** Right-click switches it on and off. Crouching charges it. */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        if (player.isShiftKeyDown()) return charge(server, player, stack);
        if (!isOn(stack) && isEmpty(stack)) {
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.torch.empty." + (crank ? "crank" : "battery")));
            return InteractionResult.FAIL;
        }
        if (isOn(stack)) stack.remove(ModComponents.LIT);
        else stack.set(ModComponents.LIT, Unit.INSTANCE);
        level.playSound(null, player.blockPosition(), ModSounds.ITEM_SWITCH, SoundSource.PLAYERS, 0.6F, isOn(stack) ? 1.1F : 0.9F);
        return InteractionResult.SUCCESS_SERVER;
    }

    private InteractionResult charge(ServerLevel level, Player player, ItemStack stack) {
        if (stack.getDamageValue() == 0) return InteractionResult.PASS;
        if (crank) {
            stack.setDamageValue(Math.max(0, stack.getDamageValue() - CRANK_CHARGE));
            player.getCooldowns().addCooldown(stack, CRANK_TICKS);
            level.playSound(null, player.blockPosition(), ModSounds.ITEM_CRANK, SoundSource.PLAYERS, 0.7F, 0.9F + level.getRandom().nextFloat() * 0.2F);
            return InteractionResult.SUCCESS_SERVER;
        }
        int fresh = player.getInventory().findSlotMatchingItem(new ItemStack(ModItems.BATTERY));
        if (fresh >= 0) {
            player.getInventory().getItem(fresh).shrink(1);
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.DEAD_BATTERY), Prediction.SERVER_ONLY);
            stack.setDamageValue(0);
            level.playSound(null, player.blockPosition(), ModSounds.ITEM_SWITCH, SoundSource.PLAYERS, 0.8F, 0.7F);
            return InteractionResult.SUCCESS_SERVER;
        }
        int slot = player.getInventory().findSlotMatchingItem(new ItemStack(Items.REDSTONE));
        if (slot < 0) return InteractionResult.FAIL;
        player.getInventory().getItem(slot).shrink(1);
        stack.setDamageValue(Math.max(0, stack.getDamageValue() - stack.getMaxDamage() / 3));
        level.playSound(null, player.blockPosition(), ModSounds.ITEM_SWITCH, SoundSource.PLAYERS, 0.8F, 0.7F);
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, EquipmentSlot slot) {
        if (!isOn(stack)) return;
        // It switches itself off when it is put away.
        if (slot != EquipmentSlot.MAINHAND && slot != EquipmentSlot.OFFHAND) {
            stack.remove(ModComponents.LIT);
            return;
        }
        if (level.getGameTime() % 20 == 0) {
            if (isEmpty(stack)) {
                stack.remove(ModComponents.LIT);
                return;
            }
            boolean free = holder instanceof Player player && player.hasInfiniteMaterials();
            if (!free) stack.setDamageValue(stack.getDamageValue() + 1);
        }
        // A tired battery stutters.
        boolean weak = stack.getDamageValue() > stack.getMaxDamage() * 9 / 10;
        if (weak && level.getRandom().nextInt(6) == 0) return;
        if (level.getGameTime() % 2 == 0) shine(level, holder);
    }

    /** Lights the air in front of whatever the beam hits, and halfway there. */
    private void shine(ServerLevel level, Entity holder) {
        boolean grey = ShadyGrey.isIn(level);
        if (grey && ShadyGrey.isNight(level.getServer())) {
            // The beam leaves the torch, and that is the last anybody sees of it.
            if (level.getGameTime() % 120 == 0 && holder instanceof Player lost) lost.sendOverlayMessage(Component.translatable("message.backrooms_level0.grey.torch"));
            return;
        }
        int light = grey ? this.light / 3 : this.light;
        // Lit air is no use under water, so a light shows more of everything instead.
        if (holder instanceof Player diver && diver.isUnderWater()) {
            if (level.getGameTime() % 20 == 0) diver.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 12, 0, true, false));
            return;
        }
        Vec3 eye = holder.getEyePosition(), look = holder.getLookAngle();
        HitResult hit = level.clip(new ClipContext(eye, eye.add(look.scale(reach)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, holder));
        double distance = Math.max(0.0, hit.getLocation().distanceTo(eye) - 0.6);
        GlowBlock.place(level, BlockPos.containing(eye.add(look.scale(distance))), light);
        GlowBlock.place(level, BlockPos.containing(eye.add(look.scale(distance * 0.45))), Math.max(1, light - 3));
    }
}
