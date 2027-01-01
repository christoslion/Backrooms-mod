package io.github.backrooms.level0.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.player.Sanity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.level.Level;

/** Eating or drinking something that is good (or, below zero, bad) for your sanity. */
public record CalmingConsumeEffect(float amount) implements ConsumeEffect {
    private static final MapCodec<CalmingConsumeEffect> CODEC =
            Codec.FLOAT.fieldOf("amount").xmap(CalmingConsumeEffect::new, CalmingConsumeEffect::amount);
    private static final StreamCodec<RegistryFriendlyByteBuf, CalmingConsumeEffect> STREAM_CODEC =
            ByteBufCodecs.FLOAT.map(CalmingConsumeEffect::new, CalmingConsumeEffect::amount).cast();
    private static final Type<CalmingConsumeEffect> TYPE = Registry.register(BuiltInRegistries.CONSUME_EFFECT_TYPE,
            BackroomsMod.id("calming"), new Type<>(CODEC, STREAM_CODEC));

    @Override
    public Type<CalmingConsumeEffect> getType() {
        return TYPE;
    }

    @Override
    public boolean apply(Level level, ItemStack stack, LivingEntity entity) {
        if (!(entity instanceof Player player)) return false;
        Sanity.change(player, amount);
        return true;
    }

    /** Calling this loads the class, which registers the type. */
    public static void register() {}
}
