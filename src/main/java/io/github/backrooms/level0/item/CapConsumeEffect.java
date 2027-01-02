package io.github.backrooms.level0.item;

import com.mojang.serialization.MapCodec;
import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.registry.ModItems;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.level.Level;

/** Whoever empties a bottle keeps the cap. */
public record CapConsumeEffect() implements ConsumeEffect {
    private static final CapConsumeEffect INSTANCE = new CapConsumeEffect();
    private static final Type<CapConsumeEffect> TYPE = Registry.register(BuiltInRegistries.CONSUME_EFFECT_TYPE, BackroomsMod.id("bottle_cap"),
            new Type<>(MapCodec.unit(INSTANCE), StreamCodec.<RegistryFriendlyByteBuf, CapConsumeEffect>unit(INSTANCE)));

    @Override
    public Type<CapConsumeEffect> getType() {
        return TYPE;
    }

    @Override
    public boolean apply(Level level, ItemStack stack, LivingEntity entity) {
        if (!(entity instanceof ServerPlayer player)) return false;
        ItemStack cap = new ItemStack(ModItems.RAW_BOTTLE_CAP);
        if (!player.getInventory().add(cap)) player.drop(cap, false, Prediction.SERVER_ONLY);
        return true;
    }

    /** Calling this loads the class, which registers the type. */
    public static void register() {}
}
