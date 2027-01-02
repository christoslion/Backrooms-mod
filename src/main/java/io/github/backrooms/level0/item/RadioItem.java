package io.github.backrooms.level0.item;

import io.github.backrooms.level0.registry.ModComponents;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.world.Reception;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Hears people from far away, and everything else from a little closer. Works while it is switched on and in somebody's hand. */
public class RadioItem extends Item {
    private static final int SCALE = 8;

    public RadioItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        boolean on = stack.has(ModComponents.LIT);
        if (on) stack.remove(ModComponents.LIT);
        else stack.set(ModComponents.LIT, Unit.INSTANCE);
        level.playSound(null, player.blockPosition(), ModSounds.ITEM_SWITCH, SoundSource.PLAYERS, 0.6F, on ? 0.9F : 1.2F);
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, EquipmentSlot slot) {
        if (!stack.has(ModComponents.LIT) || !(holder instanceof ServerPlayer listener) || slot != EquipmentSlot.MAINHAND && slot != EquipmentSlot.OFFHAND) return;
        if (level.getGameTime() % 30 != 0) return;
        Reception.Signal signal = Reception.at(level, listener);
        int bars = Math.round(signal.strength() * SCALE);
        boolean voices = signal.kind() == Reception.Kind.VOICES;
        listener.sendOverlayMessage(Component.translatable("message.backrooms_level0.radio." + signal.kind().name().toLowerCase(java.util.Locale.ROOT))
                .append(" ").append(Component.literal("|".repeat(bars)).withStyle(voices ? ChatFormatting.GREEN : ChatFormatting.RED))
                .append(Component.literal("|".repeat(SCALE - bars)).withStyle(ChatFormatting.DARK_GRAY)));
        if (bars > 0) level.playSound(null, listener.blockPosition(), ModSounds.ITEM_RADIO, SoundSource.PLAYERS, 0.15F + signal.strength() * 0.45F, voices ? 1.35F : 0.7F + level.getRandom().nextFloat() * 0.2F);
    }
}
