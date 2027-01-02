package io.github.backrooms.level0.registry;

import io.github.backrooms.level0.BackroomsMod;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Injuries. They last until they are treated, or for a few minutes if nobody does. */
public final class ModEffects {
    public static final ResourceKey<DamageType> BLEEDING_OUT = ResourceKey.create(Registries.DAMAGE_TYPE, BackroomsMod.id("bleeding"));

    /** Half a heart every four seconds, faster at higher levels. Claws and teeth cause it, bandages stop it. */
    public static final Holder<MobEffect> BLEEDING = register("bleeding", new MobEffect(MobEffectCategory.HARMFUL, 0x8A1010) {
        @Override
        public boolean applyEffectTick(ServerLevel level, LivingEntity victim, int amplifier) {
            victim.hurtServer(level, new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(BLEEDING_OUT)), 1.0F);
            return true;
        }

        @Override
        public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
            return duration % Math.max(20, 80 >> amplifier) == 0;
        }
    });

    /** From a bad fall. Slow, and no jumping to speak of. A splint fixes it, painkillers make one forget it. */
    public static final Holder<MobEffect> FRACTURE = register("fracture", new MobEffect(MobEffectCategory.HARMFUL, 0xD8D0B8) {}
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, BackroomsMod.id("fracture_speed"), -0.3, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(Attributes.JUMP_STRENGTH, BackroomsMod.id("fracture_jump"), -0.35, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    private static Holder<MobEffect> register(String name, MobEffect effect) {
        return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, BackroomsMod.id(name), effect);
    }

    /** Calling this loads the class, which registers everything above. */
    public static void register() {}

    private ModEffects() {}
}
